import java.sql.*;

public class ModifierPrix {

    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";

    public ModifierPrix() {
        try {
            // Driver + connexion
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            // Modifier le prix
            double remise = 0.7; // -30 %
            PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE LIGNE " +
                            "SET LIGNE.PRIX_UNIT = LIGNE.PRIX_UNIT * ? " +
                            "WHERE ID_ARTICLE IN ( " +
                            "    SELECT PRODUIT.ID_PRODUIT " +
                            "    FROM LOT, LIGNE, PRODUIT " +
                            "    WHERE PRODUIT.ID_PRODUIT = LOT.ID_ARTICLE " +
                            "      AND LIGNE.ID_ARTICLE = PRODUIT.ID_PRODUIT " +
                            "      AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 " +
                            "      AND PRODUIT.PROMO = 0" +
                            ")"
            );
            pstmt.setDouble(1, remise);
            pstmt.executeUpdate();
            // Faire passer la promo à 1
            pstmt = conn.prepareStatement(
                    "SELECT PRODUIT.ID_PRODUIT, PROMO " +
                            "FROM LOT, LIGNE, PRODUIT " +
                            "WHERE PRODUIT.ID_PRODUIT = LOT.ID_ARTICLE " +
                            "  AND LIGNE.ID_ARTICLE = PRODUIT.ID_PRODUIT " +
                            "  AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7" +
                            "  AND PRODUIT.PROMO = 0"
            );

            ResultSet rs = pstmt.executeQuery();
            int lignes = 0;
            while (rs.next()) {
                int idProduit = rs.getInt(1);   // ID_PRODUIT
                int promo = rs.getInt(2);       // PROMO actuel
                if (promo == 0) {
                    PreparedStatement pstmt2 = conn.prepareStatement(
                            "UPDATE PRODUIT SET PROMO = 1 WHERE ID_PRODUIT = ?"
                    );
                    lignes ++;
                    pstmt2.setInt(1, idProduit);
                    pstmt2.executeUpdate();
                    pstmt2.close();

                    System.out.println("Promo activée pour ID_PRODUIT = " + idProduit);
                }
            }
            if (lignes != 0) System.out.println(lignes + " prix des produits mis à jour !");
            else System.out.println("Aucun prix de produits mis à jour !");
            
            pstmt.close();
            conn.commit();
            conn.close();

        } catch (SQLException e) {
            System.err.println("failed !");
            e.printStackTrace();
        }
    }
}
