package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.Map;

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
        System.out.println(g.ajouter(new Compte("771234567", "Doublon", "STD", 0)));

        g.lister().forEach(System.out::println);
        System.out.println("Recherche 781112233 : " + g.trouver("781112233"));
        System.out.println("Recherche 700000000 : " + g.trouver("700000000"));
        System.out.println("Comptes STD :");
        g.listerParType("STD").forEach(System.out::println);
        System.out.println("Solde >= 100000 :");
        g.soldeAuMoins(100000).forEach(System.out::println);

        for (Map.Entry<String, long[]> e : g.statistiquesParType().entrySet()) {
            System.out.println(e.getKey() + " : " + e.getValue()[0] + " compte(s), "
                    + e.getValue()[1] + " FCFA");
        }

        System.out.println("Depot sur 761010101 : " + g.deposer("761010101", 50000) + " ligne(s)");
        System.out.println("Depot sur 700000000 : " + g.deposer("700000000", 50000) + " ligne(s)");
        System.out.println("Nouveau titulaire : "
                + g.changerTitulaire("701234500", "Fatou Sarr Diallo") + " ligne(s)");
        System.out.println("Bonus PRM : " + g.bonusParType("PRM", 1000) + " ligne(s)");
        g.lister().forEach(System.out::println);

        System.out.println("Suppression 751112222 : " + g.supprimer("751112222") + " ligne(s)");
        System.out.println("Suppression 751112222 : " + g.supprimer("751112222") + " ligne(s)");
        g.deposer("701234500", -15000);
        System.out.println("Soldes nuls supprimes : " + g.supprimerSoldesNuls());
        g.lister().forEach(System.out::println);

        g.ajouterColonne("email VARCHAR(100)");
        g.ajouterColonne("ville VARCHAR(40) NOT NULL DEFAULT 'Dakar'");
        g.modifierColonne("titulaire VARCHAR(120) NOT NULL");
        g.renommerColonne("email", "courriel");
        g.colonnes().forEach(System.out::println);

        g.mettreAJour("UPDATE compte SET courriel = 'awa.diop@isep.sn', ville = 'Thies' "
                + "WHERE numero = '771234567'");
        g.contacts().forEach(System.out::println);

        g.supprimerColonne("courriel");
        System.out.println("Apres DROP COLUMN :");
        g.colonnes().forEach(System.out::println);
        g.lister().forEach(System.out::println);
    }
}