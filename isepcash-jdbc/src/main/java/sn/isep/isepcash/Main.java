package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Bonjour IsepCash");

        ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");
        try (Connection cx = bd.ouvrir()) {
            DatabaseMetaData meta = cx.getMetaData();
            System.out.println("Connecte a " + meta.getDatabaseProductName() + " "
                    + meta.getDatabaseProductVersion());
        }

        GestionComptes g = new GestionComptes(bd);

        g.creerTable();
        g.colonnes().forEach(System.out::println);

        System.out.println(g.ajouter(new Compte("771234567", "Awa Diop", "STD", 200000)));
        System.out.println(g.ajouter(new Compte("781112233", "Moussa Fall", "PRM", 300000)));
        System.out.println(g.ajouter(new Compte("701234500", "Fatou Sarr", "MAR", 15000)));
        System.out.println(g.ajouter(new Compte("761010101", "Ibrahima Ndiaye", "STD", 0)));
        System.out.println(g.ajouter(new Compte("751112222", "Khady Ba", "PRM", 0)));

        g.lister().forEach(System.out::println);
        System.out.println("Recherche 781112233 : " + g.trouver("781112233"));
        System.out.println("Recherche 700000000 : " + g.trouver("700000000"));
        System.out.println("Comptes STD :");
        g.listerParType("STD").forEach(System.out::println);
        System.out.println("Solde >= 100000 :");
        g.soldeAuMoins(100000).forEach(System.out::println);
    }
}