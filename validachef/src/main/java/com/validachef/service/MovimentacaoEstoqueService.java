package com.validachef.service;

import com.validachef.dto.ConsumoFefoDTO;
import com.validachef.dto.MovimentacaoFormDTO;
import com.validachef.entity.Lote;
import com.validachef.entity.MovimentacaoEstoque;
import com.validachef.enums.TipoMovimentacao;
import com.validachef.repository.LoteRepository;
import com.validachef.repository.MovimentacaoEstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class MovimentacaoEstoqueService {

    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final LoteRepository loteRepository;
    private final LoteService loteService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public MovimentacaoEstoqueService(MovimentacaoEstoqueRepository movimentacaoRepository,
                                      LoteRepository loteRepository,
                                      LoteService loteService,
                                      UsuarioAutenticadoService usuarioAutenticadoService) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.loteRepository = loteRepository;
        this.loteService = loteService;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoEstoque> listarHistorico() {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        return movimentacaoRepository.findHistoricoCompletoPorRestaurante(restauranteId);
    }

    @Transactional
    public MovimentacaoEstoque registrarMovimentacao(MovimentacaoFormDTO dto) {
        Lote lote = loteService.buscarPorId(dto.getLoteId());
        if (!lote.isAtivo()) {
            throw new RegraNegocioException("Não é possível movimentar um lote inativo.");
        }

        BigDecimal quantidade = dto.getQuantidade();
        TipoMovimentacao tipo = dto.getTipo();

        switch (tipo) {
            case ENTRADA -> lote.setQuantidadeAtual(lote.getQuantidadeAtual().add(quantidade));
            case SAIDA_CONSUMO -> {
                if (lote.getDataValidade().isBefore(LocalDate.now())) {
                    throw new RegraNegocioException("Lote vencido não pode ser baixado para produção. Realize o descarte por vencimento.");
                }
                validarSaldoSuficiente(lote, quantidade);
                lote.setQuantidadeAtual(lote.getQuantidadeAtual().subtract(quantidade));
            }
            case DESCARTE_VENCIMENTO -> {
                validarSaldoSuficiente(lote, quantidade);
                lote.setQuantidadeAtual(lote.getQuantidadeAtual().subtract(quantidade));
            }
            case AJUSTE_INVENTARIO -> lote.setQuantidadeAtual(quantidade);
        }

        loteRepository.save(lote);

        String motivo = dto.getMotivo() != null && !dto.getMotivo().isBlank()
                ? dto.getMotivo().trim()
                : tipo.getDescricao();

        return movimentacaoRepository.save(new MovimentacaoEstoque(lote, tipo, quantidade, motivo));
    }

    @Transactional
    public void registrarConsumoFefo(ConsumoFefoDTO dto) {
        BigDecimal quantidadeTotal = dto.getQuantidade();
        if (quantidadeTotal == null || quantidadeTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("A quantidade para consumo deve ser maior que zero.");
        }

        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        LocalDate hoje = LocalDate.now();
        List<Lote> lotesValidos = loteRepository
                .findLotesDisponiveisPorInsumoFefo(restauranteId, dto.getInsumoId()).stream()
                .filter(lote -> !lote.getDataValidade().isBefore(hoje))
                .toList();

        BigDecimal disponivelTotal = lotesValidos.stream()
                .map(Lote::getQuantidadeAtual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (disponivelTotal.compareTo(quantidadeTotal) < 0) {
            throw new RegraNegocioException("Saldo válido insuficiente para atender ao consumo solicitado.");
        }

        BigDecimal restante = quantidadeTotal;
        String descricaoMotivo = dto.getMotivo() != null && !dto.getMotivo().isBlank()
                ? dto.getMotivo().trim()
                : "Saída automática por validade";

        for (Lote lote : lotesValidos) {
            if (restante.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal aBaixar = lote.getQuantidadeAtual().min(restante);
            lote.setQuantidadeAtual(lote.getQuantidadeAtual().subtract(aBaixar));
            loteRepository.save(lote);

            movimentacaoRepository.save(new MovimentacaoEstoque(
                    lote,
                    TipoMovimentacao.SAIDA_CONSUMO,
                    aBaixar,
                    descricaoMotivo
            ));

            restante = restante.subtract(aBaixar);
        }
    }

    @Transactional
    public MovimentacaoEstoque descartarLoteVencido(Long loteId, String motivo) {
        Lote lote = loteService.buscarPorId(loteId);
        if (lote.getQuantidadeAtual().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("Este lote não possui saldo disponível para descarte.");
        }

        BigDecimal saldoDescartado = lote.getQuantidadeAtual();
        lote.setQuantidadeAtual(BigDecimal.ZERO);
        loteRepository.save(lote);

        String descricaoMotivo = motivo != null && !motivo.isBlank()
                ? motivo.trim()
                : "Descarte integral por vencimento";

        return movimentacaoRepository.save(new MovimentacaoEstoque(
                lote,
                TipoMovimentacao.DESCARTE_VENCIMENTO,
                saldoDescartado,
                descricaoMotivo
        ));
    }

    private void validarSaldoSuficiente(Lote lote, BigDecimal quantidade) {
        if (lote.getQuantidadeAtual().compareTo(quantidade) < 0) {
            throw new RegraNegocioException("Saldo insuficiente no lote " + lote.getCodigoLote() + ".");
        }
    }
}
