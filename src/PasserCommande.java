//import oracle.jdbc.driver.OracleDriver;
import java.sql.*;
import java.util.Scanner;
import java.util.HashMap;

public class PasserCommande {
    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";

    private final Scanner sc;

    int mode_paiement;
    int id_commande;
    int poidsTotal = 0;
    int idClient ;
    HashMap<Integer, Float> id_articles = new HashMap<>();

    public PasserCommande(Scanner sc) {
        Connection conn = null;
        this.sc = sc;
        try {
            conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            
         // Demander l'email du client
            this.idClient = -1;
            System.out.print("Avez-vous un email Client (1->Oui; 2->Non) ? ");
            int ans = sc.nextInt();
            sc.nextLine();
            if (ans == 1){
                int cpt = 0;
                boolean found = false;
                while (cpt < 3 && !found) {
                    System.out.print("Entrez votre email : ");
                    String emailClient = sc.nextLine();
                    // Vérifier si cet email existe déjà dans la table Client
                    PreparedStatement checkEmail = conn.prepareStatement(
                            "SELECT id_client FROM Client WHERE email_client = ?"
                    );
                    checkEmail.setString(1, emailClient);
                    ResultSet rsEmail = checkEmail.executeQuery();

                    if (rsEmail.next()) {
                        // Email trouvé dans la base
                        idClient = rsEmail.getInt("id_client");
                        System.out.println("Client existant, ID récupéré : " + idClient);
                        found = true;    // on sort de la boucle
                    } else {
                        System.out.println("Email inconnu ! Réessayez.");
                        cpt++;
                    }

                    rsEmail.close();
                    checkEmail.close();
                }
                // Si après 3 essais on n'a toujours pas trouvé le client
                if (!found) {
                    System.out.println("Client non trouvé après 3 essais. Opération annulée.");
                    conn.rollback();
                    return;
                }
                
            } else {
                System.out.println("Nous devons créer un compte client avant de poursuivre la commande !");
                System.out.print("Voulez-vous garder l'anonymat (1->Oui; 2->Non) ? ");
                int choix1 = sc.nextInt();
                sc.nextLine();
                if (choix1 == 1) {
                    // On lui demande son adresse
                    System.out.print("Veuillez saisir votre adresse : ");
                    String adresse = sc.nextLine();
                    // On génère un idclient
                    int ic;
                    PreparedStatement psIc = conn.prepareStatement("select max(id_client) from idclient ");
                    ResultSet rsIc = psIc.executeQuery();
                    if (rsIc.next()) {
                        ic = rsIc.getInt(1) + 1;
                    } else {
                        ic = 1;
                    }
                    rsIc.close();
                    psIc.close();
                    // On insère idClient dans la table idclient
                    PreparedStatement insertIc = conn.prepareStatement("INSERT INTO idclient(id_client) VALUES(?)");
                    insertIc.setInt(1, ic);
                    insertIc.executeUpdate();

                    // On insère l'adresse client dans la table adresseClient
                    PreparedStatement insertadr = conn.prepareStatement("INSERT INTO adresse(adresse) VALUES(?)");
                    insertadr.setString(1, adresse);
                    insertadr.executeUpdate();

                    idClient = ic;

                    System.out.println("Client anonyme créé avec l'ID : " + idClient);
                } else {
                    // Création de compte
                    System.out.print("Votre e-mail : ");
                    String email = sc.nextLine();
                    System.out.print("Votre nom : ");
                    String nom = sc.nextLine();
                    System.out.print("Votre prenom : ");
                    String prenom = sc.nextLine();
                    System.out.print("Votre numero : ");
                    String num = sc.nextLine();
                    System.out.print("Votre adresse : ");
                    String adr = sc.nextLine();
                    // Ajout de l'adresse client
                    PreparedStatement insertadr = conn.prepareStatement("INSERT INTO adresseclient(adresse_client) VALUES(?)");
                    insertadr.setString(1, adr);
                    insertadr.executeUpdate();
                    // generation d'idClient
                    PreparedStatement psIc = conn.prepareStatement("select max(id_client) from idclient ");
                    ResultSet rsIc = psIc.executeQuery();
                    if (rsIc.next()) {
                        idClient = rsIc.getInt(1) + 1;
                    } else {
                        idClient = 1;
                    }
                    rsIc.close();
                    psIc.close();
                    // insertion dans idclient
                    PreparedStatement insertIdc = conn.prepareStatement("INSERT INTO idclient(id_client) VALUES(?)");
                    insertIdc.setInt(1, idClient);
                    insertIdc.executeUpdate();

                    // ajout des infos du client dans la base
                    PreparedStatement insertinfo = conn.prepareStatement("INSERT INTO client(email_client, nom_client, prenom_client, numero_client, id_client) " +
                            "VALUES (?, ?, ?, ?, ?)");
                    insertinfo.setString(1, email);
                    insertinfo.setString(2, nom);
                    insertinfo.setString(3, prenom);
                    insertinfo.setString(4, num);
                    insertinfo.setInt(5, idClient);
                    insertinfo.executeUpdate();

                    // insertion dans idDetermine
                    PreparedStatement insertIdd = conn.prepareStatement("INSERT INTO iddetermine(id_client, email_client) VALUES(?, ?)");
                    insertIdd.setInt(1, idClient);
                    insertIdd.setString(2, email);
                    insertIdd.executeUpdate();

                    // insertion dans ApourAdresse
                    PreparedStatement insertApa = conn.prepareStatement("INSERT INTO apouradresse(email_client, adresse_client) VALUES(?, ?)");
                    insertApa.setString(1, email);
                    insertApa.setString(2, adr);
                    insertApa.executeUpdate();

                    System.out.println("Client créé avec l'ID : " + idClient);
                }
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
            this.id_commande = idCommande;

            

            // Insertion commande initiale
            System.out.print("Mode de paiement : \n0 -> En ligne\n1 -> En boutique\nVotre choix : ");
            int mdPay = sc.nextInt();
            this.mode_paiement = mdPay;
            PreparedStatement insertCmd = conn.prepareStatement(
                    "INSERT INTO Commande(id_commande, id_client, date_com, heure_com, statut_com, mode_paiement, mode_recuperation, date_recuperation, statut_paiement) " +
                            "VALUES(?, ?, SYSDATE, CURRENT_TIMESTAMP, 'En préparation', ?, 'Retrait', SYSDATE + 7, 'Non payée')"
            );
            insertCmd.setInt(1, idCommande);
            insertCmd.setInt(2, idClient);
            insertCmd.setString(3, mdPay == 0 ? "En ligne" : "En boutique");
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
                    System.out.println("Produit hors saison ! Cette ligne est ignorée.");
                    continue;
                }
                checkSeason.close();
                rsSeason.close();

                System.out.print("Quantité du produit : ");
                int quantite = sc.nextInt();
                sc.nextLine();
                float qte = (float) quantite;

                // Vérification stock dans le lot le plus ancien (un seul lot)
                PreparedStatement psLot = conn.prepareStatement(
                        "SELECT id_lot, quantite FROM Lot WHERE id_article = ? AND quantite >= ? ORDER BY date_reception ASC FETCH FIRST 1 ROWS ONLY"
                );
                psLot.setInt(1, idArticle);
                psLot.setFloat(2, qte);
                ResultSet rsLot = psLot.executeQuery();
                if (!rsLot.next()) {
                    System.out.println("Stock insuffisant pour ce produit ! Ligne ignorée.");
                    rsLot.close();
                    psLot.close();
                    continue;
                }
                int idLot = rsLot.getInt("id_lot");
                float stockLot = rsLot.getFloat("quantite");
                rsLot.close();
                psLot.close();

                // Récupérer prix
                double prixUnit = 0.0;
                
                PreparedStatement psCheckPC = conn.prepareStatement(
                        "SELECT PRIX_VENTE, POIDS FROM PRODUITPC WHERE ID_PRODUITPC = ?"
                );
                psCheckPC.setInt(1, idArticle);
                ResultSet rsPC = psCheckPC.executeQuery();
                // Si produit pc
                if (rsPC.next()) {
                    prixUnit = rsPC.getDouble("PRIX_VENTE");
                    poidsTotal += (rsPC.getInt("POIDS"))*qte;
                } 
                else {
                    // On test les produits Vrac
                    PreparedStatement psVrac = conn.prepareStatement(
                            "SELECT PRIX_VENTEKG FROM PRODUITVRAC WHERE ID_PRODUITVRAC = ?"
                    );
                    psVrac.setInt(1, idArticle);
                    ResultSet rsVrac = psVrac.executeQuery();
                    if (rsVrac.next()) {
                        System.out.print("Quel poids (en gramme) désirez -vous ? ");
                        int poidsV = sc.nextInt();

                        float prix = rsVrac.getFloat("PRIX_VENTEKG");
                        prixUnit = (prix * poidsV)/1000;
                        poidsTotal += (poidsV * qte);
                        qte = qte * (poidsV/1000);
                    }
                    else {
                        // Test pour les contenants
                        PreparedStatement psCont = conn.prepareStatement(
                                "SELECT prix_contenant, capacite FROM Contenant WHERE id_contenant = ?"
                        );
                        psCont.setInt(1, idArticle);
                        ResultSet rsCont = psCont.executeQuery();
                        if (rsCont.next()) {
                            prixUnit = rsCont.getDouble("prix_contenant");
                            // On va supposer que tous les contenants sont au poids = capacité / 5 en gramme
                            poidsTotal += (rsCont.getDouble("capacite") / 5)*qte;
                        }
                        else { throw new SQLException("Aucun prix trouvé pour l'article " + idArticle);}
                        rsCont.close();
                        psCont.close();
                    }
                    rsVrac.close();
                    psVrac.close();
                }
                if (id_articles.containsKey(idArticle)) {
                    float ancienneQuantite = id_articles.get(idArticle);
                    id_articles.put(idArticle, ancienneQuantite + qte);
                } else {
                    id_articles.put(idArticle, qte);
                }

                rsPC.close();
                psCheckPC.close();

                double sousTotal = prixUnit * qte;

                 

                // Génération idLigne
                int id_ligne;
                PreparedStatement psIdLiMax = conn.prepareStatement("select max(id_ligne) from Ligne ");
                ResultSet rsIdLiMax = psIdLiMax.executeQuery();
                if (rsIdLiMax.next()) {
                    id_ligne = rsIdLiMax.getInt(1) + 1;
                } else {
                    id_ligne = 1;
                }
                rsIdLiMax.close();
                psIdLiMax.close();

                // Insertion ligne
                PreparedStatement insertLigne = conn.prepareStatement(
                        "INSERT INTO Ligne(id_ligne, id_commande, id_article, quantite_ligne, prix_unit, sous_total) " +
                                "VALUES (?, ?, ?, ?, ?, ?)"
                );
                insertLigne.setInt(1, id_ligne);
                insertLigne.setInt(2, idCommande);
                insertLigne.setInt(3, idArticle);
                insertLigne.setFloat(4, qte);
                insertLigne.setDouble(5, prixUnit);
                insertLigne.setDouble(6, sousTotal);
                insertLigne.executeUpdate();
                insertLigne.close();

                // // Décrémenter uniquement **le premier lot disponible** pour l'article sélectionné
                // PreparedStatement updateStock = conn.prepareStatement(
                //         "UPDATE Lot SET quantite = quantite - ? WHERE id_lot = ? AND id_article= ?"
                // );
                // updateStock.setInt(1, quantite); // La quantité demandée
                // updateStock.setInt(2, idLot);   // Lot spécifique
                // updateStock.setInt(3, idArticle);
                // updateStock.executeUpdate();
                // updateStock.close();

                System.out.print("Voulez-vous ajouter un autre produit à cette commande ? (1->Oui, 2->Non) : ");
                int choixSuite = sc.nextInt();
                sc.nextLine();
                if (choixSuite != 1) continuer = false;
            }

            conn.commit();
            conn.close();
            System.out.println("Votre commande " + idCommande + " est en cours de validation !");
            // System.out.println("Date de récupération : " + java.time.LocalDate.now().plusDays(7));

            return;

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

    public int getIdCommande(){ return this.id_commande;}

    public int getModePaiement() { return this.mode_paiement;}

    public int getPoidsTotal() { return this.poidsTotal;}

    public int getIdClient() { return this.idClient;}

    public HashMap<Integer, Float> getIdArticles() {return this.id_articles;}
}
