package cal.tp1.metier.services;

import cal.tp1.donnes.InventaireDAO;
import cal.tp1.metier.modeles.Chaussette;

import java.util.ArrayList;
import java.util.List;

public class ServiceInventaire {
    private final InventaireDAO dao;

    public ServiceInventaire (InventaireDAO daoInv) {
        dao = daoInv;
    }

    public void ajouterChaussette (Chaussette c) {
        dao.ajouterChaussette(c);
    }

    public void modifierChaussette (int id, Chaussette c){
        dao.modifierChaussette(id, c);
    }

    public void supprimerChaussette (int id) {
        dao.supprimerChaussette(id);
    }

    public List<Chaussette> listerChaussettes(){
        return dao.listerChaussettes();
    }

    public List<Chaussette> rechercherChaussette(String couleur, String taille) {
        return dao.rechercherChaussette(couleur, taille);
    }
}
