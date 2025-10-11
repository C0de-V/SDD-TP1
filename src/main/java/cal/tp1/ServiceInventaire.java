package cal.tp1;

import java.util.ArrayList;
import java.util.List;

public class ServiceInventaire {
    private final List<Chaussette> inventaire = new ArrayList<>();

    public void ajouterChaussette (Chaussette c) {
        inventaire.add(c);
    }

    public void modifierChaussette (int id, Chaussette c){
        for (int i = 0; i < inventaire.size(); i++) {
            if (inventaire.get(i).getIdentifiant() == id) {
                inventaire.set(i, c);
                break;
            }
        }
    }

    public void supprimerChaussette (int id) {
        for (int i = 0; i < inventaire.size(); i++) {
            Chaussette c = inventaire.get(i);
            if (c.getIdentifiant() == id) {
                inventaire.remove(i);
                break;
            }
        }
    }

    public List<Chaussette> listerChaussettes(){
        return inventaire;
    }

    public List<Chaussette> rechercherChaussette(String couleur, String taille) {
        List<Chaussette> resultat = new ArrayList<>();

        for (Chaussette chaussette: inventaire) {
            boolean chaussetteCorrespondante = true;

            if (chaussette.getCouleur().equalsIgnoreCase(couleur)){
                chaussetteCorrespondante = false;
            }

            if (chaussette.getTaille().equalsIgnoreCase(taille)) {
                chaussetteCorrespondante = false;
            }

            if (chaussetteCorrespondante) {
                resultat.add(chaussette);
            }
        }
        return resultat;
    }
}
