import oracle.jdbc.driver.OracleDriver;
import java.sql.*;
import java.util.Scanner;

public class PasserCommande {
    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";

    public PasserCommande(int modePaiement, Scanner sc) {
        Connection conn = null;
        try {
            DriverManager.registerDriver(new OracleDriver());
            conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

         // Demander l'email du client
            System.out.print("Entrez votre email : ");
            String emailClient = sc.nextLine();

            // Vérifier si cet email existe déjà dans la table Client
            int idClient = -1;
            PreparedStatement checkEmail = conn.prepareStatement(
                    "SELECT id_client FROM IdDetermine WHERE email_client = ?"
            );
            checkEmail.setString(1, emailClient);
            ResultSet rsEmail = checkEmail.executeQuery();

            if (rsEmail.next()) {
                // Si l'email existe, on récupère l'id_client
                idClient = rsEmail.getInt("id_client");
                System.out.println("Client existant, ID Client récupéré : " + idClient);
            } else {
                // Si l'email n'existe pas, on crée un nouveau client
                // Récupérer le prochain id_client
            	// Si l'email n'existe pas, on crée un nouveau client
                // Demander les informations supplémentaires
                System.out.print("Entrez votre nom : ");
                String nom = sc.nextLine();
                System.out.print("Entrez votre prénom : ");
                String prenom = sc.nextLine();
                System.out.print("Entrez votre numéro de téléphone : ");
                String numero = sc.nextLine();
            	
                PreparedStatement psMax = conn.prepareStatement("SELECT MAX(id_client) FROM IdClient");
                ResultSet rsMax = psMax.executeQuery();
                if (rsMax.next()) {
                    idClient = rsMax.getInt(1) + 1;
                } else {
                    idClient = 1;
                }
                rsMax.close();
                psMax.close();
                
                // Insertion dans la table IdClient pour le nouveau client
                PreparedStatement insertIdClient = conn.prepareStatement(
                        "INSERT INTO IdClient(id_client) VALUES (?)"
                );
                insertIdClient.setInt(1, idClient);
                insertIdClient.executeUpdate();
                insertIdClient.close();

                
                // Insertion dans la table IdDetermine pour lier l'email au id_client
                PreparedStatement insertClient = conn.prepareStatement(
                        "INSERT INTO Client(email_client,nom_client,prenom_client,numero_client,id_client) VALUES (?,?,?,?,?)"
                );
                insertClient.setString(1, emailClient);
                insertClient.setString(2, nom);
                insertClient.setString(3, prenom);
                insertClient.setString(4, numero);
                insertClient.setInt(5, idClient);
                insertClient.executeUpdate();
                insertClient.close();

              
                // Insertion de l'email dans la table Client pour ce client anonyme
                PreparedStatement insertIntoIdDetermine = conn.prepareStatement(
                        "INSERT INTO IdDetermine(id_client, email_client) VALUES (?, ?)"
                );
                insertIntoIdDetermine.setInt(1, idClient);
                insertIntoIdDetermine.setString(2, emailClient);
                insertIntoIdDetermine.executeUpdate();
                insertIntoIdDetermine.close();


                System.out.println("Client anonyme créé avec l'ID : " + idClient);
            }

            // Génération ID commande
            int idCommande;
            PreparedStatement psIdCMax = conn.prepareStatement("SELECT MAX(id_commande) FROM Commande");
            ResultSet rsCoMax = psIdCMax.executeQuery();
            if (rsCoMax.next()) {
                idCommande = rsCoMax.getInt(1) + 1;
            } else {
                idCommande = 1;
            }
            rsCoMax.close();
            psIdCMax.close();

            // Insertion commande initiale
            PreparedStatement insertCmd = conn.prepareStatement(
                    "INSERT INTO Commande(id_commande, id_client, date_com, heure_com, statut_com, mode_paiement, mode_recuperation, date_recuperation) " +
                            "VALUES(?, ?, SYSDATE, CURRENT_TIMESTAMP, 'En préparation', ?, 'Retrait', SYSDATE + 7)"
            );
            insertCmd.setInt(1, idCommande);
            insertCmd.setInt(2, idClient);
            insertCmd.setString(3, modePaiement == 0 ? "En ligne" : "En boutique");
            insertCmd.executeUpdate();
            insertCmd.close();

            // Boucle pour plusieurs produits
            boolean continuer = true;
            int idLigne = 1;
            while (continuer) {
                System.out.print("Id du produit : ");
                int idArticle = sc.nextInt();
                sc.nextLine();

                // Vérification saison
                PreparedStatement checkSeason = conn.prepareStatement(
                        "SELECT COUNT(*) FROM produit p, dispo d, estdispo e " +
                                "WHERE p.id_produit = ? " +
                                "AND p.id_produit = e.id_produit " +
                                "AND d.id_dispo = e.id_dispo " +
                                "AND TRUNC(SYSDATE) BETWEEN d.date_d AND d.date_f"
                );
                checkSeason.setInt(1, idArticle);
                ResultSet rsSeason = checkSeason.executeQuery();
                rsSeason.next();
                if (rsSeason.getInt(1) == 0) {
                    System.out.println("⚠ Produit hors saison ! Cette ligne est ignorée.");
                    continue;
                }
                checkSeason.close();
                rsSeason.close();

                System.out.print("Quantité du produit : ");
                int quantite = sc.nextInt();
                sc.nextLine();

                // Vérification stock dans le lot le plus ancien (un seul lot)
                PreparedStatement psLot = conn.prepareStatement(
                        "SELECT id_lot, quantite FROM Lot WHERE id_article = ? AND quantite >= ? ORDER BY date_reception ASC FETCH FIRST 1 ROWS ONLY"
                );
                psLot.setInt(1, idArticle);
                psLot.setInt(2, quantite);
                ResultSet rsLot = psLot.executeQuery();
                if (!rsLot.next()) {
                    System.out.println("Stock insuffisant pour ce produit ! Ligne ignorée.");
                    rsLot.close();
                    psLot.close();
                    continue;
                }
                int idLot = rsLot.getInt("id_lot");
                int stockLot = rsLot.getInt("quantite");
                rsLot.close();
                psLot.close();

                // Récupérer prix
                int prixUnit = 0;
                PreparedStatement psCheckPC = conn.prepareStatement(
                        "SELECT PRIX_VENTE FROM PRODUITPC WHERE ID_PRODUITPC = ?"
                );
                psCheckPC.setInt(1, idArticle);
                ResultSet rsPC = psCheckPC.executeQuery();
                if (rsPC.next()) prixUnit = rsPC.getInt("PRIX_VENTE");
                else {
                    PreparedStatement psVrac = conn.prepareStatement(
                            "SELECT PRIX_VENTEKG FROM PRODUITVRAC WHERE ID_PRODUITVRAC = ?"
                    );
                    psVrac.setInt(1, idArticle);
                    ResultSet rsVrac = psVrac.executeQuery();
                    if (rsVrac.next()) prixUnit = rsVrac.getInt("PRIX_VENTEKG");
                    rsVrac.close();
                    psVrac.close();
                }
                rsPC.close();
                psCheckPC.close();

                double sousTotal = prixUnit * quantite;

                // Insertion ligne
                PreparedStatement insertLigne = conn.prepareStatement(
                        "INSERT INTO Ligne(id_ligne, id_commande, id_article, quantite_ligne, prix_unit, sous_total) " +
                                "VALUES (?, ?, ?, ?, ?, ?)"
                );
                insertLigne.setInt(1, idLigne++);
                insertLigne.setInt(2, idCommande);
                insertLigne.setInt(3, idArticle);
                insertLigne.setInt(4, quantite);
                insertLigne.setInt(5, prixUnit);
                insertLigne.setDouble(6, sousTotal);
                insertLigne.executeUpdate();
                insertLigne.close();

                // Décrémenter uniquement **le premier lot disponible** pour l'article sélectionné
                PreparedStatement updateStock = conn.prepareStatement(
                        "UPDATE Lot SET quantite = quantite - ? WHERE id_lot = ? AND id_article= ?"
                );
                updateStock.setInt(1, quantite); // La quantité demandée
                updateStock.setInt(2, idLot);   // Lot spécifique
                updateStock.setInt(3, idArticle);
                updateStock.executeUpdate();
                updateStock.close();

                System.out.print("Voulez-vous ajouter un autre produit à cette commande ? (1->Oui, 2->Non) : ");
                int choixSuite = sc.nextInt();
                sc.nextLine();
                if (choixSuite != 1) continuer = false;
            }

            conn.commit();
            System.out.println("✅ Votre commande " + idCommande + " est validée !");
            System.out.println("Date de récupération : " + java.time.LocalDate.now().plusDays(7));

            conn.close();

        } catch (SQLException e) {
            System.err.println("Échec de la commande !");
            e.printStackTrace();
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
