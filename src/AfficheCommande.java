import java.sql.*;

public class AfficheCommande {
    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";

    public AfficheCommande() {
        try {
            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(conn.TRANSACTION_SERIALIZABLE);

            System.out.println("========== CATALOGUE DES COMMANDES ==========");

            PreparedStatement psPC = conn.prepareStatement(
                "SELECT id_commande, mode_recuperation, statut_paiement, statut_com " +
                "FROM commande " +
                "WHERE statut_com = 'En préparation' "
            );
            ResultSet rsPC = psPC.executeQuery();
            System.out.printf("%-15s %-15s %-15s %-15s%n", "ID commande", "Mode Récuperation","Statut paiement", "Statut commande");
            while (rsPC.next()) {
                int id_commande = rsPC.getInt(1);
                String mode_recuperation = rsPC.getString(2);
                String statut_paiement = rsPC.getString(3);
                String statut_com = rsPC.getString(4);
                System.out.printf("%-15s %-15s %-15s %-15s%n", id_commande, mode_recuperation, statut_paiement, statut_com);
            }
            rsPC.close();
            psPC.close();

            System.out.println("\n================= FIN LISTE =================");
            conn.close();
        } catch (SQLException se) {
            System.err.println("Échec de l'affichage du catalogue !");
            se.printStackTrace();
        }
    }
}
