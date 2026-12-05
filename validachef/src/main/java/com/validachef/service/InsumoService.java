package com.validachef.service;

import com.validachef.dto.InsumoFormDTO;
import com.validachef.dto.ResumoEstoqueInsumoDTO;
import com.validachef.entity.Insumo;
import com.validachef.entity.Restaurante;
import com.validachef.enums.CategoriaInsumo;
import com.validachef.repository.InsumoRepository;
import com.validachef.repository.LoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        return listarResumoEstoque(null, null);
    }

    @Transactional(readOnly = true)
    public List<ResumoEstoqueInsumoDTO> listarResumoEstoque(String busca, CategoriaInsumo categoria) {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        List<Insumo> ativos = insumoRepository.findByRestauranteIdAndAtivoTrueOrderByNomeAsc(restauranteId);

        Map<Long, BigDecimal> estoquePorInsumo = new HashMap<>();
        for (Object[] linha : loteRepository.somarEstoqueDisponivelAgrupadoPorInsumo(restauranteId)) {
            Long insumoId = (Long) linha[0];
            BigDecimal total = (BigDecimal) linha[1];
            estoquePorInsumo.put(insumoId, total != null ? total : BigDecimal.ZERO);
        }

        String termo = busca != null ? busca.trim().toLowerCase() : "";

        return ativos.stream()
                .filter(insumo -> categoria == null || insumo.getCategoria() == categoria)
                .filter(insumo -> termo.isEmpty() || insumo.getNome().toLowerCase().contains(termo))
                .map(insumo -> new ResumoEstoqueInsumoDTO(
                        insumo,
                        estoquePorInsumo.getOrDefault(insumo.getId(), BigDecimal.ZERO)
                ))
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
            var existenteOpt = insumoRepository.findByNomeIgnoreCaseAndRestauranteId(nomeNormalizado, restauranteId);
            if (existenteOpt.isPresent()) {
                Insumo existente = existenteOpt.get();
                if (existente.isAtivo()) {
                    throw new RegraNegocioException("Já existe um insumo ativo cadastrado com esse nome.");
                }
                insumo = existente;
                insumo.setAtivo(true);
            } else {
                insumo = new Insumo();
                insumo.setRestaurante(restaurante);
                insumo.setAtivo(true);
            }
        }

        insumo.setNome(nomeNormalizado);
        insumo.setCategoria(dto.getCategoria());
        insumo.setUnidadeMedida(dto.getUnidadeMedida());
        insumo.setEstoqueMinimo(dto.getEstoqueMinimo());
        insumo.setDescricao(dto.getDescricao() != null && !dto.getDescricao().isBlank()
                ? dto.getDescricao().trim()
                : null);

        return insumoRepository.save(insumo);
    }

    @Transactional
    public void inativar(Long id) {
        Long restauranteId = usuarioAutenticadoService.getRestauranteIdAtual();
        Insumo insumo = buscarPorId(id);
        BigDecimal estoqueAtual = loteRepository.somarEstoqueDisponivelPorInsumo(id, restauranteId);
        if (estoqueAtual != null && estoqueAtual.compareTo(BigDecimal.ZERO) > 0) {
            throw new RegraNegocioException("Não é possível inativar um insumo que ainda possui saldo disponível em lotes.");
        }
        insumo.setAtivo(false);
        insumoRepository.save(insumo);
    }
}
