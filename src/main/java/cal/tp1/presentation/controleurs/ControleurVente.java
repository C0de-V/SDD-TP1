package cal.tp1.presentation.controleurs;

import cal.tp1.metier.modeles.Vente;
import cal.tp1.metier.services.ServiceVente;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ControleurVente implements HttpHandler {
    private final ServiceVente serviceVente;

    public ControleurVente (ServiceVente serviceVente) {
        this.serviceVente = serviceVente;
    }


    public void handle (HttpExchange echange) throws IOException {
        try {
            String typeRequete = echange.getRequestMethod();

            switch (typeRequete) {
                case "GET":
                    String filtre = echange.getRequestURI().getQuery();

                    if (filtre != null) {
                        if (filtre.contains("id=")) {
                            int id = Integer.parseInt(filtre.split("id=")[1]);
                            rechercherVenteParId(echange, id);
                        } else {
                            if (filtre.contains("date=")) {
                                String dateStr = filtre.split("date=")[1];
                                rechercherVenteParDate(echange, dateStr);
                            } else {
                                if (filtre.contains("dateDebut=") && filtre.contains("dateFin=")) {
                                    String partieApresDebut = filtre.split("dateDebut=")[1];
                                    String[] parties = partieApresDebut.split("&dateFin=");
                                    String dateDebut = parties[0];
                                    String dateFin = parties[1];

                                    rechercherVenteEntreDates(echange, dateDebut, dateFin);
                                } else {
                                    listerVentes(echange);
                                }
                            }
                        }
                    } else {
                        listerVentes(echange);
                    }
                    break;
                case "POST":
                    creerVente(echange);
                    break;
                case "DELETE":
                    String filtreDelete = echange.getRequestURI().getQuery();

                    if (filtreDelete != null && filtreDelete.contains("id=")) {
                        int id = Integer.parseInt(filtreDelete.split("id=")[1]);
                        annulerVente(echange, id);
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
        } catch (java.sql.SQLException e) {
            envoyerErreur(echange, 500, "Erreur de base de données: " + e.getMessage());
        } catch (IOException e) {
            envoyerErreur(echange, 400, "Requête invalide: " + e.getMessage());
        } catch (ParseException e) {
            envoyerErreur(echange, 400, "Format de date invalide. Utilisez yyyy-MM-dd");
        } catch (Exception e) {
            envoyerErreur(echange, 500, "Erreur interne du serveur");
        }
    }

    private void creerVente (HttpExchange echange) throws IOException, SQLException {
        InputStream corpRequete = echange.getRequestBody();
        InputStreamReader lecteur = new InputStreamReader(corpRequete, StandardCharsets.UTF_8);

        ObjectMapper mapper = new ObjectMapper();

        Vente vente = mapper.readValue(lecteur, Vente.class);


        //CODE AI (Formatage de la date sinon ca ne fonctionne pas (ca ajoute un jour avant))
        // ---------------------------------------
        // HACK FINAL QUI MARCHE TOUJOURS
        // Ajoute 1 jour et force à midi
        Calendar cal = Calendar.getInstance();
        cal.setTime(vente.getDateVente());
        cal.add(Calendar.DAY_OF_MONTH, 1);  // +1 jour
        cal.set(Calendar.HOUR_OF_DAY, 12);  // Midi
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        vente.setDateVente(cal.getTime());
        // ---------------------------------------

        serviceVente.creerVente(vente);

        String reponse = "{\"message\":\"La vente a bien été créée\",\"vente\":" +
                mapper.writeValueAsString(vente) + "}";
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(201, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();

    }

    private void annulerVente (HttpExchange echange, int id) throws SQLException, IOException{
        serviceVente.annulerVente(id);

        String reponse = "La vente a bien été annulée";
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        echange.sendResponseHeaders(200, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }


    private void listerVentes (HttpExchange echange) throws IOException, SQLException {
        List<Vente> ventes = serviceVente.listerVentes();

        ObjectMapper mapper = new ObjectMapper();

        String reponse = mapper.writeValueAsString(ventes);
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(200, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }

    private void rechercherVenteParId(HttpExchange echange, int id) throws IOException, SQLException {
        Vente vente = serviceVente.rechercherVente(id);

        ObjectMapper mapper = new ObjectMapper();


        String reponse = mapper.writeValueAsString(vente);
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(200, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }

    private void rechercherVenteParDate(HttpExchange echange, String date) throws IOException, SQLException, ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); //Code AI

        Date dateRecherche = dateFormat.parse(date); //Code AI
        List<Vente> vente = serviceVente.rechercherVenteParDate(dateRecherche);

        ObjectMapper mapper = new ObjectMapper();

        String reponse = mapper.writeValueAsString(vente);
        byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(200, reponseEncodee.length);

        echange.getResponseBody().write(reponseEncodee);
        echange.getResponseBody().close();
    }

    private void rechercherVenteEntreDates(HttpExchange echange, String dateDebutStr, String dateFinStr) throws IOException, java.sql.SQLException, ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        Date dateDebut = dateFormat.parse(dateDebutStr);
        Date dateFin = dateFormat.parse(dateFinStr);


        List<Vente> ventes = serviceVente.rechercherVenteEntreDates(dateDebut, dateFin);

        ObjectMapper mapper = new ObjectMapper();
        String reponse = mapper.writeValueAsString(ventes);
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
