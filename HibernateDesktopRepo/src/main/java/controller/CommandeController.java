package controller;

import java.util.List;

import dto.ClientDTO;
import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;
import service.CommandeService;

public class CommandeController {

	public CommandeDTO createCommande() {
		return CommandeService.createCommandDTO();
	}

	public CommandeDTO getCommande() {
		return new CommandeService().getCommandeDTO();
	}

	public List<CommandeDTO> getAllCommandes() {
		return new CommandeService().listAll();
	}

	public CommandeDTO getCommandeDTOById(int idcmd) {
		return new CommandeService().getCommandeDTOById(idcmd);
	}

	public void ajouterLigne(Ligne_CommandeDTO ligne) {
		new CommandeService().addLigne(ligne);
	}

	public void associerClient(ClientDTO dto) {
		new CommandeService().addClient(dto);
	}

	public void saveCommande(CommandeDTO commande) {
		new CommandeService().save(commande);
	}

	public void initialiserCommande() {
		new CommandeService().initialiserCommande();
	}

	public void removeLigneByProduitId(int produitId) {
		new CommandeService().removeLigneByProduitId(produitId);
	}
}
