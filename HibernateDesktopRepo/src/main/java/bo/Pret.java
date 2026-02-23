package bo;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Pret implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int idpret;
	private float montant;
	private Date datePret;
	private boolean rembourse;

	@ManyToOne
	@JoinColumn(name = "idclient")
	private Client client;

	public int getIdpret() {
		return idpret;
	}
	public void setIdpret(int idpret) {
		this.idpret = idpret;
	}
	public float getMontant() {
		return montant;
	}
	public void setMontant(float montant) {
		this.montant = montant;
	}
	public Date getDatePret() {
		return datePret;
	}
	public void setDatePret(Date datePret) {
		this.datePret = datePret;
	}
	public boolean isRembourse() {
		return rembourse;
	}
	public void setRembourse(boolean rembourse) {
		this.rembourse = rembourse;
	}
	public Client getClient() {
		return client;
	}
	public void setClient(Client client) {
		this.client = client;
	}
	public Pret() {}
}
