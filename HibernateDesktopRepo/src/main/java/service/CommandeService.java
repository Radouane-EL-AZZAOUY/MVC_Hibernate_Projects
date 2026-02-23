package service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import bo.Commande;
import dao.CommandeDAO;
import dto.ClientDTO;
import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;

public class CommandeService implements CommandeServiceInterface {
	private static CommandeDTO cmd;

	public static CommandeDTO createCommandDTO() {
		if (cmd == null) cmd = new CommandeDTO();
		return cmd;
	}
	@Override
	public CommandeDTO getCommandeDTO() {
		return cmd;
	}

	@Override
	public void addLigne(Ligne_CommandeDTO ligne) {
		cmd.getLignes().add(ligne);
		float total = 0;
		for (Ligne_CommandeDTO l : cmd.getLignes()) {
			total += l.getSous_total();
		}
		cmd.setTotal(total);
	}

	@Override
	public void addClient(ClientDTO dto) {
		cmd.setClient(dto);
	}

	/** Removes the order line for the given product and recalculates total. */
	@Override
	public void removeLigneByProduitId(int produitId) {
		if (cmd == null || cmd.getLignes() == null) return;
		cmd.getLignes().removeIf(l -> l.getProduit().getId() == produitId);
		float total = 0;
		for (Ligne_CommandeDTO l : cmd.getLignes()) {
			total += l.getSous_total();
		}
		cmd.setTotal(total);
	}

	@Override
	public void save(CommandeDTO commandedto) {
		new CommandeDAO().create(this.toCommande(commandedto));
		
	}
	public Commande toCommande(CommandeDTO commandedto) {
		Commande commande = new Commande();
		commande.setDatecmd(commandedto.getDatecmd());
		commande.setClient(new ClientService().toClient(commandedto.getClient()));
		commande.setLignes(commandedto.getLignes().stream()
				.map(ldto -> new Ligne_CommandeService().toLigne(ldto))
				.collect(Collectors.toList()));
		commande.setTotal(commandedto.getTotal());
		return commande;
	}

	public CommandeDTO fromCommande(Commande c) {
		if (c == null) return null;
		CommandeDTO dto = new CommandeDTO();
		dto.setIdcmd(c.getIdcmd());
		dto.setDatecmd(c.getDatecmd());
		dto.setClient(new ClientService().fromClient(c.getClient()));
		List<Ligne_CommandeDTO> lignes = new ArrayList<>();
		float total = 0;
		if (c.getLignes() != null) {
			for (bo.Ligne_Commande l : c.getLignes()) {
				Ligne_CommandeDTO ldto = new Ligne_CommandeService().fromLigne(l);
				lignes.add(ldto);
				total += ldto.getSous_total();
			}
		}
		dto.setLignes(lignes);
		// total is @Transient and not persisted; compute from sum of line sous_totals
		dto.setTotal(total);
		return dto;
	}

	public List<CommandeDTO> listAll() {
		return new CommandeDAO().findAll().stream()
				.map(this::fromCommande)
				.collect(Collectors.toList());
	}

	public CommandeDTO getCommandeDTOById(int idcmd) {
		Commande c = new CommandeDAO().findById(idcmd);
		return fromCommande(c);
	}

	@Override
	public void initialiserCommande() {
		cmd = null;
		createCommandDTO();
	}

}
