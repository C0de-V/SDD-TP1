package cal.tp1.donnes;

import cal.tp1.metier.modeles.Vente;

import javax.sql.DataSource;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VenteDAO {
    DataSource dataSource;

    public VenteDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }


    public void creerVente(Vente v) {
        // DEBUG au début
        System.out.println("=== DEBUG creerVente ===");
        System.out.println("Date reçue: " + v.getDateVente());
        System.out.println("Timestamp: " + v.getDateVente().getTime());

        // Formater pour voir l'heure
        SimpleDateFormat sdfFull = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");
        System.out.println("Date complète: " + sdfFull.format(v.getDateVente()));




        //Verification de la disponiblite des chaussettes
        for (Integer chaussetteId : v.getChaussettesId()) {
            String checkSQL = "SELECT * FROM Chaussette WHERE id = ? AND disponible = true";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(checkSQL)) {

                pstmt.setInt(1, chaussetteId);
                ResultSet rs = pstmt.executeQuery();

                if (!rs.next()) {
                    throw new RuntimeException("Chaussette " + chaussetteId + " n'existe pas ou n'est pas disponible");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        //Trouve le total de la vente
        double total = 0.0;
        for (Integer chaussetteId : v.getChaussettesId()) {
            String prixSQL = "SELECT prix FROM Chaussette WHERE id = ?";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement prixStmt = conn.prepareStatement(prixSQL)) {

                prixStmt.setInt(1, chaussetteId);

                ResultSet rs = prixStmt.executeQuery();
                if (rs.next()) {
                    total += rs.getDouble("prix");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        v.setTotal(total);


        //Creer la vente
        String venteSQL = "INSERT INTO Vente (dateVente, total) VALUES (?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(venteSQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setDate(1, new java.sql.Date(v.getDateVente().getTime())); //Code AI pour la date


            pstmt.setDouble(2, total);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    v.setIdentifiant(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        //On fait le lien entre la vente et la chaussette (1 par une)
        String linkSQL = "INSERT INTO Vente_Chaussette (vente_id, chaussette_id) VALUES (?, ?)";
        String updateSQL = "UPDATE Chaussette SET disponible = false WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement linkStmt = conn.prepareStatement(linkSQL);
             PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {

            for (Integer chaussetteId : v.getChaussettesId()) {

                linkStmt.setInt(1, v.getIdentifiant());
                linkStmt.setInt(2, chaussetteId);
                linkStmt.executeUpdate();

                updateStmt.setInt(1, chaussetteId);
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

                List<Integer> chaussetteIds = getChaussettesIdsPourVente(vente.getIdentifiant());
                vente.setChaussettesId(chaussetteIds);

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

                List<Integer> chaussetteIds = getChaussettesIdsPourVente(vente.getIdentifiant());
                vente.setChaussettesId(chaussetteIds);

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

                List<Integer> chaussetteIds = getChaussettesIdsPourVente(vente.getIdentifiant());
                vente.setChaussettesId(chaussetteIds);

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

                List<Integer> chaussetteIds = getChaussettesIdsPourVente(vente.getIdentifiant());
                vente.setChaussettesId(chaussetteIds);

                ventes.add(vente);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return ventes;
    }




    private List<Integer> getChaussettesIdsPourVente (int venteId) {
        List<Integer> idChaussettes = new ArrayList<>();
        String sql = "SELECT chaussette_id FROM Vente_Chaussette WHERE vente_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, venteId);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                idChaussettes.add(rs.getInt("chaussette_id"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return idChaussettes;
    }
}
