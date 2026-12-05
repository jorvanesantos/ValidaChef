package com.validachef.service;

import com.validachef.dto.ConsumoValidadeDTO;
import com.validachef.dto.MovimentacaoFormDTO;
import com.validachef.entity.Lote;
import com.validachef.entity.Movimentacao;
import com.validachef.entity.Usuario;
import com.validachef.enums.TipoMovimentacao;
import com.validachef.repository.LoteRepository;
import com.validachef.repository.MovimentacaoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepository movimentacaoRepository;
    private final LoteRepository loteRepository;
    private final LoteService loteService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public MovimentacaoService(MovimentacaoRepository movimentacaoRepository,
                               LoteRepository loteRepository,
                               LoteService loteService,
                               UsuarioAutenticadoService usuarioAutenticadoService) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.loteRepository = loteRepository;
        this.loteService = loteService;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional(readOnly = true)
    public List<Movimentacao> listarHistorico() {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        return movimentacaoRepository.findHistoricoCompletoPorRestaurante(restauranteId);
    }

    @Transactional(readOnly = true)
    public List<Movimentacao> listarRecentes(int limite) {
        if (limite <= 0) {
            return List.of();
        }
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        return movimentacaoRepository.findRecentesPorRestaurante(
                restauranteId,
                PageRequest.of(0, limite)
        );
    }

    @Transactional
    public Movimentacao registrarMovimentacao(MovimentacaoFormDTO dto) {
        Lote lote = loteService.buscarPorId(dto.getLoteId());
        if (!lote.getInsumo().isAtivo()) {
            throw new RegraNegocioException("Não é possível movimentar lote de um insumo inativo.");
        }

        BigDecimal quantidade = dto.getQuantidade();
        TipoMovimentacao tipo = dto.getTipo();

        switch (tipo) {
            case ENTRADA -> lote.setQuantidadeDisponivel(lote.getQuantidadeDisponivel().add(quantidade));
            case SAIDA -> {
                if (lote.getDataValidade().isBefore(LocalDate.now())) {
                    throw new RegraNegocioException("Lote vencido não pode ser baixado para produção. Realize o descarte por vencimento.");
                }
                validarSaldoSuficiente(lote, quantidade);
                lote.setQuantidadeDisponivel(lote.getQuantidadeDisponivel().subtract(quantidade));
            }
            case DESCARTE -> {
                if (dto.getMotivo() == null || dto.getMotivo().isBlank()) {
                    throw new RegraNegocioException("Informe o motivo para registrar um descarte.");
                }
                validarSaldoSuficiente(lote, quantidade);
                lote.setQuantidadeDisponivel(lote.getQuantidadeDisponivel().subtract(quantidade));
            }
            case AJUSTE -> lote.setQuantidadeDisponivel(quantidade);
        }

        loteRepository.save(lote);

        String motivo = dto.getMotivo() != null && !dto.getMotivo().isBlank()
                ? dto.getMotivo().trim()
                : tipo.getDescricao();
        String observacao = normalizarOpcional(dto.getObservacao());
        Usuario usuarioAtual = usuarioAutenticadoService.getUsuarioAtualOpcional().orElse(null);

        return movimentacaoRepository.save(new Movimentacao(
                lote.getInsumo().getRestaurante(),
                lote,
                usuarioAtual,
                tipo,
                quantidade,
                motivo,
                observacao
        ));
    }

    @Transactional
    public void registrarSaidaPorValidade(ConsumoValidadeDTO dto) {
        BigDecimal quantidadeTotal = dto.getQuantidade();
        if (quantidadeTotal == null || quantidadeTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("A quantidade para consumo deve ser maior que zero.");
        }

        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        LocalDate hoje = LocalDate.now();
        List<Lote> lotesValidos = loteRepository
                .findLotesDisponiveisPorInsumoOrdenadosPorValidade(restauranteId, dto.getInsumoId()).stream()
                .filter(lote -> !lote.getDataValidade().isBefore(hoje))
                .toList();

        BigDecimal disponivelTotal = lotesValidos.stream()
                .map(Lote::getQuantidadeDisponivel)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (disponivelTotal.compareTo(quantidadeTotal) < 0) {
            throw new RegraNegocioException("Saldo válido insuficiente para atender ao consumo solicitado.");
        }

        BigDecimal restante = quantidadeTotal;
        String descricaoMotivo = dto.getMotivo() != null && !dto.getMotivo().isBlank()
                ? dto.getMotivo().trim()
                : "Saída automática por validade";
        String observacao = normalizarOpcional(dto.getObservacao());
        Usuario usuarioAtual = usuarioAutenticadoService.getUsuarioAtualOpcional().orElse(null);

        for (Lote lote : lotesValidos) {
            if (restante.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal aBaixar = lote.getQuantidadeDisponivel().min(restante);
            lote.setQuantidadeDisponivel(lote.getQuantidadeDisponivel().subtract(aBaixar));
            loteRepository.save(lote);

            movimentacaoRepository.save(new Movimentacao(
                    lote.getInsumo().getRestaurante(),
                    lote,
                    usuarioAtual,
                    TipoMovimentacao.SAIDA,
                    aBaixar,
                    descricaoMotivo,
                    observacao
            ));

            restante = restante.subtract(aBaixar);
        }
    }

    @Transactional
    public Movimentacao descartarLote(Long loteId, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("Informe o motivo do descarte.");
        }
        String descricaoMotivo = motivo.trim();
        if (descricaoMotivo.length() > 255) {
            throw new RegraNegocioException("O motivo do descarte deve ter no máximo 255 caracteres.");
        }

        Lote lote = loteService.buscarPorId(loteId);
        if (lote.getQuantidadeDisponivel().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("Este lote não possui saldo disponível para descarte.");
        }

        BigDecimal saldoDescartado = lote.getQuantidadeDisponivel();
        lote.setQuantidadeDisponivel(BigDecimal.ZERO);
        loteRepository.save(lote);

        Usuario usuarioAtual = usuarioAutenticadoService.getUsuarioAtualOpcional().orElse(null);

        return movimentacaoRepository.save(new Movimentacao(
                lote.getInsumo().getRestaurante(),
                lote,
                usuarioAtual,
                TipoMovimentacao.DESCARTE,
                saldoDescartado,
                descricaoMotivo,
                null
        ));
    }

    private void validarSaldoSuficiente(Lote lote, BigDecimal quantidade) {
        if (lote.getQuantidadeDisponivel().compareTo(quantidade) < 0) {
            String identificacao = lote.getNumeroLote() != null ? lote.getNumeroLote() : "#" + lote.getId();
            throw new RegraNegocioException("Saldo insuficiente no lote " + identificacao + ".");
        }
    }

    private String normalizarOpcional(String valor) {
        return valor != null && !valor.isBlank() ? valor.trim() : null;
    }
}
