package cal.tp1;

import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class ControleurInventaire {

    ServiceInventaire serviceInventaire = new ServiceInventaire();

    public void handle(HttpExchange echange) throws IOException {
        String typeRequete = echange.getRequestMethod();
        try {
            switch (typeRequete) {
                case "GET":
                    break;
                case "POST":
                    ajouterPaireChaussette(echange);
                    break;
                case "PUT":
                    modifierChaussette(echange);
                    break;
                case "DELETE":
                    break;
                default:
                    echange.sendResponseHeaders(405, -1);
                    break;
            }
        } catch (SQLException e) {
            System.err.println("Erreur JDBC: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void ajouterPaireChaussette(HttpExchange echange) {
        InputStream corpRequete = echange.getRequestBody();
        InputStreamReader lecteur = new InputStreamReader(corpRequete, StandardCharsets.UTF_8);

        ObjectMapper mapper = new ObjectMapper();

        try {
            Chaussette chaussette = mapper.readValue(lecteur, Chaussette.class);

            serviceInventaire.ajouterChaussette(chaussette);

            String reponse = "La chaussette a bien été ajoutée";
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            echange.sendResponseHeaders(201, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void modifierChaussette (HttpExchange echange, int id) {
        InputStream corpRequete = echange.getRequestBody();
        InputStreamReader lecteur = new InputStreamReader(corpRequete, StandardCharsets.UTF_8);

        ObjectMapper mapper = new ObjectMapper();

        try {
            Chaussette chaussette = mapper.readValue(lecteur, Chaussette.class);

            serviceInventaire.modifierChaussette(id, chaussette);

            String reponse = "La chaussette a bien été modifiée";
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            echange.sendResponseHeaders(200, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void supprimerChaussette(HttpExchange echange, int id) {
        try {
            serviceInventaire.supprimerChaussette(id);

            String reponse = "La chaussette a bien été supprimée";
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            echange.sendResponseHeaders(200, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
