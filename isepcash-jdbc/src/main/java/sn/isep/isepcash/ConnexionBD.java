package sn.isep.isepcash;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnexionBD {
    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    public ConnexionBD(String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    public static ConnexionBD depuisFichier(String ressource) throws IOException {
        Properties p = new Properties();
        try (InputStream in = ConnexionBD.class.getClassLoader().getResourceAsStream(ressource)) {
            if (in == null) {
                throw new IOException("Fichier de configuration introuvable : " + ressource);
            }
            p.load(in);
        }
        return new ConnexionBD(p.getProperty("db.url"),
                               p.getProperty("db.user"),
                               p.getProperty("db.password"));
    }

    public Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }
}
