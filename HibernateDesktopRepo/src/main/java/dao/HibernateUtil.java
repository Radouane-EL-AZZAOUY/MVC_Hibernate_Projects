package dao;

import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

	public static SessionFactory getSessionFactory() {
		try {
			Configuration config = new Configuration();
			return config.configure("dao/hibernate.cfg.xml").buildSessionFactory();
		} catch (HibernateException e) {
			e.printStackTrace();
			return null;
		}
	}

	public static void main(String[] argv) {
		HibernateUtil.getSessionFactory();
	}
}
