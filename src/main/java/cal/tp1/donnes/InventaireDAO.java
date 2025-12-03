package cal.tp1.donnes;

import cal.tp1.metier.modeles.Chaussette;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventaireDAO {
    DataSource dataSource;

    public InventaireDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }


    public void ajouterChaussette (Chaussette c) {
        String sql = "INSERT INTO Chaussette (couleur, taille, typeTissu, prix) VALUES (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);) {

            pstmt.setString(1, c.getCouleur());
            pstmt.setString(2, c.getTaille());
            pstmt.setString(3, c.getTypeTissu());
            pstmt.setDouble(4, c.getPrix());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setIdentifiant(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void modifierChaussette (int id, Chaussette c) {
        String sql = "UPDATE Chaussette SET couleur = ?, taille = ?, typeTissu = ?, prix = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, c.getCouleur());
            pstmt.setString(2, c.getTaille());
            pstmt.setString(3, c.getTypeTissu());
            pstmt.setDouble(4, c.getPrix());
            pstmt.setInt(5, id);

            int ligneAffectee = pstmt.executeUpdate();

            if (ligneAffectee == 0) {
                throw new RuntimeException("Aucune chaussette avec l'ID: " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void supprimerChaussette (int id){
        String sql = "DELETE FROM Chaussette WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            int ligneAffectee = pstmt.executeUpdate();

            if (ligneAffectee == 0) {
                throw new RuntimeException("Aucune chaussette avec l'ID: " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Chaussette> listerChaussettes(){
        List<Chaussette> chaussettes = new ArrayList<>();
        String sql = "SELECT * FROM Chaussette WHERE disponible = TRUE ORDER BY id";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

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

    public List<Chaussette> rechercherChaussette(String couleur, String taille) {
        List<Chaussette> resultat = new ArrayList<>();

        String sql;

        if (couleur != null && taille != null) {
            sql = "SELECT * FROM Chaussette WHERE couleur = ? AND taille = ? ORDER BY id";
        } else if (couleur != null) {
            sql = "SELECT * FROM Chaussette WHERE couleur = ? ORDER BY id";
        } else {
            sql = "SELECT * FROM Chaussette WHERE taille = ? ORDER BY id";
        }

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (couleur != null && taille != null) {
                pstmt.setString(1, couleur);
                pstmt.setString(2, taille);
            } else if (couleur != null) {
                pstmt.setString(1, couleur);
            } else {
                pstmt.setString(1, taille);
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Chaussette chaussette = new Chaussette();
                chaussette.setIdentifiant(rs.getInt("id"));
                chaussette.setCouleur(rs.getString("couleur"));
                chaussette.setTaille(rs.getString("taille"));
                chaussette.setTypeTissu(rs.getString("typeTissu"));
                chaussette.setPrix(rs.getDouble("prix"));
                resultat.add(chaussette);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return resultat;
    }
}
