package service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import bo.Client;
import bo.Pret;
import dao.PretDAO;
import dto.PretDTO;
import exception.ClientNotFoundException;

public class PretService {

	public List<PretDTO> findAll() {
		return new PretDAO().findAll().stream().map(this::fromPret).collect(Collectors.toList());
	}

	public PretDTO getById(int id) {
		Pret p = new PretDAO().findById(id);
		return p != null ? fromPret(p) : null;
	}

	public void create(PretDTO dto) {
		Pret p = toPret(dto);
		Client c = new dao.ClientDAO().findById(dto.getIdClient());
		if (c == null) throw new ClientNotFoundException("Client introuvable.");
		p.setClient(c);
		new PretDAO().create(p);
	}

	public void update(PretDTO dto, int id) {
		PretDAO dao = new PretDAO();
		Optional<Pret> opt = Optional.ofNullable(dao.findById(id));
		if (opt.isPresent()) {
			Pret p = toPret(dto);
			p.setIdpret(id);
			p.setClient(opt.get().getClient());
			dao.update(p);
		}
	}

	public boolean delete(int id) {
		Pret p = new PretDAO().findById(id);
		return new PretDAO().delete(p);
	}

	private PretDTO fromPret(Pret p) {
		PretDTO dto = new PretDTO();
		dto.setIdpret(p.getIdpret());
		dto.setMontant(p.getMontant());
		dto.setDatePret(p.getDatePret());
		dto.setRembourse(p.isRembourse());
		if (p.getClient() != null) dto.setIdClient(p.getClient().getId());
		return dto;
	}

	private Pret toPret(PretDTO dto) {
		Pret p = new Pret();
		p.setMontant(dto.getMontant());
		p.setDatePret(dto.getDatePret());
		p.setRembourse(dto.isRembourse());
		return p;
	}
}
