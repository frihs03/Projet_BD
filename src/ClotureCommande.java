import oracle.jdbc.driver.OracleDriver;

import java.sql.*;
import java.util.Scanner;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ClotureCommande {
    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";
    private final Scanner sc;

    public ClotureCommande(PasserCommande pc, Scanner sc){
        this.sc = sc;
        try {
            // Enregistrement du driver Oracle
            DriverManager.registerDriver(new OracleDriver());

            // Etablissement de la connexion
            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);

            // Demarrage de la transaction (implicite dans notre cas)
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(conn.TRANSACTION_SERIALIZABLE);

            // Les variables importantes
            double frais = 0;
            Timestamp dateLivraisonEstimee;
            double montantTotal = 0;
            HashMap<Integer, Float> liste_articlesCo = pc.getIdArticles();

            // Execution des requetes
            //A VERIFIER!!!!!!!!!!
            //mettre à jour le statut de la commande(statut prête si 2h sont déja passé)
            int id_commande = pc.getIdCommande();
            int mode_paiement = pc.getModePaiement();
            int mode_recup;
            if (mode_paiement==0){
                    System.out.print("Mode de récupération (0 -> livraison, 1 -> Retrait En boutique) : ");
                    mode_recup = sc.nextInt();
                    sc.nextLine();     
            } else {mode_recup = 1;}
            // Conversion en texte pour la BD
            String modeRecupText = (mode_recup == 0) ? "Livraison" : "Retrait";

            // Mise à jour dans la base
            PreparedStatement psMode = conn.prepareStatement(
                "UPDATE commande SET mode_recuperation = ? WHERE id_commande = ?"
            );

            psMode.setString(1, modeRecupText);
            psMode.setInt(2, id_commande);
            psMode.executeUpdate();
            psMode.close();
            
            System.out.println("Votre commande " + id_commande + " est validée !");
            //calculer et afficher les frais de livraison finaux 
            if (mode_recup == 0) {   // LIVRAISON

                // 1) RÉCUPÉRER L'ADRESSE DU CLIENT
                // ========================================================
                int idClient = pc.getIdClient();
                PreparedStatement psAdr = conn.prepareStatement(
                    "SELECT adresse_client " +
                    "FROM apouradresse A " +
                    "JOIN iddetermine I ON A.email_client = I.email_client " +
                    "WHERE I.id_client = ?"
                );
                psAdr.setInt(1, idClient);
                ResultSet rsAdr = psAdr.executeQuery();

                String adresse = null;

                if (rsAdr.next()) {
                    adresse = rsAdr.getString(1).toLowerCase();
                }

                rsAdr.close();
                psAdr.close();

                // 2) DÉTERMINER LE PAYS DU CLIENT
                // ========================================================

                System.out.print("Entrez votre pays de livraison : ");
                String saisiePays = sc.nextLine();
                String pays;

                if (saisiePays.contains("france") || saisiePays.equals("fr")) {
                    pays = "France";
                }
                else if (
                    saisiePays.contains("guadeloupe") ||
                    saisiePays.contains("réunion") ||
                    saisiePays.contains("reunion") ||   
                    saisiePays.contains("martinique") ||
                    saisiePays.contains("guyane") ||
                    saisiePays.contains("mayotte") ||
                    saisiePays.contains("dom") ||
                    saisiePays.contains("tom") ||
                    saisiePays.contains("dom-tom")
                ) {
                    pays = "DOM-TOM";
                }
                else {
                    pays = "International";
                }

                // 3) CALCUL DU POIDS TOTAL (PC / VRAC / Contenant)
                // ========================================================
                int poidsTotal = pc.getPoidsTotal();
                System.out.println("poidsTotal = " + poidsTotal);
                
                // 4) RÉCUPÉRER LE MONTANT TOTAL
                // ========================================================
                PreparedStatement psTotal = conn.prepareStatement(
                    "SELECT SUM(sous_total) FROM ligne WHERE id_commande = ?"
                );
                psTotal.setInt(1, id_commande);
                ResultSet rsTotal = psTotal.executeQuery();

                if (rsTotal.next()) montantTotal = rsTotal.getDouble(1);

                rsTotal.close();
                psTotal.close();

                // 5) ESTIMER LA DISTANCE
                // ========================================================
                double distance;

                if (adresse.contains("lyon")) distance = 5; // même ville
                else if (adresse.contains("paris")) distance = 450; // autre grande ville
                else distance = 800; // international / DOM / loin

                // 6) CALCUL DES FRAIS DE LIVRAISON
                // ========================================================
                double poids=poidsTotal*0.001;
                if (pays.equals("France")) {
                    frais = 4 + 0.02 * poids + 0.01 * distance;
                    System.out.println("Pays: France");
                }
                else if (pays.equals("DOM-TOM")) {
                    frais = 12 + 0.03 * poids + 0.02 * distance;
                    System.out.println("Pays: DOM-TOM");
                }
                else {
                    frais = 20 + 0.05 * poids + 0.03 * distance;
                    System.out.println("Pays: International");
                }

                System.out.println("Frais de livraison finaux : " + frais + " €");

                // CALCUL DATE DE LIVRAISON ESTIMÉE
                // ========================================================
                PreparedStatement psDateCom = conn.prepareStatement(
                    "SELECT heure_com FROM commande WHERE id_commande = ?"
                );
                psDateCom.setInt(1, id_commande);
                ResultSet rsDateCom = psDateCom.executeQuery();

                Timestamp heurecom = null;

                if (rsDateCom.next()) {
                    heurecom = rsDateCom.getTimestamp(1);
                }

                rsDateCom.close();
                psDateCom.close();

                Calendar calLiv = Calendar.getInstance();
                calLiv.setTime(heurecom);

                if (pays.equals("France")) {
                    calLiv.add(Calendar.DAY_OF_MONTH, 2); // +2 jours
                }
                else if (pays.equals("DOM-TOM")) {
                    calLiv.add(Calendar.DAY_OF_MONTH, 5); // +5 jours
                }
                else {
                    calLiv.add(Calendar.DAY_OF_MONTH, 7); // +7 jours
                }

                dateLivraisonEstimee = new Timestamp(calLiv.getTimeInMillis());

                System.out.println("Date de livraison estimée : " + dateLivraisonEstimee);

                // ENREGISTRER DANS LA BASE DE DONNÉES
                PreparedStatement psDateLiv = conn.prepareStatement(
                    "UPDATE commande SET date_recuperation = ? WHERE id_commande = ?"
                );

                psDateLiv.setTimestamp(1, dateLivraisonEstimee);
                psDateLiv.setInt(2, id_commande);
                psDateLiv.executeUpdate();
                psDateLiv.close();
            }else{
                //mode recup en boutique --> afficher le sous total seulement 
                PreparedStatement psTotal = conn.prepareStatement(
                    "SELECT SUM(sous_total) FROM ligne WHERE id_commande = ?"
                );
                psTotal.setInt(1, id_commande);
                ResultSet rsTotal = psTotal.executeQuery();

                if (rsTotal.next()) montantTotal = rsTotal.getDouble(1);
                System.out.println("le montant total est : " + montantTotal + "€");

                rsTotal.close();
                psTotal.close();
            }
            //gérer le stock quand la commande est prête
                String statut = null;
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT statut_com FROM commande WHERE id_commande = ?"
                );
                ps.setInt(1, id_commande);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    statut = rs.getString("statut_com");  // ou rs.getString(1);
                }
                rs.close();
                ps.close();
                if(statut.equals("En préparation")){
                    // Déduire du stock la quantité commandée
                    for (Map.Entry<Integer,Float> entry : liste_articlesCo.entrySet() ) {
                        int idA = entry.getKey();
                        float quantite = entry.getValue();
                        PreparedStatement psLots = conn.prepareStatement("SELECT id_lot, quantite FROM lot WHERE id_article = ? order by date_reception ASC ");
                        psLots.setInt(1, idA);
                        ResultSet rsLots = psLots.executeQuery();
                        while (rsLots.next() && quantite > 0) {
                            int idLot = rsLots.getInt("id_lot");
                            float quantiteLot = rsLots.getFloat("quantite");
                            if (quantiteLot > quantite) {
                                PreparedStatement updateStock = conn.prepareStatement("UPDATE lot SET quantite = quantite - ? WHERE id_lot = ? AND id_article = ?");
                                updateStock.setFloat(1, quantite);
                                updateStock.setInt(2, idLot);
                                updateStock.setInt(3, idA);
                                updateStock.executeUpdate();
                                updateStock.close();
                                quantite = 0;
                            } else {
                                // Vider le lot
                                PreparedStatement updateStock = conn.prepareStatement("UPDATE lot SET quantite = 0 WHERE id_lot = ?  AND id_article = ?");
                                updateStock.setInt(1, idLot);
                                updateStock.setInt(2, idA);
                                updateStock.executeUpdate();
                                updateStock.close();
                                //quantite -= quantiteLot;
                            }
                        }
                        rsLots.close();
                        psLots.close();
                    }
                    
                    
                }
                double mT = montantTotal + frais;
                System.out.println("Montant total à régler est "+ mT+ "€");

            // Fermetures
            conn.commit();
            conn.close();

        }catch (SQLException e) {
          System.err.println("failed !");
          e.printStackTrace();
        }

    }
}
