package service;

import java.util.List;
import java.util.stream.Collectors;

import bo.Commande;
import bo.Paiement;
import dao.CommandeDAO;
import dao.PaiementDAO;
import dto.PaiementDTO;

public class PaiementService {

	public List<PaiementDTO> findAll() {
		return new PaiementDAO().findAll().stream().map(this::fromPaiement).collect(Collectors.toList());
	}

	public PaiementDTO getById(int id) {
		Paiement p = new PaiementDAO().findById(id);
		return p != null ? fromPaiement(p) : null;
	}

	public void create(PaiementDTO dto) {
		Paiement p = toPaiement(dto);
		Commande cmd = new CommandeDAO().findById(dto.getIdcmd());
		if (cmd == null) throw new IllegalArgumentException("Commande introuvable.");
		p.setCommande(cmd);
		new PaiementDAO().create(p);
	}

	public boolean delete(int id) {
		Paiement p = new PaiementDAO().findById(id);
		return new PaiementDAO().delete(p);
	}

	private PaiementDTO fromPaiement(Paiement p) {
		PaiementDTO dto = new PaiementDTO();
		dto.setIdp(p.getIdp());
		dto.setMontant(p.getMontant());
		dto.setDatePaiement(p.getDatePaiement());
		if (p.getCommande() != null) dto.setIdcmd(p.getCommande().getIdcmd());
		return dto;
	}

	private Paiement toPaiement(PaiementDTO dto) {
		Paiement p = new Paiement();
		p.setMontant(dto.getMontant());
		p.setDatePaiement(dto.getDatePaiement());
		return p;
	}
}
