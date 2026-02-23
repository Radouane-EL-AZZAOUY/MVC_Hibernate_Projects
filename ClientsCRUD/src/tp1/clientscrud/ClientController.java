
package tp1.clientscrud;

import models.Client;
import dao.ClientDAO;
import dao.IClientDAO;
import java.util.Collection;

/**
 *
 * @author EL AZZAOUY RADOUANE
 */
public class ClientController {
    
    private static final IClientDAO _clientDAO = new ClientDAO();
    public ClientController() {
        // this._clientDAO = new ClientDAO(); 
    }
    
    public static boolean ajouterClient(Client c) {
        return ClientController._clientDAO.create(c);
    }
   
    public static boolean modifierClient(Client c) {
        return ClientController._clientDAO.update(c);
    }
    
    public static Client getClientByID(int id) {
        return ClientController._clientDAO.retreiveByID(id);
    }
  
    public static Collection<Client> getAllClients() {
        return ClientController._clientDAO.retreive();
    }
    
    public static boolean supprimerClient(int id) {
        return ClientController._clientDAO.delete(id);
    }
    
}
