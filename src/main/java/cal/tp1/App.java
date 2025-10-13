package cal.tp1;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class App {
    public static void main(String[] args) throws IOException {

        //Jeu de test
        Chaussette chaussette1 = new Chaussette();
        chaussette1.setIdentifiant(1);
        chaussette1.setCouleur("bleu");
        chaussette1.setTaille("M");
        chaussette1.setPrix(9.99);

        Chaussette chaussette2 = new Chaussette();
        chaussette2.setIdentifiant(2);
        chaussette2.setCouleur("orange");
        chaussette2.setTaille("M");
        chaussette2.setPrix(11.99);

        Chaussette chaussette3 = new Chaussette();
        chaussette3.setIdentifiant(3);
        chaussette3.setCouleur("rouge");
        chaussette3.setTaille("M");
        chaussette3.setPrix(2.99);

        Vente vente = new Vente();
        vente.setIdentifiant(100);
        vente.setDateVente(new Date());

        ServiceInventaire inventaire = new ServiceInventaire();
        ServiceVente serviceVente = new ServiceVente(inventaire);


        inventaire.ajouterChaussette(chaussette1);
        inventaire.ajouterChaussette(chaussette2);
        inventaire.ajouterChaussette(chaussette3);


        vente.ajouterChaussette(chaussette1);
        serviceVente.creerVente(vente);

        ControleurChaussette controleurChaussette = new ControleurChaussette(inventaire);
        ControleurVente controleurVente = new ControleurVente(serviceVente);


        HttpServer serveur = HttpServer.create(new InetSocketAddress(8000), 0);

        serveur.createContext("/accueil", new HttpHandler() {
            @Override
            public void handle(HttpExchange echange) throws IOException {
                String response = "Bienvenue sur la page d'accueil !";
                echange.sendResponseHeaders(200, response.length());
                OutputStream os = echange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        serveur.createContext("/inventaire", controleurChaussette );
        serveur.createContext("/ventes", controleurVente);

        serveur.setExecutor(null);
        serveur.start();
    }
}




