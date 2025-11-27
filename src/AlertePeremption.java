import java.sql.*;

public class AlertePeremption {

    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";

    public AlertePeremption() {
        try {
            // Enregistrement du driver Oracle
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());

            // Etablissement de la connexion
            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);

            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            System.out.println("========== ALERTES PEREMPTION ==========\n");

            // ---------- DLUO ----------
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT PRODUIT.NOM_PRODUIT, LOT.TYPE_P, LOT.DATE_PEREMPTION " +
                            "FROM LOT, ARTICLE, PRODUIT " +
                            "WHERE LOT.ID_ARTICLE = ARTICLE.ID_ARTICLE " +
                            "  AND ARTICLE.ID_ARTICLE = PRODUIT.ID_PRODUIT " +
                            "  AND LOT.TYPE_P = 'DLUO' " +
                            "  AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 "+
                            "  AND LOT.QUANTITE > 0"
            );


            System.out.println(" --- Produits à DLUO (< 7 jours) ---");
            System.out.printf("%-20s %-8s %-12s%n", "Nom Produit", "Type", "Date");
            System.out.println("-------------------------------------------------");

            ResultSet rset = pstmt.executeQuery();
            dumpResult(rset);
            rset.close();
            pstmt.close();

            System.out.println();

            // ---------- DLC ----------
            pstmt = conn.prepareStatement(
                    "SELECT PRODUIT.NOM_PRODUIT, LOT.TYPE_P, LOT.DATE_PEREMPTION " +
                            "FROM LOT, ARTICLE, PRODUIT " +
                            "WHERE LOT.ID_ARTICLE = ARTICLE.ID_ARTICLE " +
                            "  AND ARTICLE.ID_ARTICLE = PRODUIT.ID_PRODUIT " +
                            "  AND LOT.TYPE_P = 'DLC' " +
                            "  AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 "+
                            "  AND LOT.QUANTITE >0"
            );

            System.out.println(" --- Produits à DLC (< 7 jours) ---");
            System.out.printf("%-20s %-8s %-12s%n", "Nom Produit", "Type", "Date");
            System.out.println("-------------------------------------------------");

            rset = pstmt.executeQuery();
            dumpResult(rset);
            rset.close();
            pstmt.close();

            System.out.println("\n================= FIN LISTE =================");

            conn.commit();
            conn.close();
        } catch (SQLException e) {
            System.err.println("failed !");
            e.printStackTrace();
        }
    }

    void dumpResult(ResultSet r) throws SQLException {
        while (r.next()) {
            String nomProduit = r.getString(1);
            String typeP = r.getString(2);
            java.sql.Date datePeremption = r.getDate(3);

            System.out.printf("%-20s %-8s %-12s%n",
                    nomProduit,
                    typeP,
                    datePeremption != null ? datePeremption.toString() : "");
        }

    }

}