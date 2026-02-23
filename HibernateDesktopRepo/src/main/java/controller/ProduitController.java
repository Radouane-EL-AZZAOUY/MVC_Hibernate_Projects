package controller;

import java.util.List;

import dto.ProduitDTO;
import service.ProduitService;

public class ProduitController {

	public List<ProduitDTO> getAllProduit() {
		return new ProduitService().retreive();
	}

	public List<ProduitDTO> getAllProduitsForManagement() {
		return new ProduitService().findAll();
	}

	public void createProduit(ProduitDTO dto) {
		new ProduitService().create(dto);
	}

	public void updateProduit(ProduitDTO dto, int id) {
		new ProduitService().update(dto, id);
	}

	public boolean deleteProduit(int id) {
		return new ProduitService().delete(id);
	}

	public ProduitDTO getProduitDTO(int id) {
		return new ProduitService().getProduitDTO(id);
	}

	public void decrease_stock() {
		new ProduitService().decrease_stock();
	}
}
