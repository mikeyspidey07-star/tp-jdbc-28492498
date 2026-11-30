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
                    
        GestionComptes g = new GestionComptes(bd);

        g.creerTable();
        g.colonnes().forEach(System.out::println);
        }
    }
}