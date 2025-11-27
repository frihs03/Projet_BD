import java.util.Scanner;

public class Test {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in); // Scanner unique
        try {
            while (true) {
                System.out.println("\n===== Menu =====");
                System.out.println("1. Voir catalogue");
                System.out.println("2. Passer une commande");
                System.out.println("3. Quitter");
                System.out.print("Votre choix : ");
                int choix = sc.nextInt();
                sc.nextLine();

                switch (choix) {
                    case 1:
                        new AfficheCatalogue(); // Affiche le catalogue
                        break;

                    case 2:
                        System.out.print("Mode de paiement : \n0 -> En ligne\n1 -> En boutique\nVotre choix : ");
                        int modePaiement = sc.nextInt();
                        sc.nextLine();

                        // Crée la commande et gère plusieurs lignes à l'intérieur
                        new PasserCommande(modePaiement, sc);
                        break;

                    case 3:
                        System.out.println("Au revoir !");
                        sc.close();
                        System.exit(0);
                        break;

                    default:
                        System.out.println("Votre choix est invalide");
                        break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
