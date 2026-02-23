package dao;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import bo.Commande;
import bo.Ligne_Commande;

public class CommandeDAO {

	public void create(Commande commande) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.save(commande);
				for (Ligne_Commande l : commande.getLignes()) {
					l.setCommande(commande);
					session.saveOrUpdate(l);
				}
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				throw e;
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
	}

	public Commande findById(int id) {
		Commande c = null;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				c = session.get(Commande.class, id);
				if (c != null) {
					c.getClient().getNom();
					if (c.getLignes() != null) {
						for (Ligne_Commande l : c.getLignes()) {
							l.getProduit().getLibelle();
						}
					}
				}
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

	public List<Commande> findAll() {
		List<Commande> list = new ArrayList<>();
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				list = session.createQuery("from Commande c order by c.datecmd desc", Commande.class).getResultList();
				// Initialize lazy collections while session is open to avoid LazyInitializationException
				for (Commande c : list) {
					if (c.getClient() != null) c.getClient().getNom();
					if (c.getLignes() != null) {
						for (Ligne_Commande l : c.getLignes()) {
							if (l.getProduit() != null) l.getProduit().getLibelle();
						}
					}
				}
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
