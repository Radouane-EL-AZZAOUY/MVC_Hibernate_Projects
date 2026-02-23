
package dao;

import java.util.Collection;
import models.Client;

/**
 *
 * @author EL AZZAOUY RADOUANE
 */
public interface IClientDAO {
    public boolean create(Client c);
    public boolean update(Client c);
    public boolean delete(int id);
    public Collection<Client> retreive();
    public Client retreiveByID(int id);
}
