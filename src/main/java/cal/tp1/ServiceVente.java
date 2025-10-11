package cal.tp1;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ServiceVente {
    private List<Vente> ventes = new ArrayList<>();

    public void creerVente(Vente v) {
        ventes.add(v);
    }

    public void annulerVente (int id) {
        for (int i = 0; i < ventes.size(); i++){
            if (ventes.get(i).getIdentifiant() == id){
                ventes.remove(i);
                break;
            }
        }
    }

    public List<Vente> listerVentes() {
        return ventes;
    }

    public Vente rechercherVente(int id) {
        for (Vente vente : ventes) {
            if (vente.getIdentifiant() == id) {
                return vente;
            }
        }
        return null;
    }

    public Vente rechercherVenteParDate (Date date) {
        for (Vente vente : ventes) {
            if (vente.getDateVente().equals(date)) {
                return vente;
            }
        }
        return null;
    }
}
