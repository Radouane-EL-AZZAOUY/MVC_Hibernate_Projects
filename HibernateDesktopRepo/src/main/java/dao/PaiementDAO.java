package dao;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import bo.Paiement;

public class PaiementDAO {

	public void create(Paiement p) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.persist(p);
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				throw e;
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
	}

	public Paiement findById(int id) {
		Paiement p = null;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				p = session.get(Paiement.class, id);
				if (p != null && p.getCommande() != null) {
					p.getCommande().getIdcmd();
				}
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				e.printStackTrace();
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
		return p;
	}

	@SuppressWarnings("unchecked")
	public List<Paiement> findAll() {
		List<Paiement> list = new ArrayList<>();
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				list = session.createQuery("from Paiement p order by p.datePaiement desc", Paiement.class).getResultList();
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

	public boolean delete(Paiement p) {
		if (p == null) return false;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.remove(p);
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
}
