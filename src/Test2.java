import java.util.Scanner;

public class Test2 {
    public Test2() {
        try {
            while (true) {
                Scanner sc = new Scanner(System.in);
                System.out.println("\n===== Menu =====");
                System.out.println("1. Afficher les alertes");
                System.out.println("2. Appliquer une promotion");
                System.out.println("3. Afficher liste Commande");
                System.out.println("4. Gestionnaire de Commande");
                System.out.println("5. Quitter");
                System.out.print("Votre choix : ");

                int choix = sc.nextInt();
                switch (choix) {
                    case 1:
                        new AlertePeremption();
                        break;
                    case 2:
                        new ModifierPrix();
                        break;
                    case 3 :
                        new AfficheCommande();
                        break;
                    case 4 :
                        System.out.print("Saisissez l'ID de la commande que vous souhaitez Gérer : ");
                        int id_commande = sc.nextInt();
                        new GererCommande(id_commande,sc);
                        break;
                    case 5:
                        System.out.println("Retour au menu principal... !");
                        return;
                    default:
                        System.out.println("Votre choix est invalide");
                        break;
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
