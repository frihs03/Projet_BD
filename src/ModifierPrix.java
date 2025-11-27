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

            // Appliquer promotion à produitpc
            double remise = 0.7; // -30 %
            PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE PRODUITPC " +
                            "SET PRODUITPC.PRIX_VENTE =PRODUITPC.PRIX_VENTE * ? " +
                            "WHERE PRODUITPC.ID_PRODUITPC IN ( " +
                            "    SELECT PRODUIT.ID_PRODUIT " +
                            "    FROM LOT, PRODUIT " +
                            "    WHERE PRODUIT.ID_PRODUIT = LOT.ID_ARTICLE " +
                            "      AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 " +
                            "      AND PRODUIT.PROMO = 0" +
                            ")"
            );
            pstmt.setDouble(1, remise);
            pstmt.executeUpdate();
            
            //Annuler promotion à produitpc
            pstmt = conn.prepareStatement(
            	    "UPDATE PRODUITPC " +
            	    "SET PRODUITPC.PRIX_VENTE = PRODUITPC.PRIX_VENTE / ? " +
            	    "WHERE PRODUITPC.ID_PRODUITPC IN ( " +
            	    "   SELECT PRODUIT.ID_PRODUIT " +
            	    "   FROM PRODUIT " +
            	    "   WHERE PRODUIT.PROMO = 1 " +
            	    "   AND NOT EXISTS ( " +
            	    "       SELECT 1 " +
            	    "       FROM LOT " +
            	    "       WHERE LOT.ID_ARTICLE = PRODUIT.ID_PRODUIT " +
            	    "       AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 " +
            	    "   ) " +
            	    ")"
            	);

            pstmt.setDouble(1, remise);
            pstmt.executeUpdate();
            
            //Appliquer promotion à produitvrac
            pstmt = conn.prepareStatement(
                    "UPDATE PRODUITVRAC " +
                            "SET PRODUITVRAC.PRIX_VENTEKG =PRODUITVRAC.PRIX_VENTEKG * ? " +
                            "WHERE PRODUITVRAC.ID_PRODUITVRAC IN ( " +
                            "    SELECT PRODUIT.ID_PRODUIT " +
                            "    FROM LOT, PRODUIT " +
                            "    WHERE PRODUIT.ID_PRODUIT = LOT.ID_ARTICLE " +
                            "      AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 " +
                            "      AND PRODUIT.PROMO = 0" +
                            ")"
            );
            pstmt.setDouble(1, remise);
            pstmt.executeUpdate();
            
          //Annuler promotion à produitvrac
            pstmt = conn.prepareStatement(
            	    "UPDATE PRODUITVRAC " +
            	    "SET PRODUITVRAC.PRIX_VENTEKG = PRODUITVRAC.PRIX_VENTEKG / ? " +
            	    "WHERE PRODUITVRAC.ID_PRODUITVRAC IN ( " +
            	    "   SELECT PRODUIT.ID_PRODUIT " +
            	    "   FROM PRODUIT " +
            	    "   WHERE PRODUIT.PROMO = 1 " +
            	    "   AND NOT EXISTS ( " +
            	    "       SELECT 1 " +
            	    "       FROM LOT " +
            	    "       WHERE LOT.ID_ARTICLE = PRODUIT.ID_PRODUIT " +
            	    "       AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 " +
            	    "   ) " +
            	    ")"
            	);

            pstmt.setDouble(1, remise);
            pstmt.executeUpdate();
            
            // Faire passer la promo à 1
            pstmt = conn.prepareStatement(
                    "SELECT PRODUIT.ID_PRODUIT, PRODUIT.PROMO " +
                            "FROM LOT, PRODUIT " +
                            "WHERE PRODUIT.ID_PRODUIT = LOT.ID_ARTICLE " +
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
           
            if (lignes != 0) {
                System.out.println(lignes + " prix de produit(s) mis à jour !");
            } else {
                System.out.println("Aucun prix de produit mis à jour.");
            }

            
         
            // Faire passer la promo à 0
            pstmt = conn.prepareStatement(
                "SELECT PRODUIT.ID_PRODUIT, PRODUIT.PROMO " +
                "FROM PRODUIT " +
                "WHERE PRODUIT.PROMO = 1 " +
                "  AND NOT EXISTS ( " +
                "      SELECT 1 " +
                "      FROM LOT, ARTICLE " +
                "      WHERE LOT.ID_ARTICLE = ARTICLE.ID_ARTICLE " +
                "        AND ARTICLE.ID_ARTICLE= PRODUIT.ID_PRODUIT " +
                "        AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 " +
                "  )"
            );

            rs = pstmt.executeQuery();
            int lignesAnnulees = 0;
            while (rs.next()) {
                int idProduit = rs.getInt(1);   // ID_PRODUIT
                PreparedStatement pstmt2 = conn.prepareStatement(
                    "UPDATE PRODUIT SET PROMO = 0 WHERE ID_PRODUIT = ?"
                );
                pstmt2.setInt(1, idProduit);
                lignesAnnulees ++;
                pstmt2.executeUpdate();
                pstmt2.close();

                System.out.println("Promo annulée pour ID_PRODUIT = " + idProduit);
            }

            rs.close();
            pstmt.close();
            if (lignesAnnulees == 0) {
                System.out.println("Aucun produit n'a été retiré de la promotion.");
            } else {
                System.out.println(lignesAnnulees + " prix de produit(s) ont été rétablis.");
            }


            pstmt.close();
            conn.commit();
            conn.close();

        } catch (SQLException e) {
            System.err.println("failed !");
            e.printStackTrace();
        }
    }
}
