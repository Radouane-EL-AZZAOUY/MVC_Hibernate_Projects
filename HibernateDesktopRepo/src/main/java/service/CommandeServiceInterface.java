package service;

import dto.ClientDTO;
import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;

public interface CommandeServiceInterface {
	CommandeDTO getCommandeDTO();
	void addLigne(Ligne_CommandeDTO ligne);
	void addClient(ClientDTO dto);
	void removeLigneByProduitId(int produitId);
	void save(CommandeDTO commandedto);
	void initialiserCommande();
}
