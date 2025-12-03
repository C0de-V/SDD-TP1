package cal.tp1.presentation;

import cal.tp1.donnes.BaseDeDonnesUtil;
import cal.tp1.donnes.InventaireDAO;
import cal.tp1.donnes.VenteDAO;
import cal.tp1.metier.services.ServiceInventaire;
import cal.tp1.metier.services.ServiceVente;
import cal.tp1.presentation.controleurs.ControleurChaussette;
import cal.tp1.presentation.controleurs.ControleurVente;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;


public class App {
    public static void main(String[] args) throws IOException {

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

        BaseDeDonnesUtil.initialiser();
        DataSource dataSource = BaseDeDonnesUtil.obtenirDataSource();

        InventaireDAO invDAO = new InventaireDAO(dataSource);
        ServiceInventaire serviceInventaire = new ServiceInventaire(invDAO);

        VenteDAO venDAO = new VenteDAO(dataSource);
        ServiceVente serviceVente = new ServiceVente(venDAO);

        ControleurChaussette controleurChaussette = new ControleurChaussette(serviceInventaire);
        ControleurVente controleurVente = new ControleurVente(serviceVente);


        serveur.createContext("/inventaire", controleurChaussette);
        serveur.createContext("/ventes", controleurVente);

        serveur.setExecutor(null);
        serveur.start();
    }
}




