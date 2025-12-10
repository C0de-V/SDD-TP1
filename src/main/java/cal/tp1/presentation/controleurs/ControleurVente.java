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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

public class ControleurVente implements HttpHandler {
    private final ServiceVente serviceVente;

    public ControleurVente (ServiceVente serviceVente) {
        this.serviceVente = serviceVente;
    }


    public void handle (HttpExchange echange) throws IOException {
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
    }

    private void creerVente (HttpExchange echange) {
        InputStream corpRequete = echange.getRequestBody();
        InputStreamReader lecteur = new InputStreamReader(corpRequete, StandardCharsets.UTF_8);

        ObjectMapper mapper = new ObjectMapper();

        try {
            Vente vente = mapper.readValue(lecteur, Vente.class);

            if (vente.getDateVente() == null || vente.getChaussettesId().isEmpty()) {
                echange.sendResponseHeaders(400, -1);
                return;
            }


            /*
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
            */


            System.out.println("Date corrigée: " + vente.getDateVente());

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
        try {
            Vente vente = serviceVente.rechercherVente(id);

            if (vente == null) {
                echange.sendResponseHeaders(404, -1);
                return;
            }

            ObjectMapper mapper = new ObjectMapper();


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

    private void rechercherVenteParDate(HttpExchange echange, String date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); //Code AI

        try {
            Date dateRecherche = dateFormat.parse(date); //Code AI
            List<Vente> vente = serviceVente.rechercherVenteParDate(dateRecherche);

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
        } catch (ParseException e) {
            try {
                echange.sendResponseHeaders(400, -1);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private void rechercherVenteEntreDates(HttpExchange echange, String dateDebutStr, String dateFinStr) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        try {
            Date dateDebut = dateFormat.parse(dateDebutStr);
            Date dateFin = dateFormat.parse(dateFinStr);

            if (dateFin.before(dateDebut)) {
                echange.sendResponseHeaders(400, -1);
                return;
            }

            List<Vente> ventes = serviceVente.rechercherVenteEntreDates(dateDebut, dateFin);

            ObjectMapper mapper = new ObjectMapper();
            String reponse = mapper.writeValueAsString(ventes);
            byte[] reponseEncodee = reponse.getBytes(StandardCharsets.UTF_8);

            echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            echange.sendResponseHeaders(200, reponseEncodee.length);

            echange.getResponseBody().write(reponseEncodee);
            echange.getResponseBody().close();

        } catch (IOException | ParseException ex) {
            throw new RuntimeException(ex);
        }
    }
}
