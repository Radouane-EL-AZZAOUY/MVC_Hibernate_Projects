package view_fx;

/**
 * Row model for Loans table (id, client name, montant, date, remboursé).
 */
public class LoanRow {
    private final int idpret;
    private final String clientName;
    private final double montant;
    private final String dateStr;
    private final String rembourseStr;

    public LoanRow(int idpret, String clientName, double montant, String dateStr, String rembourseStr) {
        this.idpret = idpret;
        this.clientName = clientName;
        this.montant = montant;
        this.dateStr = dateStr;
        this.rembourseStr = rembourseStr;
    }

    public int getIdpret() { return idpret; }
    public String getClientName() { return clientName; }
    public double getMontant() { return montant; }
    public String getDateStr() { return dateStr; }
    public String getRembourseStr() { return rembourseStr; }
}
