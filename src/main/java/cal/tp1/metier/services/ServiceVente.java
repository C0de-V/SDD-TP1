package cal.tp1.metier.services;

import cal.tp1.donnes.VenteDAO;
import cal.tp1.metier.modeles.Vente;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;


public class ServiceVente {

    private final VenteDAO dao;

    public ServiceVente(VenteDAO daoVente) {
        dao = daoVente;
    }

    public void creerVente(Vente v) throws SQLException {
        if (v == null) {
            throw new IllegalArgumentException("La vente ne peut pas être null");
        }

        if (v.getDateVente() == null) {
            throw new IllegalArgumentException("La date de vente est obligatoire");
        }

        if (v.getChaussettesId() == null || v.getChaussettesId().isEmpty()) {
            throw new IllegalArgumentException("La vente doit contenir au moins une chaussette");
        }

        if (!chaussettesDisponible(v)) {
            throw new IllegalArgumentException("Une ou plusieurs chaussettes ne sont pas disponibles ");
        }

        dao.creerVente(v);
    }

    public void annulerVente (int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("L'ID doit être un nombre positif");
        }

        if (!venteExiste(id)) {
            throw new IllegalArgumentException("La vente avec l'ID " + id + " n'existe pas");
        }

        dao.annulerVente(id);
    }

    public List<Vente> listerVentes() throws SQLException {
        return dao.listerVentes();
    }

    public Vente rechercherVente(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("L'ID doit être un nombre positif");
        }

        if (!venteExiste(id)) {
            throw new IllegalArgumentException("La vente avec l'ID " + id + " n'existe pas");
        }

        return dao.rechercherVente(id);
    }

    public List<Vente> rechercherVenteParDate (Date date) throws SQLException {
        if (date == null) {
            throw new IllegalArgumentException("La date ne peut pas être null");
        }

        return dao.rechercherVenteParDate(date);
    }

    public List<Vente> rechercherVenteEntreDates (Date dateDebut, Date dateFin) throws SQLException {
        if (dateDebut == null) {
            throw new IllegalArgumentException("La date de début ne peut pas être null");
        }

        if (dateFin == null) {
            throw new IllegalArgumentException("La date de fin ne peut pas être null");
        }

        if (dateDebut.after(dateFin)) {
            throw new IllegalArgumentException("La date de début doit être antérieure à la date de fin");
        }

        return dao.rechercherVenteEntreDates(dateDebut, dateFin);
    }



    private boolean venteExiste(int id) throws SQLException {
        List<Vente> toutesVentes = dao.listerVentes();

        for (Vente vente : toutesVentes) {
            if (vente.getIdentifiant() == id) {
                return true;
            }
        }
        return false;
    }


    private boolean chaussettesDisponible(Vente v) throws SQLException {
        if (v == null || v.getChaussettesId() == null || v.getChaussettesId().isEmpty()) {
            return false;
        }

        List<Integer> chaussettesDispo = dao.getChaussettesDisponibles();

        for (Integer id : v.getChaussettesId()) {
            if (!chaussettesDispo.contains(id)) {
                return false;
            }
        }

        return true;
    }
}
