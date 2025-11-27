import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.*;

public class Contraintes {
    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";
    public Contraintes() {
        try {
            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(conn.TRANSACTION_SERIALIZABLE);

            // Vérification qu'un  producteur a au moins une activité
            PreparedStatement psAc = conn.prepareStatement("Select count(id_producteur) from apouractivite where typeact is null");
            ResultSet rsAc = psAc.executeQuery();
            int nb1 = rsAc.getInt(1);
            if (nb1 == 0) {
                System.out.println("Un producteur ne possède pas d'activité !");
                conn.rollback();
            }

            // Vérification qu'un producteur produit au moins un produit
            PreparedStatement psPro = conn.prepareStatement("Select id_producteur from producteur");
            ResultSet rsPro = psPro.executeQuery();
            while (rsPro.next()) {
                PreparedStatement psVerif = conn.prepareStatement("Select count(id_produit)  from produit where id_producteur = ?");
                psVerif.setInt(1, rsPro.getInt(1));
                ResultSet rsVerif = psVerif.executeQuery();
                int nb2 = rsVerif.getInt(1);
                if (nb2 == 0) {
                    System.out.println("Tous les producteurs ne produisent pas au moins un produit !");
                    conn.rollback();
                }
            }

            // Vérification qu'un produit vrac est associé à au moins un contenant
            PreparedStatement psVrac = conn.prepareStatement("Select id_produitvrac from produitvrac");
            ResultSet rsVrac = psVrac.executeQuery();
            while (rsVrac.next()) {
                PreparedStatement psCont = conn.prepareStatement("Select count(id_contenant) from estcontenu where id_produitvrac = ?");
                psCont.setInt(1, rsVrac.getInt(1));
                ResultSet rsCont = psCont.executeQuery();
                int nb3 = rsCont.getInt(1);
                if (nb3 == 0) {
                    System.out.println("Existence d'un contenant qui n'est pas associé à un produit vrac !");
                    conn.rollback();
                }
            }

            // Vérification qu'un produit vrac est associé à au moins un contenant
            PreparedStatement psVra = conn.prepareStatement("Select id_contenant from contenant");
            ResultSet rsVra = psVra.executeQuery();
            while (rsVra.next()) {
                PreparedStatement psCon = conn.prepareStatement("Select count(id_produitvrac) from estcontenu where id_contenant = ?");
                psCon.setInt(1, rsVra.getInt(1));
                ResultSet rsCon = psCon.executeQuery();
                int nb3 = rsCon.getInt(1);
                if (nb3 == 0) {
                    System.out.println("Existence d'un contenant qui n'est pas associé à un produit vrac !");
                    conn.rollback();
                }
            }

        } catch (SQLException se) {
            System.err.println("Échec de l'affichage du catalogue !");
            se.printStackTrace();
        }
    }
}
