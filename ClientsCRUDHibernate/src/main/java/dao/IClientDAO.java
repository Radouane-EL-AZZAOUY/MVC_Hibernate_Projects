package dao;

import models.Client;
import java.util.Collection;

public interface IClientDAO {
    boolean create(Client c);
    boolean update(Client c);
    boolean delete(int id);
    Collection<Client> retreive();
    Client retreiveByID(int id);
}
