package com.validachef.service;

import com.validachef.config.ValidaChefProperties;
import com.validachef.dto.LoteFormDTO;
import com.validachef.dto.LoteValidadeResumoDTO;
import com.validachef.entity.Insumo;
import com.validachef.entity.Lote;
import com.validachef.entity.Movimentacao;
import com.validachef.entity.Usuario;
import com.validachef.enums.StatusValidade;
import com.validachef.enums.TipoMovimentacao;
import com.validachef.repository.LoteRepository;
import com.validachef.repository.MovimentacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class LoteService {

    private final LoteRepository loteRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final InsumoService insumoService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final ValidaChefProperties properties;

    public LoteService(LoteRepository loteRepository,
                       MovimentacaoRepository movimentacaoRepository,
                       InsumoService insumoService,
                       UsuarioAutenticadoService usuarioAutenticadoService,
                       ValidaChefProperties properties) {
        this.loteRepository = loteRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.insumoService = insumoService;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public List<LoteValidadeResumoDTO> listarLotesDisponiveis() {
        return listarLotesDisponiveis(null);
    }

    @Transactional(readOnly = true)
    public List<LoteValidadeResumoDTO> listarLotesDisponiveis(StatusValidade statusFiltro) {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        LocalDate hoje = LocalDate.now();
        int diasAlerta = properties.getDiasAlertaVencimento();
        return loteRepository.findLotesDisponiveisOrdenadosPorValidade(restauranteId).stream()
                .map(lote -> new LoteValidadeResumoDTO(lote, hoje, diasAlerta))
                .filter(resumo -> statusFiltro == null || resumo.getStatusValidade() == statusFiltro)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LoteValidadeResumoDTO> listarLotesEmAlertaOuVencidos() {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        LocalDate hoje = LocalDate.now();
        int diasAlerta = properties.getDiasAlertaVencimento();
        LocalDate dataLimite = hoje.plusDays(diasAlerta);
        return loteRepository.findLotesComValidadeAte(restauranteId, dataLimite).stream()
                .map(lote -> new LoteValidadeResumoDTO(lote, hoje, diasAlerta))
                .toList();
    }

    @Transactional(readOnly = true)
    public Lote buscarPorId(Long id) {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        return loteRepository.findByIdAndRestauranteId(id, restauranteId)
                .orElseThrow(() -> new RegraNegocioException("Lote não encontrado."));
    }

    @Transactional
    public Lote registrarEntrada(LoteFormDTO dto) {
        Insumo insumo = insumoService.buscarPorId(dto.getInsumoId());
        if (!insumo.isAtivo()) {
            throw new RegraNegocioException("Não é possível registrar lote para um insumo inativo.");
        }

        String numeroNormalizado = dto.getNumeroLote().trim();
        if (loteRepository.existsByNumeroLoteIgnoreCaseAndInsumoId(numeroNormalizado, insumo.getId())) {
            throw new RegraNegocioException("Já existe um lote com esse número para o insumo selecionado.");
        }

        if (dto.getDataValidade().isBefore(dto.getDataEntrada())) {
            throw new RegraNegocioException("A data de validade não pode ser anterior à data de entrada.");
        }

        Lote lote = new Lote();
        lote.setInsumo(insumo);
        lote.setNumeroLote(numeroNormalizado);
        lote.setFornecedor(normalizarTextoOpcional(dto.getFornecedor()));
        lote.setLocalArmazenamento(normalizarTextoOpcional(dto.getLocalArmazenamento()));
        lote.setQuantidadeInicial(dto.getQuantidadeInicial());
        lote.setQuantidadeDisponivel(dto.getQuantidadeInicial());
        lote.setCustoUnitario(dto.getCustoUnitario() != null ? dto.getCustoUnitario() : BigDecimal.ZERO);
        lote.setDataEntrada(dto.getDataEntrada());
        lote.setDataValidade(dto.getDataValidade());

        Lote loteSalvo = loteRepository.save(lote);

        Usuario usuarioAtual = usuarioAutenticadoService.getUsuarioAtualOpcional().orElse(null);
        Movimentacao entrada = new Movimentacao(
                insumo.getRestaurante(),
                loteSalvo,
                usuarioAtual,
                TipoMovimentacao.ENTRADA,
                dto.getQuantidadeInicial(),
                "Entrada inicial do lote " + numeroNormalizado,
                null
        );
        movimentacaoRepository.save(entrada);

        return loteSalvo;
    }

    private String normalizarTextoOpcional(String valor) {
        return valor != null && !valor.isBlank() ? valor.trim() : null;
    }
}
