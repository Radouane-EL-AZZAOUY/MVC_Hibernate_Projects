package dao;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import bo.Client;

public class ClientDAO {

	public void create(Client client) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.persist(client);
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				throw e;
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
	}

	public void update(Client client) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.merge(client);
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				throw e;
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
	}

	public boolean delete(Client client) {
		if (client == null) return false;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.remove(client);
				tx.commit();
				return true;
			} catch (HibernateException e) {
				tx.rollback();
				return false;
			}
		} catch (HibernateException e) {
			e.printStackTrace();
			return false;
		}
	}

	public Client findById(int id) {
		Client c = null;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				c = session.find(Client.class, id);
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				e.printStackTrace();
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
		return c;
	}

	public List<Client> findAll() {
		List<Client> list = new ArrayList<>();
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				list = session.createQuery("from Client", Client.class).getResultList();
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				e.printStackTrace();
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
		return list;
	}
}
