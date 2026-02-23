package dao;

import database.HibernateUtil;
import models.Client;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ClientDAO implements IClientDAO {

    @Override
    public boolean create(Client c) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(c);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("Failed to create client: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Client c) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(c);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("Failed to update client: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Client c = session.get(Client.class, id);
            if (c != null) {
                session.remove(c);
                tx.commit();
                return true;
            }
            if (tx != null) tx.rollback();
            return false;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("Failed to delete client id=" + id + ": " + e.getMessage());
            return false;
        }
    }

    @Override
    public Collection<Client> retreive() {
        List<Client> clients = new ArrayList<>();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            clients = session.createSelectionQuery("from Client", Client.class).list();
        } catch (Exception e) {
            System.err.println("Failed to retrieve clients: " + e.getMessage());
        }
        return clients;
    }

    @Override
    public Client retreiveByID(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Client.class, id);
        } catch (Exception e) {
            System.err.println("Failed to retrieve client id=" + id + ": " + e.getMessage());
            return null;
        }
    }
}
