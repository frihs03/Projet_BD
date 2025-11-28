import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.*;

public class Contraintes {
    static final String CONN_URL = "jdbc:oracle:thin:@oracle1.ensimag.fr:1521:oracle1";
    static final String USER = "callendd";
    static final String PASSWD = "callendd";
    public Contraintes() {
        boolean hasError = false;
        try {
            Connection conn = DriverManager.getConnection(CONN_URL, USER, PASSWD);
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(conn.TRANSACTION_SERIALIZABLE);

            // Vérification qu'un  producteur a au moins une activité
            PreparedStatement psAc = conn.prepareStatement("Select count(id_producteur), id_producteur from apouractivite where typeact is null");
            ResultSet rsAc = psAc.executeQuery();
            if (rsAc.next()) {
                int nb1 = rsAc.getInt(1);
                if (nb1 == 0) {
                    System.out.println("Un producteur "+ rsAc.getInt(2)+ " ne possède pas d'activité !");
                    hasError = true;
                }
            }
            rsAc.close();
            psAc.close();

            // Vérification qu'un producteur produit au moins un produit
            PreparedStatement psPro = conn.prepareStatement("Select id_producteur from producteur");
            ResultSet rsPro = psPro.executeQuery();
            while (rsPro.next()) {
                PreparedStatement psVerif = conn.prepareStatement("Select count(id_produit), id_producteur  from produit where id_producteur = ?");
                psVerif.setInt(1, rsPro.getInt(1));
                ResultSet rsVerif = psVerif.executeQuery();
                int nb2 = rsVerif.getInt(1);
                if (nb2 == 0) {
                    System.out.println("Le producteur " + rsVerif.getInt(2)+" ne produit pas au moins un produit !");
                    hasError = true;
                }
                rsVerif.close();
                psVerif.close();
            }
            rsPro.close();
            psPro.close();


            // Vérification qu'un produit vrac est associé à au moins un contenant
            PreparedStatement psVrac = conn.prepareStatement("Select id_produitvrac from produitvrac");
            ResultSet rsVrac = psVrac.executeQuery();
            while (rsVrac.next()) {
                PreparedStatement psCont = conn.prepareStatement("Select count(id_contenant), id_produitvrac from estcontenu where id_produitvrac = ?");
                psCont.setInt(1, rsVrac.getInt(1));
                ResultSet rsCont = psCont.executeQuery();
                int nb3 = rsCont.getInt(1);
                if (nb3 == 0) {
                    System.out.println("Le produit vrac "+ rsCont.getInt(2) + " n'est pas associé à un produit vrac !");
                    hasError = true;
                }
                rsCont.close();
                psCont.close();
            }
            rsVrac.close();
            psVrac.close();

            // Vérification qu'un contenant est associé à au moins un produit
            PreparedStatement psVra = conn.prepareStatement("Select id_contenant from contenant");
            ResultSet rsVra = psVra.executeQuery();
            while (rsVra.next()) {
                PreparedStatement psCon = conn.prepareStatement("Select count(id_produitvrac), id_contenant from estcontenu where id_contenant = ?");
                psCon.setInt(1, rsVra.getInt(1));
                ResultSet rsCon = psCon.executeQuery();
                int nb3 = rsCon.getInt(1);
                if (nb3 == 0) {
                    System.out.println("Le contenant " + rsCon.getInt(2) + " n'est pas associé à un produit vrac !");
                    hasError = true;
                }
                rsCon.close();
                psCon.close();
            }
            rsVra.close();
            psVra.close();

            // Vérification qu'une commande à au moins une ligne
            PreparedStatement psCo = conn.prepareStatement("Select id_commande from commande ");
            ResultSet rsCo = psCo.executeQuery();
            while (rsCo.next()) {
                PreparedStatement psLi = conn.prepareStatement("Select count(id_ligne), id_commande from commande where id_commande = ?");
                psLi.setInt(1, rsCo.getInt(1));
                ResultSet rsLi = psLi.executeQuery();
                int nb4 = rsLi.getInt(1);
                if (nb4 == 0) {
                    System.out.println("La commande " + rsLi.getInt(2) + " n'est pas dans une ligne de commande !");
                    hasError = true;
                }
                rsLi.close();
                psLi.close();
            }
            rsCo.close();
            psCo.close();

            // Vérification qu'un client passe au moins une commande
            PreparedStatement psCl = conn.prepareStatement("select id_client from idclient");
            ResultSet rsCl = psCl.executeQuery();
            while (rsCl.next()) {
                PreparedStatement psCli = conn.prepareStatement("Select count(id_client), id_client from commande where id_client = ?");
                psCli.setInt(1, rsCl.getInt(1));
                ResultSet rsCli = psCli.executeQuery();
                int nb5 = rsCli.getInt(1);
                if (nb5 == 0) {
                    System.out.println("Le Client " + rsCli.getInt(2) + " n'a jamais passé de commande !");
                    hasError = true;
                }
                rsCli.close();
                psCli.close();
            }
            rsCl.close();
            psCl.close();

            // Vérification qu'un client a au moins une adresse
            PreparedStatement psEmail = conn.prepareStatement("Select email_client from client");
            ResultSet rsEmail = psEmail.executeQuery();
            while (rsEmail.next()) {
                PreparedStatement psAdr = conn.prepareStatement("Select count(adresse_client), email_client from apouradresse where email_client = ?");
                psAdr.setInt(1, rsEmail.getInt(1));
                ResultSet rsAdr = psAdr.executeQuery();
                int nb6 = rsAdr.getInt(1);
                if (nb6 == 0) {
                    System.out.println("Le client ayant pour email : "+rsAdr.getInt(2) + " n'a pas d'adresse !");
                    hasError = true;
                }
                rsAdr.close();
                psAdr.close();
            }
            rsEmail.close();
            psEmail.close();

            // Vérifier qu'un produit a au moins une période de disponibilité
            PreparedStatement psProduit = conn.prepareStatement("Select id_produit from produit");
            ResultSet rsProduit = psProduit.executeQuery();
            while (rsProduit.next()) {
                PreparedStatement psDispo = conn.prepareStatement("select count(id_dispo), id_produit from estdispo where id_dispo = ?");
                psDispo.setInt(1, rsProduit.getInt(1));
                ResultSet rsDispo = psDispo.executeQuery();
                int nb7 = rsDispo.getInt(1);
                if (nb7 == 0) {
                    System.out.println("Le produit "+rsDispo.getInt(2) + " n'a pas une période de disponibilité !");
                    hasError = true;
                }
                rsDispo.close();
                psDispo.close();
            }
            rsProduit.close();
            psProduit.close();

            // Vérifier qu'un article est soit un produit, soit un contenant
            PreparedStatement psArt = conn.prepareStatement("Select id_article from article");
            ResultSet rsArt = psArt.executeQuery();
            while (rsArt.next()) {
                PreparedStatement psProd = conn.prepareStatement("Select id_produit from produit where id_produit = ?");
                psProd.setInt(1, rsArt.getInt(1));
                ResultSet rsProd = psProd.executeQuery();
                if (!rsProd.next()) {
                    PreparedStatement psConte = conn.prepareStatement("select id_contenant from contenant where id_contenant = ?");
                    psConte.setInt(1, rsArt.getInt(1));
                    ResultSet rsConte = psConte.executeQuery();
                    if (!rsConte.next()) {
                        System.out.println("L'article "+ rsArt.getInt(1)+" n'est ni un produit ni un contenant !");
                        hasError = true;
                    }
                    rsConte.close();
                    psConte.close();
                }
                rsProd.close();
                psProd.close();
            }
            rsArt.close();
            psArt.close();

            // Vérifier qu'un produit est soit un pc, soit un vrac
            PreparedStatement psProd = conn.prepareStatement("Select id_produit from produit");
            ResultSet rsProd = psProd.executeQuery();
            while (rsProd.next()) {
                PreparedStatement psPc = conn.prepareStatement("Select id_produitpc from produitpc where id_produit = ?");
                psPc.setInt(1, rsProd.getInt(1));
                ResultSet rsPc = psPc.executeQuery();
                if (!rsPc.next()) {
                    PreparedStatement psVr = conn.prepareStatement("Select id_produitvrac from produitvrac where id_produit = ?");
                    psVr.setInt(1, rsProd.getInt(1));
                    ResultSet rsVr = psVr.executeQuery();
                    if (!rsVr.next()) {
                        System.out.println("Le produit "+ rsProd.getInt(1) + " n'est ni un pc, ni un vrac !");
                        hasError = true;
                    }
                    rsVr.close();
                    psVr.close();
                }
                rsPc.close();
                psPc.close();
            }
            rsProd.close();
            psProd.close();
            if (hasError) conn.rollback();
        } catch (SQLException se) {
            System.err.println("Échec de l'affichage du catalogue !");
            se.printStackTrace();
        }
    }
}
