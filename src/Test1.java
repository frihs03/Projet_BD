import java.util.Scanner;

public class Test1 {
    public Test1() {
        Scanner sc = new Scanner(System.in); // Scanner unique
        try {
            while (true) {
                System.out.println("\n===== Menu =====");
                System.out.println("1. Voir catalogue");
                System.out.println("2. Passer une commande");
                System.out.println("3. Annuler une commande");
                System.out.println("4. Quitter");
                System.out.print("Votre choix : ");
                int choix = sc.nextInt();
                sc.nextLine();

                switch (choix) {
                    case 1:
                        new AfficheCatalogue(); // Affiche le catalogue
                        break;

                    case 2:
                        // Crée la commande et gère plusieurs lignes à l'intérieur
                        PasserCommande pc = new PasserCommande(sc);
                        new ClotureCommande(pc, sc);
                        break;
                    
                    case 3:
                        // Annulation d'une commande
                        System.out.print("Saisissez l'ID de la commande que vous souhaitez annuler : ");
                        int id_commande = sc.nextInt();
                        new AnnulerCommande(id_commande);
                        break;

                    case 4:
                        System.out.println("Au revoir !");
                        sc.close();
                        System.exit(0);
                        break;

                    default:
                        System.out.println("Votre choix est invalide !");
                        break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
