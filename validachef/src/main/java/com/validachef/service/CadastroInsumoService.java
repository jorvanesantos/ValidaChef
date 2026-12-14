package com.validachef.service;

import com.validachef.dto.InsumoFormDTO;
import com.validachef.dto.LoteFormDTO;
import com.validachef.dto.LoteInicialFormDTO;
import com.validachef.entity.Insumo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CadastroInsumoService {

    private final InsumoService insumoService;
    private final LoteService loteService;

    public CadastroInsumoService(InsumoService insumoService, LoteService loteService) {
        this.insumoService = insumoService;
        this.loteService = loteService;
    }

    @Transactional
    public Insumo salvar(InsumoFormDTO dto) {
        Insumo insumo = insumoService.salvar(dto);
        if (dto.isRegistrarLoteInicial()) {
            LoteInicialFormDTO inicial = dto.getLoteInicial();
            LoteFormDTO lote = new LoteFormDTO();
            lote.setInsumoId(insumo.getId());
            lote.setNumeroLote(inicial.getNumeroLote());
            lote.setQuantidadeInicial(inicial.getQuantidadeInicial());
            lote.setDataEntrada(inicial.getDataEntrada());
            lote.setDataValidade(inicial.getDataValidade());
            loteService.registrarEntrada(lote);
        }
        return insumo;
    }
}
