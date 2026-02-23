package controller;

import java.util.List;

import dto.ClientDTO;
import service.ClientService;

public class ClientController {

	public List<ClientDTO> getListClients() {
		return new ClientService().retreive();
	}

	public void ajouterClient(ClientDTO clientdto) {
		new ClientService().create(clientdto);
	}

	public void modifierClient(ClientDTO clientdto, int id) {
		new ClientService().update(clientdto, id);
	}

	public boolean supprimerClient(int id) {
		return new ClientService().delete(id);
	}

	public ClientDTO getClientDTO(int id) {
		return new ClientService().getClientDTO(id);
	}
}
