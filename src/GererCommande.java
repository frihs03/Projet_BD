import oracle.jdbc.driver.OracleDriver;
import java.sql.*;
import java.util.Scanner;

public class GererCommande {

    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";

    private final Scanner sc;

    public GererCommande(int id_commande, Scanner sc) {
        this.sc = sc;

        try {
            // Charger driver Oracle

            DriverManager.registerDriver(new OracleDriver());

            // Connexion

            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            //  Récupérer statut actuel + mode de récupération

            PreparedStatement psInfo = conn.prepareStatement(
                    "SELECT statut_com, mode_recuperation FROM commande WHERE id_commande = ? FOR UPDATE"
            );
            psInfo.setInt(1, id_commande);

            ResultSet rs = psInfo.executeQuery();

            if (!rs.next()) {
                System.out.println("Commande introuvable !");
                conn.rollback();
                conn.close();
                return;
            }

            String statut = rs.getString("statut_com");
            String modeR = rs.getString("mode_recuperation"); // "Retrait" ou "Livraison"

            rs.close();
            psInfo.close();

            System.out.println("Statut actuel : " + statut);
            System.out.println("Mode de récupération : " + modeR);

            //  Déterminer les transitions autorisées

            String nouveauStatut = null;

            if (statut.equals("En préparation")) {
                System.out.println("1 → Passer la commande à 'Prête'");
                System.out.print("Votre choix : ");
                if (sc.nextInt() == 1) nouveauStatut = "Prête";
            }

            else if (statut.equals("Prête")) {

                if (modeR.equalsIgnoreCase("Retrait")) {
                    System.out.println("1 → Passer à 'Récupérée'");
                    System.out.print("Votre choix : ");
                    if (sc.nextInt() == 1) nouveauStatut = "Récupérée/Livrée";
                }
                else { // livraison
                    System.out.println("1 → Passer à 'En livraison'");
                    System.out.print("Votre choix : ");
                    if (sc.nextInt() == 1) nouveauStatut = "En livraison";
                }
            }

            else if (statut.equals("En livraison")) {
                System.out.println("1 → Passer à 'Livrée'");
                System.out.print("Votre choix : ");
                if (sc.nextInt() == 1) nouveauStatut = "Récupérée/Livrée";
            }

            else {
                System.out.println("Aucune transition possible depuis ce statut.");
                conn.rollback();
                conn.close();
                return;
            }

            if (nouveauStatut == null) {
                System.out.println("Action annulée.");
                conn.rollback();
                conn.close();
                return;
            }

            //  Faire la mise à jour du statut

            PreparedStatement psMaj = conn.prepareStatement(
                    "UPDATE commande SET statut_com = ? WHERE id_commande = ?"
            );
            psMaj.setString(1, nouveauStatut);
            psMaj.setInt(2, id_commande);
            psMaj.executeUpdate();
            psMaj.close();

            System.out.println("Nouveau statut : " + nouveauStatut);
            if (nouveauStatut.equals("Récupérée/Livrée") && modeR.equalsIgnoreCase("Retrait")) {

            PreparedStatement psPay = conn.prepareStatement(
                "UPDATE commande SET statut_paiement = 'Payée' WHERE id_commande = ?"
            );
            psPay.setInt(1, id_commande);
            psPay.executeUpdate();
            psPay.close();

            System.out.println("→ Paiement mis à jour : Payée");
            }



            //  Commit

            conn.commit();
            conn.close();

        } catch (SQLException e) {
            System.err.println("Erreur !");
            e.printStackTrace();
        }
    }
}