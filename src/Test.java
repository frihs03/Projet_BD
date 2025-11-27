import java.util.Scanner;

public class Test {
    public static void main(String[] args) {
        try {
            String mdp = "Our2faces";
            while (true) {
                Scanner sc = new Scanner(System.in);
                System.out.println("Bienvenue dans notre magasin !");
                System.out.println("1 -> Interface Client "+ "\n"+ "2 -> Interface Personnels"+ "\n"+ "3 -> Quitter");
                System.out.print("Votre choix : ");
                int choix1 = sc.nextInt();
                sc.nextLine();
                switch (choix1) {
                    case 1 :
                        new Test1();
                        break;
                    case 2 :
                        System.out.print("Veuillez saisir votre mot de passe : ");
                        String choix2 = sc.nextLine();
                        if (choix2.equals(mdp)){
                            new Test2();
                        } else System.out.println("Votre mot de passe est invalide");
                        break;
                    case 3 : 
                        System.out.println("Au revoir !");
                        sc.close();
                        System.exit(0);
                        break;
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