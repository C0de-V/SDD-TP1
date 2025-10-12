package cal.tp1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ControleurVente {
    ServiceVente serviceVente = new ServiceVente();

    public void handle (HttpExchange echange) throws IOException {
        String typeRequete = echange.getRequestMethod();

        switch (typeRequete) {
            case "GET":
                break;

            case "POST":
                break;

            case "PUT":

                break;
            case "DELETE":
                break;
            default:
                echange.sendResponseHeaders(405, -1);
                break;
        }
    }

    private void creerVente (HttpExchange echange) {
        InputStream corpRequete = echange.getRequestBody();
        InputStreamReader lecteur = new InputStreamReader(corpRequete, StandardCharsets.UTF_8);

        ObjectMapper mapper = new ObjectMapper();

        try {
            Vente vente = mapper.readValue(lecteur, Vente.class);

            serviceVente.creerVente(vente);

            String reponse = "La vente a bien été créée";
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            echange.sendResponseHeaders(201, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void annulerVente (HttpExchange echange, int id) {
        try {
            serviceVente.annulerVente(id);

            String reponse = "La vente a bien été annulée";
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            echange.sendResponseHeaders(200, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private void listerVentes (HttpExchange echange) {
        List<Vente> ventes = serviceVente.listerVentes();

        ObjectMapper mapper = new ObjectMapper();

        try {
            String reponse = mapper.writeValueAsString(ventes);
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            echange.sendResponseHeaders(200, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void rechercherVenteParId(HttpExchange echange, int id) {
        Vente vente = serviceVente.rechercherVente(id);

        ObjectMapper mapper = new ObjectMapper();

        try {
            String reponse = mapper.writeValueAsString(vente);
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            echange.sendResponseHeaders(200, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void rechercherVenteParDate(HttpExchange echange, String date) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date dateRecherche = dateFormat.parse(date);

        Vente vente = serviceVente.rechercherVenteParDate(dateRecherche);

        ObjectMapper mapper = new ObjectMapper();

        try {
            String reponse = mapper.writeValueAsString(vente);
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            echange.sendResponseHeaders(200, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
