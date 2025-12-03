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

    }

    public List<Chaussette> rechercherChaussette(String couleur, String taille) {

    }
}
