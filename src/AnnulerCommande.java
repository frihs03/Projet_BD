import oracle.jdbc.driver.OracleDriver;
import java.sql.*;
import java.util.Scanner;

public class AnnulerCommande {

    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";

    public AnnulerCommande(int id_commande) {
        try {
            // Charger driver Oracle
            DriverManager.registerDriver(new OracleDriver());

            // Connexion
            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            // Vérifier que la commande existe et lire son statut
            PreparedStatement psStatut = conn.prepareStatement(
                "SELECT statut_com FROM commande WHERE id_commande = ? FOR UPDATE"
            );
            psStatut.setInt(1, id_commande);
            ResultSet rsStatut = psStatut.executeQuery();

            if (!rsStatut.next()) {
                System.out.println("Erreur : commande introuvable !");
                conn.rollback();
                conn.close();
                return;
            }

            String statut = rsStatut.getString(1);

            rsStatut.close();
            psStatut.close();
            // Vérifier que la commande est encore annulable
            if (!statut.equals("En préparation")) {
                System.out.println("Annulation impossible : statut actuel = " + statut);
                conn.rollback();
                conn.close();
                return;
            }

            System.out.println("La commande est annulable. Annulation en cours...");
            //Remettre le stock (opération inverse de la déduction)
            PreparedStatement psLignes = conn.prepareStatement(
                "SELECT id_article, quantite_ligne FROM ligne WHERE id_commande = ?"
            );
            psLignes.setInt(1, id_commande);
            ResultSet rsLignes = psLignes.executeQuery();

            while (rsLignes.next()) {

                int id_article = rsLignes.getInt("id_article");
                int quantiteARemettre = rsLignes.getInt("quantite_ligne");

                // Sélection des lots du plus récent au plus ancien
                PreparedStatement psLots = conn.prepareStatement(
                    "SELECT id_lot, quantite FROM lot WHERE id_article = ? ORDER BY date_reception DESC"
                );
                psLots.setInt(1, id_article);
                ResultSet rsLots = psLots.executeQuery();

                while (rsLots.next() && quantiteARemettre > 0) {

                    int idLot = rsLots.getInt("id_lot");

                    // On remet la quantité totale directement (si modèle sans capacité max)
                    PreparedStatement updateStock = conn.prepareStatement(
                        "UPDATE lot SET quantite = quantite + ? WHERE id_lot = ? AND id_article = ?"
                    );
                    updateStock.setInt(1, quantiteARemettre);
                    updateStock.setInt(2, idLot);
                    updateStock.setInt(3, id_article);
                    updateStock.executeUpdate();
                    updateStock.close();

                    quantiteARemettre = 0; // tout remis dans le dernier lot
                }

                rsLots.close();
                psLots.close();
            }

            rsLignes.close();
            psLignes.close();
            //Mettre le statut de la commande à "Annulée"
            PreparedStatement psAnnule = conn.prepareStatement(
                "UPDATE commande SET statut_com = 'Annulée' WHERE id_commande = ?"
            );
            psAnnule.setInt(1, id_commande);
            psAnnule.executeUpdate();
            psAnnule.close();

            // Commit 
            conn.commit();
            conn.close();

            System.out.println("Commande " + id_commande + " annulée avec succès.");

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'annulation !");
            e.printStackTrace();
        }
    }
}