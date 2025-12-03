package cal.tp1.metier.modeles;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Vente {
    private int identifiant;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd") //Code AI
    private Date dateVente;
    private double total;
    private final List<Chaussette> chaussettes = new ArrayList<>();

    public Vente (int id, Date dateVente) {
        this.identifiant = id;
        this.dateVente = dateVente;
        this.total = 0.0;
    }

    public Vente (){
    }

    public int getIdentifiant() {
        return identifiant;
    }

    public Date getDateVente() {
        return dateVente;
    }

    public double getTotal() {
        return total;
    }

    public List<Chaussette> getChaussettes() {
        return chaussettes;
    }

    public void setIdentifiant(int identifiant) {
        this.identifiant = identifiant;
    }


    public void setDateVente(Date dateVente) {
        this.dateVente = dateVente;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void ajouterChaussette (Chaussette chaussette) {
        chaussettes.add(chaussette);
        total = calculerTotal();
    }

    public double calculerTotal(){
        double totalVente = 0.0;
        for (Chaussette chaussette : chaussettes) {
            totalVente += chaussette.getPrix();
        }
        return totalVente;
    }
}
