package cal.tp1.donnes;

import cal.tp1.metier.modeles.Chaussette;
import cal.tp1.metier.modeles.Vente;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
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
        List<Vente> ventes = new ArrayList<>();

        String sql = "SELECT * FROM Vente ORDER BY dateVente DESC";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Vente vente = new Vente();
                vente.setIdentifiant(rs.getInt("id"));
                vente.setDateVente(rs.getDate("dateVente"));
                vente.setTotal(rs.getDouble("total"));

                List<Chaussette> chaussettes = getChaussettesPourVente(vente.getIdentifiant());
                for (Chaussette chaussette : chaussettes) {
                    vente.ajouterChaussette(chaussette);
                }

                ventes.add(vente);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return ventes;
    }

    public Vente rechercherVente(int id) {
        String sql = "SELECT * FROM Vente WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Vente vente = new Vente();
                vente.setIdentifiant(rs.getInt("id"));
                vente.setDateVente(rs.getDate("dateVente"));
                vente.setTotal(rs.getDouble("total"));

                List<Chaussette> chaussettes = getChaussettesPourVente(id);
                for (Chaussette chaussette : chaussettes) {
                    vente.ajouterChaussette(chaussette);
                }

                return vente;
            } else {
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Vente> rechercherVenteParDate (Date date) {
        List<Vente> ventes = new ArrayList<>();

        String sql = "SELECT * FROM Vente WHERE dateVente = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, new java.sql.Date(date.getTime())); //Code ai pour la date

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Vente vente = new Vente();
                vente.setIdentifiant(rs.getInt("id"));
                vente.setDateVente(rs.getDate("dateVente"));
                vente.setTotal(rs.getDouble("total"));

                List<Chaussette> chaussettes = getChaussettesPourVente(vente.getIdentifiant());
                for (Chaussette chaussette : chaussettes) {
                    vente.ajouterChaussette(chaussette);
                }

                ventes.add(vente);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return ventes;
    }

    public List<Vente> rechercherVenteEntreDates (Date dateDebut, Date dateFin) {
        List<Vente> ventes = new ArrayList<>();
        String sql = "SELECT * FROM Vente WHERE dateVente BETWEEN ? AND ? ORDER BY dateVente DESC";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, new java.sql.Date(dateDebut.getTime())); //Code ai pour la date
            pstmt.setDate(2, new java.sql.Date(dateFin.getTime())); //Code ai pour la date

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Vente vente = new Vente();
                vente.setIdentifiant(rs.getInt("id"));
                vente.setDateVente(rs.getDate("dateVente"));
                vente.setTotal(rs.getDouble("total"));

                List<Chaussette> chaussettes = getChaussettesPourVente(vente.getIdentifiant());
                for (Chaussette chaussette : chaussettes) {
                    vente.ajouterChaussette(chaussette);
                }

                ventes.add(vente);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return ventes;
    }




    private List<Chaussette> getChaussettesPourVente (int venteId) {
        List<Chaussette> chaussettes = new ArrayList<>();
        String sql = "SELECT *" +
                "FROM Chaussette c JOIN Vente_Chaussette vc" +
                    "ON c.id = vc.chaussette_id " +
                "WHERE vc.vente_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, venteId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Chaussette chaussette = new Chaussette();
                chaussette.setIdentifiant(rs.getInt("id"));
                chaussette.setCouleur(rs.getString("couleur"));
                chaussette.setTaille(rs.getString("taille"));
                chaussette.setTypeTissu(rs.getString("typeTissu"));
                chaussette.setPrix(rs.getDouble("prix"));
                chaussettes.add(chaussette);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return chaussettes;
    }
}
