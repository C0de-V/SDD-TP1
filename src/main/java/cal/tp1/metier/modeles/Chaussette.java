package cal.tp1.metier.modeles;

public class Chaussette {
    private int identifiant;
    private String couleur;
    private String taille;
    private String typeTissu;
    private double prix;

    public Chaussette (int id, String couleur, String taille, String typeTissu, double prix) {
        this.identifiant = id;
        this.couleur = couleur;
        this.taille = taille;
        this.typeTissu = typeTissu;
        this.prix = prix;
    }

    public Chaussette () {
    }

    public int getIdentifiant() {
        return identifiant;
    }

    public String getCouleur() {
        return couleur;
    }

    public String getTaille() {
        return taille;
    }

    public String getTypeTissu() {
        return typeTissu;
    }

    public double getPrix() {
        return prix;
    }

    public void setIdentifiant(int identifiant) {
        this.identifiant = identifiant;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    public void setTaille(String taille) {
        this.taille = taille;
    }

    public void setTypeTissu(String typeTissu) {
        this.typeTissu = typeTissu;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }
}


