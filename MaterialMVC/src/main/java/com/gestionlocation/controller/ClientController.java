package com.gestionlocation.controller;

import com.gestionlocation.dto.ClientDTO;
import com.gestionlocation.exception.NotFoundException;
import com.gestionlocation.service.ClientService;

import java.util.List;

public class ClientController {

    private final ClientService clientService = new ClientService();

    public List<ClientDTO> getAllClients() {
        return clientService.findAll();
    }

    public ClientDTO getClientById(int id) throws NotFoundException {
        return clientService.findById(id);
    }

    public void addClient(ClientDTO dto) {
        clientService.create(dto);
    }

    public void updateClient(ClientDTO dto) throws NotFoundException {
        clientService.update(dto);
    }

    public void deleteClient(int id) throws NotFoundException {
        clientService.delete(id);
    }

    public List<ClientDTO> searchClients(String keyword) {
        return clientService.search(keyword);
    }
}
