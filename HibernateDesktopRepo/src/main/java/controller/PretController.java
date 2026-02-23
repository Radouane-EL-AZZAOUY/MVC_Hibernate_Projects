package controller;

import java.util.List;

import dto.PretDTO;
import service.PretService;

public class PretController {

	public List<PretDTO> getAllPrets() {
		return new PretService().findAll();
	}

	public PretDTO getPretById(int id) {
		return new PretService().getById(id);
	}

	public void addPret(PretDTO dto) {
		new PretService().create(dto);
	}

	public void updatePret(PretDTO dto, int id) {
		new PretService().update(dto, id);
	}

	public boolean deletePret(int id) {
		return new PretService().delete(id);
	}
}
