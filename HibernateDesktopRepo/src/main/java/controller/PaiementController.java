package controller;

import java.util.List;

import dto.PaiementDTO;
import service.PaiementService;

public class PaiementController {

	public List<PaiementDTO> getAllPaiements() {
		return new PaiementService().findAll();
	}

	public PaiementDTO getPaiementById(int id) {
		return new PaiementService().getById(id);
	}

	public void addPaiement(PaiementDTO dto) {
		new PaiementService().create(dto);
	}

	public boolean deletePaiement(int id) {
		return new PaiementService().delete(id);
	}
}
