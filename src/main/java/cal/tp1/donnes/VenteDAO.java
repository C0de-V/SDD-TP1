package cal.tp1.donnes;

import cal.tp1.metier.modeles.Chaussette;
import cal.tp1.metier.modeles.Vente;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Date;
import java.util.List;

public class VenteDAO {
    DataSource dataSource;

    public VenteDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void creerVente(Vente v) {
        for (Chaussette chaussette : v.getChaussettes()) {
            String checkSQL = "SELECT * FROM Chaussette WHERE id = ? AND disponible = true";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(checkSQL)) {

                pstmt.setInt(1, chaussette.getIdentifiant());
                ResultSet rs = pstmt.executeQuery();

                if (!rs.next()) {
                    throw new RuntimeException("Chaussette " + chaussette.getIdentifiant() + " n'existe pas ou n'est pas disponible");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }



        // 3. Créer la vente
        String venteSQL = "INSERT INTO Vente (dateVente, total) VALUES (?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(venteSQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setDate(1, new java.sql.Date(v.getDateVente().getTime())); //Code AI pour la date
            pstmt.setDouble(2, v.calculerTotal());
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    v.setIdentifiant(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        String linkSQL = "INSERT INTO Vente_Chaussette (vente_id, chaussette_id) VALUES (?, ?)";
        String updateSQL = "UPDATE Chaussette SET disponible = false WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement linkStmt = conn.prepareStatement(linkSQL);
             PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {

            for (Chaussette chaussette : v.getChaussettes()) {

                linkStmt.setInt(1, v.getIdentifiant());
                linkStmt.setInt(2, chaussette.getIdentifiant());
                linkStmt.executeUpdate();

                updateStmt.setInt(1, chaussette.getIdentifiant());
                updateStmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void annulerVente (int id) {
        String updateSQL = "UPDATE Chaussette SET disponible = true WHERE id IN (SELECT chaussette_id FROM Vente_Chaussette WHERE vente_id = ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateSQL)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        String deleteSQL = "DELETE FROM Vente WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(deleteSQL)) {

            pstmt.setInt(1, id);

            int ligneAffectee = pstmt.executeUpdate();
            if (ligneAffectee == 0) {
                throw new RuntimeException("Aucune vente avec l'ID: " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Vente> listerVentes() {

    }

    public Vente rechercherVente(int id) {

    }

    public List<Vente> rechercherVenteParDate (Date date) {

    }

    public List<Vente> rechercherVenteEntreDates (Date dateDebut, Date dateFin) {
    }
}
