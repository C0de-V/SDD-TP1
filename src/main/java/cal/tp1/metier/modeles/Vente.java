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
    private List<Integer> chaussettesId = new ArrayList<>();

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

    public void setIdentifiant(int identifiant) {
        this.identifiant = identifiant;
    }



    public List<Integer> getChaussettesId() {
        return chaussettesId;
    }

    public void setChaussettesId(List<Integer> chaussettesId) {
        this.chaussettesId = chaussettesId;
    }



    public Date getDateVente() {
        return dateVente;
    }

    public void setDateVente(Date dateVente) {
        this.dateVente = dateVente;
    }


    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void ajouterChaussette (int chaussette) {
        chaussettesId.add(chaussette);

    }
}
