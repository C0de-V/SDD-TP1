package cal.tp1;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ServiceVente {
    private final List<Vente> ventes = new ArrayList<>();
    private final ServiceInventaire serviceInventaire;

    public ServiceVente(ServiceInventaire serviceInventaire) {
        this.serviceInventaire = serviceInventaire;
    }

    public void creerVente(Vente v) {
        ventes.add(v);

        for (Chaussette chaussette : v.getChaussettes()) {
            serviceInventaire.supprimerChaussette(chaussette.getIdentifiant());
        }
    }

    public void annulerVente (int id) {
        for (int i = 0; i < ventes.size(); i++){
            Vente vente = ventes.get(i);

            if (ventes.get(i).getIdentifiant() == id){
                for (Chaussette chaussette : vente.getChaussettes()){
                    serviceInventaire.ajouterChaussette(chaussette);
                }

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

    public List<Vente> rechercherVenteParDate (Date date) {
        List<Vente> resultats = new ArrayList<>();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String dateRechercheStr = dateFormat.format(date);

        for (Vente vente : ventes) {
            String dateVenteStr = dateFormat.format(vente.getDateVente());
            if (dateVenteStr.equals(dateRechercheStr)) {
                resultats.add(vente);
            }
        }
        return resultats;
    }
}
