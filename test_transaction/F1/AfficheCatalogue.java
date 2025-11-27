import java.sql.*;

public class AfficheCatalogue {
    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";

    public AfficheCatalogue() {
        try {
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(conn.TRANSACTION_SERIALIZABLE);

            System.out.println("========== CATALOGUE DES ARTICLES ==========");

            // Produits pré-conditionnés
            PreparedStatement psPC = conn.prepareStatement(
                "SELECT A.id_article, P.nom_produit, PP.prix_vente, PP.poids " +
                "FROM Article A, Produit P, ProduitPC PP " +
                "WHERE A.id_article = P.id_produit " +
                "AND PP.id_produitpc = P.id_produit " +
                "ORDER BY P.nom_produit ASC"
            );
            ResultSet rsPC = psPC.executeQuery();
            System.out.println("\n --- Produits pré-conditionnés ---");
            System.out.printf("%-10s %-20s %-15s %-15s%n", "ID Article", "Nom Article","Prix de vente", "Poids (g)");
            while (rsPC.next()) {
                int id_article = rsPC.getInt(1);
                String nom_produit = rsPC.getString(2);
                double prix_vente = rsPC.getDouble(3);
                int poids = rsPC.getInt(4);
                System.out.printf("%-10s %-20s %-15s %-15s%n", id_article, nom_produit, prix_vente+" €/unité", poids);
            }
            rsPC.close();
            psPC.close();

            // Produits vrac
            PreparedStatement psVrac = conn.prepareStatement(
                "SELECT A.id_article, P.nom_produit, V.prix_ventekg " +
                "FROM Article A, Produit P, ProduitVrac V " +
                "WHERE A.id_article = P.id_produit " +
                "AND V.id_produitvrac = P.id_produit " +
                "ORDER BY P.nom_produit ASC"
            );
            ResultSet rsVrac = psVrac.executeQuery();
            System.out.println("\n --- Produits VRAC ---");
            System.out.printf("%-10s %-20s %-15s%n", "ID Article", "Nom Article", "Prix de vente (€/kg)");
            while (rsVrac.next()) {
                int id_article = rsVrac.getInt(1);
                String nom_produit = rsVrac.getString(2);
                double prix_vente = rsVrac.getDouble(3);
                System.out.printf("%-10s %-20s %-15s%n", id_article, nom_produit, prix_vente);
            }
            rsVrac.close();
            psVrac.close();

            // Contenants
            PreparedStatement psCont = conn.prepareStatement(
                "SELECT id_contenant, type_cont, prix_contenant FROM Contenant ORDER BY type_cont ASC"
            );
            ResultSet rsCont = psCont.executeQuery();
            System.out.println("\n --- Contenants ---");
            System.out.printf("%-10s %-20s %-15s%n", "ID Contenant", "Type Contenant", "Prix (€)");
            while (rsCont.next()) {
                int id_contenant = rsCont.getInt(1);
                String type_cont = rsCont.getString(2);
                double prix_contenant = rsCont.getDouble(3);
                System.out.printf("%-10s %-20s %-15s%n", id_contenant, type_cont, prix_contenant);
            }
            rsCont.close();
            psCont.close();

            System.out.println("\n================= FIN LISTE =================");
            conn.close();
        } catch (SQLException se) {
            System.err.println("Échec de l'affichage du catalogue !");
            se.printStackTrace();
        }
    }
}
