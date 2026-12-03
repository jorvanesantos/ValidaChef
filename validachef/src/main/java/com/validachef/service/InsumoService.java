package com.validachef.service;

import com.validachef.dto.InsumoFormDTO;
import com.validachef.dto.ResumoEstoqueInsumoDTO;
import com.validachef.entity.Insumo;
import com.validachef.entity.Restaurante;
import com.validachef.repository.InsumoRepository;
import com.validachef.repository.LoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InsumoService {

    private final InsumoRepository insumoRepository;
    private final LoteRepository loteRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public InsumoService(InsumoRepository insumoRepository,
                         LoteRepository loteRepository,
                         UsuarioAutenticadoService usuarioAutenticadoService) {
        this.insumoRepository = insumoRepository;
        this.loteRepository = loteRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional(readOnly = true)
    public List<Insumo> listarAtivos() {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        return insumoRepository.findByRestauranteIdAndAtivoTrueOrderByNomeAsc(restauranteId);
    }

    @Transactional(readOnly = true)
    public List<ResumoEstoqueInsumoDTO> listarResumoEstoque() {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        return insumoRepository.findByRestauranteIdAndAtivoTrueOrderByNomeAsc(restauranteId).stream()
                .map(insumo -> {
                    BigDecimal total = loteRepository.somarEstoqueAtualPorInsumo(insumo.getId(), restauranteId);
                    return new ResumoEstoqueInsumoDTO(insumo, total != null ? total : BigDecimal.ZERO);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Insumo buscarPorId(Long id) {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        return insumoRepository.findByIdAndRestauranteId(id, restauranteId)
                .orElseThrow(() -> new RegraNegocioException("Insumo não encontrado."));
    }

    @Transactional
    public Insumo salvar(InsumoFormDTO dto) {
        Restaurante restaurante = usuarioAutenticadoService.getRestauranteAtual();
        Long restauranteId = restaurante.getId();
        String nomeNormalizado = dto.getNome().trim();

        Insumo insumo;
        if (dto.getId() != null) {
            insumo = buscarPorId(dto.getId());
            if (insumoRepository.existsByNomeIgnoreCaseAndRestauranteIdAndIdNot(nomeNormalizado, restauranteId, dto.getId())) {
                throw new RegraNegocioException("Já existe outro insumo cadastrado com esse nome.");
            }
        } else {
            insumoRepository.findByNomeIgnoreCaseAndRestauranteId(nomeNormalizado, restauranteId).ifPresent(existente -> {
                throw new RegraNegocioException("Já existe um insumo cadastrado com esse nome.");
            });
            insumo = new Insumo();
            insumo.setRestaurante(restaurante);
            insumo.setAtivo(true);
        }

        insumo.setNome(nomeNormalizado);
        insumo.setCategoria(dto.getCategoria());
        insumo.setUnidadeMedida(dto.getUnidadeMedida());
        insumo.setEstoqueMinimo(dto.getEstoqueMinimo());
        insumo.setObservacoes(dto.getObservacoes() != null && !dto.getObservacoes().isBlank()
                ? dto.getObservacoes().trim()
                : null);

        return insumoRepository.save(insumo);
    }

    @Transactional
    public void inativar(Long id) {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        Insumo insumo = buscarPorId(id);
        BigDecimal estoqueAtual = loteRepository.somarEstoqueAtualPorInsumo(id, restauranteId);
        if (estoqueAtual != null && estoqueAtual.compareTo(BigDecimal.ZERO) > 0) {
            throw new RegraNegocioException("Não é possível inativar um insumo que ainda possui saldo em lotes ativos.");
        }
        insumo.setAtivo(false);
        insumoRepository.save(insumo);
    }
}
