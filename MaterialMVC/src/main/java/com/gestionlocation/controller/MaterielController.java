package com.gestionlocation.controller;

import com.gestionlocation.dto.MaterielDTO;
import com.gestionlocation.exception.NotFoundException;
import com.gestionlocation.service.MaterielService;

import java.util.List;

public class MaterielController {

    private final MaterielService materielService = new MaterielService();

    public List<MaterielDTO> getAllMateriel() {
        return materielService.findAll();
    }

    public MaterielDTO getMaterielById(int id) throws NotFoundException {
        return materielService.findById(id);
    }

    public void addMateriel(MaterielDTO dto) {
        materielService.create(dto);
    }

    public void updateMateriel(MaterielDTO dto) throws NotFoundException {
        materielService.update(dto);
    }

    public void deleteMateriel(int id) throws NotFoundException {
        materielService.delete(id);
    }

    public List<MaterielDTO> searchMateriel(String keyword) {
        return materielService.search(keyword);
    }
}
