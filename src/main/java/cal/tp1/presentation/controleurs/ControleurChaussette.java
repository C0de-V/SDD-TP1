package cal.tp1.presentation.controleurs;

import cal.tp1.metier.modeles.Chaussette;
import cal.tp1.metier.services.ServiceInventaire;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

public class ControleurChaussette implements HttpHandler {

    private final ServiceInventaire serviceInventaire;

    public ControleurChaussette (ServiceInventaire serviceInventaire) {
        this.serviceInventaire = serviceInventaire;
    }


    public void handle (HttpExchange echange) throws IOException {
        try {
            String typeRequete = echange.getRequestMethod();

            switch (typeRequete) {
                case "GET":
                    String filtre = echange.getRequestURI().getQuery();

                    if (filtre != null && filtre.contains("couleur=")) {
                        String couleur = filtre.split("couleur=")[1];
                        if (filtre.contains("&taille=")) {
                            String[] parties = filtre.split("&taille=");
                            couleur = parties[0].split("couleur=")[1];
                            String taille = parties[1];
                            rechercherChaussettes(echange, couleur, taille);
                        } else {
                            rechercherChaussettes(echange, couleur, null);
                        }
                    } else {
                        if (filtre != null && filtre.contains("taille=")) {
                            String taille = filtre.split("taille=")[1];

                            rechercherChaussettes(echange, null, taille);
                        } else {
                            listerChaussettes(echange);
                        }
                    }
                    break;
                case "POST":
                    ajouterChaussette(echange);
                    break;
                case "PUT":
                    String filtrePut = echange.getRequestURI().getQuery();

                    if (filtrePut != null && filtrePut.contains("id=")) {
                        int id = Integer.parseInt(filtrePut.split("id=")[1]);
                        modifierChaussette(echange, id);
                    } else {
                        echange.sendResponseHeaders(400, -1);
                    }
                    break;
                case "DELETE":
                    String filtreDelete = echange.getRequestURI().getQuery();

                    if (filtreDelete != null && filtreDelete.contains("id=")) {
                        int id = Integer.parseInt(filtreDelete.split("id=")[1]);
                        supprimerChaussette(echange, id);
                    } else {
                        echange.sendResponseHeaders(400, -1);
                    }
                    break;
                default:
                    echange.sendResponseHeaders(405, -1);
                    break;
            }
        } catch (IllegalArgumentException e) {
            envoyerErreur(echange, 400, e.getMessage());
        } catch (SQLException e) {
            envoyerErreur(echange, 500, "Erreur de base de données: " + e.getMessage());
        } catch (IOException e) {
            envoyerErreur(echange, 400, "Requête invalide: " + e.getMessage());
        } catch (Exception e) {
            envoyerErreur(echange, 500, "Erreur interne du serveur");
        }
    }


    private void ajouterChaussette (HttpExchange echange) throws IOException, SQLException {
        InputStream corpRequete = echange.getRequestBody();
        InputStreamReader lecteur = new InputStreamReader(corpRequete, StandardCharsets.UTF_8);

        ObjectMapper mapper = new ObjectMapper();

        Chaussette chaussette = mapper.readValue(lecteur, Chaussette.class);


        serviceInventaire.ajouterChaussette(chaussette);

        String reponse = "{\"message\":\"La chaussette a bien été ajoutée\",\"chaussette\":" +
                mapper.writeValueAsString(chaussette) + "}";
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(201, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }

    private void modifierChaussette (HttpExchange echange, int id) throws IOException, SQLException{
        InputStream corpRequete = echange.getRequestBody();
        InputStreamReader lecteur = new InputStreamReader(corpRequete, StandardCharsets.UTF_8);

        ObjectMapper mapper = new ObjectMapper();

        Chaussette chaussette = mapper.readValue(lecteur, Chaussette.class);

        chaussette.setIdentifiant(id);

        serviceInventaire.modifierChaussette(id, chaussette);

        String reponse = "{\"message\":\"La chaussette a bien été modifiée\",\"chaussette\":" +
                mapper.writeValueAsString(chaussette) + "}";
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(200, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }

    private void supprimerChaussette (HttpExchange echange, int id) throws SQLException, IOException{
        serviceInventaire.supprimerChaussette(id);

        String reponse = "La chaussette a bien été supprimée";
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        echange.sendResponseHeaders(200, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }

    private void listerChaussettes (HttpExchange echange) throws IOException, SQLException {
        List<Chaussette> chaussettes = serviceInventaire.listerChaussettes();

        ObjectMapper mapper = new ObjectMapper();

        String reponse = mapper.writeValueAsString(chaussettes);
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(200, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }

    private void rechercherChaussettes (HttpExchange echange, String couleur, String taille) throws IOException, SQLException {
        List<Chaussette> resultats = serviceInventaire.rechercherChaussette(couleur, taille);

        ObjectMapper mapper = new ObjectMapper();

        String reponse = mapper.writeValueAsString(resultats);
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(200, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }


    private void envoyerErreur(HttpExchange echange, int code, String message) throws IOException {
        byte[] reponseEncodee = message.getBytes(StandardCharsets.UTF_8);
        echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        echange.sendResponseHeaders(code, reponseEncodee.length);
        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }
}
