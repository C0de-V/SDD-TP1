package cal.tp1;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;


public class App {
    public static void main(String[] args) throws IOException {
        HttpServer serveur = HttpServer.create(new InetSocketAddress(8000), 0);

        ServiceInventaire inventaire = new ServiceInventaire();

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

        serveur.createContext("/inventaire", new ControleurChaussette(inventaire));
        serveur.createContext("/ventes", new ControleurVente(inventaire));

        serveur.setExecutor(null);
        serveur.start();
    }
}




