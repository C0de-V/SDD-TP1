package cal.tp1.donnes;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class BaseDeDonnesUtil {
    private static HikariDataSource dataSource;

    public static void initialiser() {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:h2:./data/hackathonDB");
        config.setUsername("HautLesBasDB");
        config.setPassword("1234");
        config.setDriverClassName("org.h2.Driver");

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);

        config.setPoolName("PoolH2Principal");

        config.setConnectionTestQuery("SELECT 1");

        config.setAutoCommit(true);


        dataSource = new HikariDataSource(config);

        System.out.println("✓ Pool de connexion initialisé");

        String creationTableChaussetteSQL =
                        "CREATE TABLE IF NOT EXISTS Chaussette (" +
                        " id INT PRIMARY KEY AUTO_INCREMENT," +
                        " couleur VARCHAR(50) NOT NULL," +
                        " taille VARCHAR(10) NOT NULL," +
                        " typeTissu VARCHAR(50) NOT NULL," +
                        " prix DOUBLE NOT NULL," +
                        " disponible BOOLEAN DEFAULT TRUE" +
                        ");";

        String creationTableVenteSQL =
                "CREATE TABLE IF NOT EXISTS Vente (" +
                        " id INT PRIMARY KEY AUTO_INCREMENT," +
                        " dateVente DATE NOT NULL," +
                        " total DOUBLE NOT NULL" +
                        ");" +

                        "CREATE TABLE IF NOT EXISTS Vente_Chaussette (" +
                        " vente_id INT NOT NULL," +
                        " chaussette_id INT NOT NULL," +
                        " PRIMARY KEY (vente_id, chaussette_id)," +
                        " FOREIGN KEY (vente_id) REFERENCES Vente(id) ON DELETE CASCADE," +
                        " FOREIGN KEY (chaussette_id) REFERENCES Chaussette(id) ON DELETE CASCADE" +
                        ");";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(creationTableChaussetteSQL);
            stmt.execute(creationTableVenteSQL);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static DataSource obtenirDataSource() {
        if (dataSource == null) {
            throw new IllegalStateException(
                    "Le pool n'est pas initialisé. Appelez initialiser() d'abord."
            );
        }
        return dataSource;
    }

    public static void fermer() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("✓ Pool de connexion fermé");
        }
    }
}
