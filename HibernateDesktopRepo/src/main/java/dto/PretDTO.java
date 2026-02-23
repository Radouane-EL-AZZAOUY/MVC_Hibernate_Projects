package dto;

import java.util.Date;

public class PretDTO {
	private int idpret;
	private float montant;
	private Date datePret;
	private boolean rembourse;
	private int idClient;

	public int getIdpret() { return idpret; }
	public void setIdpret(int idpret) { this.idpret = idpret; }
	public float getMontant() { return montant; }
	public void setMontant(float montant) { this.montant = montant; }
	public Date getDatePret() { return datePret; }
	public void setDatePret(Date datePret) { this.datePret = datePret; }
	public boolean isRembourse() { return rembourse; }
	public void setRembourse(boolean rembourse) { this.rembourse = rembourse; }
	public int getIdClient() { return idClient; }
	public void setIdClient(int idClient) { this.idClient = idClient; }
}
