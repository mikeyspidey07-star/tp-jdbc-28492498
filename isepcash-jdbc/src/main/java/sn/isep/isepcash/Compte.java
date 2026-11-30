package sn.isep.isepcash;

public class Compte {
    private String numero;
    private String titulaire;
    private String type;
    private long solde;

    public Compte(String numero, String titulaire, String type, long solde) {
        this.numero = numero;
        this.titulaire = titulaire;
        this.type = type;
        this.solde = solde;
    }

    public String getNumero() { return numero; }
    public String getTitulaire() { return titulaire; }
    public String getType() { return type; }
    public long getSolde() { return solde; }

    @Override
    public String toString() {
        return "[" + type + "] " + numero + " " + titulaire + " " + solde + " FCFA";
    }
}