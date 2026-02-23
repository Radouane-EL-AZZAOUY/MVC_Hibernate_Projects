package service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import bo.Produit;
import dao.ProduitDAO;
import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;
import dto.ProduitDTO;
import exception.ProduitNotFoundException;

public class ProduitService implements ProduitServiceInterface {

	@Override
	public List<ProduitDTO> retreive() {
		return new ProduitDAO().retreive().stream().map(this::fromProduit).collect(Collectors.toList());
	}

	@Override
	public List<ProduitDTO> findAll() {
		return new ProduitDAO().findAll().stream().map(this::fromProduit).collect(Collectors.toList());
	}

	@Override
	public void create(ProduitDTO dto) {
		new ProduitDAO().create(toProduit(dto));
	}

	@Override
	public void update(ProduitDTO dto, int id) {
		ProduitDAO dao = new ProduitDAO();
		Optional<Produit> opt = Optional.ofNullable(dao.findById(id));
		if (opt.isPresent()) {
			Produit p = toProduit(dto);
			p.setId(id);
			dao.update(p);
		}
	}

	@Override
	public boolean delete(int id) {
		ProduitDAO dao = new ProduitDAO();
		Produit p = dao.findById(id);
		return p != null && dao.delete(p);
	}

	@Override
	public ProduitDTO getProduitDTO(int id) {
		ProduitDAO dao = new ProduitDAO();
		Optional<Produit> opt = Optional.ofNullable(dao.findById(id));
		if (opt.isPresent()) return fromProduit(opt.get());
		throw new ProduitNotFoundException("Produit introuvable! Choisir un autre Id.");
	}

	public ProduitDTO fromProduit(Produit produit) {
		ProduitDTO dto = new ProduitDTO();
		dto.setId(produit.getId());
		dto.setQtstock(produit.getQtstock());
		dto.setLibelle(produit.getLibelle());
		dto.setPrix(produit.getPrix());
		return dto;
	}

	public Produit toProduit(ProduitDTO dto) {
		Produit produit = new Produit();
		produit.setId(dto.getId());
		produit.setQtstock(dto.getQtstock());
		produit.setLibelle(dto.getLibelle());
		produit.setPrix(dto.getPrix());
		return produit;
	}

	public void decrease_stock() {
		CommandeDTO cmd = new CommandeService().getCommandeDTO();
		for (Ligne_CommandeDTO l : cmd.getLignes()) {
			ProduitDTO p = l.getProduit();
			p.setQtstock(p.getQtstock() - l.getQuantite());
			new ProduitDAO().update(toProduit(p));
		}
	}
}
