package app;

import dao.IClientDAO;
import dao.ClientDAO;
import models.Client;
import java.util.Collection;

public class ClientController {

    private static final IClientDAO clientDAO = new ClientDAO();

    public static boolean ajouterClient(Client c) {
        return clientDAO.create(c);
    }

    public static boolean modifierClient(Client c) {
        return clientDAO.update(c);
    }

    public static Client getClientByID(int id) {
        return clientDAO.retreiveByID(id);
    }

    public static Collection<Client> getAllClients() {
        return clientDAO.retreive();
    }

    public static boolean supprimerClient(int id) {
        return clientDAO.delete(id);
    }
}
