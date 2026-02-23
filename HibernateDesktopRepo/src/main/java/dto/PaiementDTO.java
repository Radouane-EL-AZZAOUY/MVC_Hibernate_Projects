package dto;

import java.util.Date;

public class PaiementDTO {
	private int idp;
	private float montant;
	private Date datePaiement;
	private int idcmd;

	public int getIdp() { return idp; }
	public void setIdp(int idp) { this.idp = idp; }
	public float getMontant() { return montant; }
	public void setMontant(float montant) { this.montant = montant; }
	public Date getDatePaiement() { return datePaiement; }
	public void setDatePaiement(Date datePaiement) { this.datePaiement = datePaiement; }
	public int getIdcmd() { return idcmd; }
	public void setIdcmd(int idcmd) { this.idcmd = idcmd; }
}
