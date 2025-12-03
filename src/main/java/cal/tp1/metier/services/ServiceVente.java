package cal.tp1.metier.services;

import cal.tp1.donnes.VenteDAO;
import cal.tp1.metier.modeles.Vente;

import java.util.Date;
import java.util.List;


public class ServiceVente {

    private final VenteDAO dao;

    public ServiceVente(VenteDAO daoVente) {
        dao = daoVente;
    }

    public void creerVente(Vente v) {
       dao.creerVente(v);
    }

    public void annulerVente (int id) {
        dao.annulerVente(id);
    }

    public List<Vente> listerVentes() {
        return dao.listerVentes();
    }

    public Vente rechercherVente(int id) {
        return dao.rechercherVente(id);
    }

    public List<Vente> rechercherVenteParDate (Date date) {
        return dao.rechercherVenteParDate(date);
    }

    public List<Vente> rechercherVenteEntreDates (Date dateDebut, Date dateFin) {
        return dao.rechercherVenteEntreDates(dateDebut, dateFin);
    }
}
