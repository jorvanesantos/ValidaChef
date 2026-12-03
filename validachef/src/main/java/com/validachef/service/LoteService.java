package com.validachef.service;

import com.validachef.config.ValidaChefProperties;
import com.validachef.dto.LoteFormDTO;
import com.validachef.dto.LoteValidadeResumoDTO;
import com.validachef.entity.Insumo;
import com.validachef.entity.Lote;
import com.validachef.entity.MovimentacaoEstoque;
import com.validachef.enums.TipoMovimentacao;
import com.validachef.repository.LoteRepository;
import com.validachef.repository.MovimentacaoEstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoteService {

    private final LoteRepository loteRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final InsumoService insumoService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final ValidaChefProperties properties;

    public LoteService(LoteRepository loteRepository,
                       MovimentacaoEstoqueRepository movimentacaoRepository,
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
    public List<LoteValidadeResumoDTO> listarLotesDisponiveisFefo() {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        LocalDate hoje = LocalDate.now();
        int diasAlerta = properties.getDiasAlertaVencimento();
        return loteRepository.findLotesDisponiveisOrdenadosPorValidade(restauranteId).stream()
                .map(lote -> new LoteValidadeResumoDTO(lote, hoje, diasAlerta))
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

        String codigoNormalizado = dto.getCodigoLote().trim();
        if (loteRepository.existsByCodigoLoteIgnoreCaseAndInsumoId(codigoNormalizado, insumo.getId())) {
            throw new RegraNegocioException("Já existe um lote com esse código para o insumo selecionado.");
        }

        if (dto.getDataValidade().isBefore(dto.getDataEntrada())) {
            throw new RegraNegocioException("A data de validade não pode ser anterior à data de entrada.");
        }

        Lote lote = new Lote();
        lote.setInsumo(insumo);
        lote.setCodigoLote(codigoNormalizado);
        lote.setFornecedor(normalizarTextoOpcional(dto.getFornecedor()));
        lote.setLocalArmazenamento(normalizarTextoOpcional(dto.getLocalArmazenamento()));
        lote.setQuantidadeInicial(dto.getQuantidadeInicial());
        lote.setQuantidadeAtual(dto.getQuantidadeInicial());
        lote.setDataEntrada(dto.getDataEntrada());
        lote.setDataValidade(dto.getDataValidade());
        lote.setObservacoes(normalizarTextoOpcional(dto.getObservacoes()));
        lote.setAtivo(true);

        Lote loteSalvo = loteRepository.save(lote);

        MovimentacaoEstoque entrada = new MovimentacaoEstoque(
                loteSalvo,
                TipoMovimentacao.ENTRADA,
                dto.getQuantidadeInicial(),
                "Entrada inicial do lote " + codigoNormalizado
        );
        movimentacaoRepository.save(entrada);

        return loteSalvo;
    }

    private String normalizarTextoOpcional(String valor) {
        return valor != null && !valor.isBlank() ? valor.trim() : null;
    }
}
