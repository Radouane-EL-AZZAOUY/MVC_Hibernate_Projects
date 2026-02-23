package dao;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import bo.Pret;

public class PretDAO {

	public void create(Pret p) {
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

	public void update(Pret p) {
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				session.merge(p);
				tx.commit();
			} catch (HibernateException e) {
				tx.rollback();
				throw e;
			}
		} catch (HibernateException e) {
			e.printStackTrace();
		}
	}

	public Pret findById(int id) {
		Pret p = null;
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				p = session.get(Pret.class, id);
				if (p != null && p.getClient() != null) {
					p.getClient().getNom();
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
	public List<Pret> findAll() {
		List<Pret> list = new ArrayList<>();
		try (Session session = HibernateUtil.getSessionFactory().openSession()) {
			Transaction tx = session.beginTransaction();
			try {
				list = session.createQuery("from Pret p order by p.datePret desc", Pret.class).getResultList();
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

	public boolean delete(Pret p) {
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
