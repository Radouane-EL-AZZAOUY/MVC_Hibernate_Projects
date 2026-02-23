package dao;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import bo.Produit;

public class ProduitDAO {

	public List<Produit> retreive() {
		List<Produit> liste = new ArrayList<>();
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				liste = session.createQuery("from Produit P where P.qtstock > 0", Produit.class).getResultList();
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				e.printStackTrace();
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
		return liste;
	}

	public List<Produit> findAll() {
		List<Produit> liste = new ArrayList<>();
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				liste = session.createQuery("from Produit", Produit.class).getResultList();
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				e.printStackTrace();
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
		return liste;
	}

	public Produit findById(int id) {
		Produit p = null;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				p = session.find(Produit.class, id);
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

	public void create(Produit produit) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.persist(produit);
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				throw e;
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
	}

	public void update(Produit produit) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.merge(produit);
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				throw e;
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
	}

	public boolean delete(Produit produit) {
		if (produit == null) return false;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.remove(produit);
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
