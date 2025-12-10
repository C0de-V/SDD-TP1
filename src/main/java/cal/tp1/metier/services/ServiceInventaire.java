package cal.tp1.metier.services;

import cal.tp1.donnes.InventaireDAO;
import cal.tp1.metier.modeles.Chaussette;

import java.sql.SQLException;
import java.util.List;

public class ServiceInventaire {
    private final InventaireDAO dao;

    public ServiceInventaire (InventaireDAO daoInv) {
        dao = daoInv;
    }

    public void ajouterChaussette (Chaussette c) throws SQLException {
        if (c == null) {
            throw new IllegalArgumentException("La chaussette ne peut pas être null");
        }

        if (c.getCouleur() == null || c.getCouleur().trim().isEmpty()) {
            throw new IllegalArgumentException("La couleur est obligatoire");
        }

        if (c.getTaille() == null || c.getTaille().trim().isEmpty()) {
            throw new IllegalArgumentException("La taille est obligatoire");
        }

        if (c.getTypeTissu() == null || c.getTypeTissu().trim().isEmpty()) {
            throw new IllegalArgumentException("Le type de tissu est obligatoire");
        }

        if (c.getPrix() <= 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur à 0");
        }


        dao.ajouterChaussette(c);
    }

    public void modifierChaussette (int id, Chaussette c) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("L'ID doit être un nombre positif");
        }

        if (!chaussetteExiste(id)) {
            throw new IllegalArgumentException("La chaussette avec l'ID " + id + " n'existe pas");
        }

        if (c == null) {
            throw new IllegalArgumentException("La chaussette ne peut pas être null");
        }

        if (c.getCouleur() == null || c.getCouleur().trim().isEmpty()) {
            throw new IllegalArgumentException("La couleur est obligatoire");
        }

        if (c.getTaille() == null || c.getTaille().trim().isEmpty()) {
            throw new IllegalArgumentException("La taille est obligatoire");
        }

        if (c.getTypeTissu() == null || c.getTypeTissu().trim().isEmpty()) {
            throw new IllegalArgumentException("Le type de tissu est obligatoire");
        }

        if (c.getPrix() <= 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur à 0");
        }

        dao.modifierChaussette(id, c);
    }

    public void supprimerChaussette (int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("L'ID doit être un nombre positif");
        }

        if (!chaussetteExiste(id)) {
            throw new IllegalArgumentException("La chaussette avec l'ID " + id + " n'existe pas");
        }

        dao.supprimerChaussette(id);
    }

    public List<Chaussette> listerChaussettes() throws SQLException {
        return dao.listerChaussettes();
    }

    public List<Chaussette> rechercherChaussette(String couleur, String taille) throws SQLException {
        if ((couleur == null || couleur.trim().isEmpty()) &&
                (taille == null || taille.trim().isEmpty())) {
            throw new IllegalArgumentException("Au moins un paramètre de recherche (couleur ou taille) doit être fourni");
        }

        return dao.rechercherChaussette(couleur, taille);
    }


    public boolean chaussetteExiste(int id) throws SQLException {
        if (id <= 0) {
            return false;
        }

        List<Chaussette> toutesChaussettes = dao.recupererToutesChaussettes();

        for (Chaussette chaussette : toutesChaussettes) {
            if (chaussette.getIdentifiant() == id) {
                return true;
            }
        }
        return false;
    }
}
