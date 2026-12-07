package inventory;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;
import java.util.Scanner;

/**
 * Client Java : charge le WSDL, obtient un proxy (port) et appelle les méthodes distantes.
 */
public class InventoryClient {

    public static void main(String[] args) throws Exception {
        URL wsdl = new URL("http://localhost:8080/inventory?wsdl");
        QName serviceName = new QName("http://inventory/", "InventoryService");

        Service service = Service.create(wsdl, serviceName);
        InventoryService inventory = service.getPort(InventoryService.class);

        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            System.out.println("\n===== INVENTAIRE DISTRIBUÉ (client Java) =====");
            System.out.println("1 : Afficher les produits");
            System.out.println("2 : Ajouter un produit");
            System.out.println("3 : Modifier la quantité");
            System.out.println("4 : Supprimer un produit");
            System.out.println("5 : Rechercher un produit par identifiant");
            System.out.println("0 : Quitter");
            System.out.print("Votre choix : ");
            choice = readInt(sc);

            switch (choice) {
                case 1:
                    Product[] list = inventory.getProducts();
                    if (list == null || list.length == 0) {
                        System.out.println("Inventaire vide.");
                    } else {
                        for (Product p : list) System.out.println(p);
                    }
                    break;
                case 2:
                    System.out.print("Identifiant : ");
                    int id = readInt(sc);
                    System.out.print("Nom : ");
                    String name = sc.nextLine();
                    System.out.print("Quantité : ");
                    int qty = readInt(sc);
                    System.out.println(inventory.addProduct(id, name, qty));
                    break;
                case 3:
                    System.out.print("Identifiant : ");
                    int uid = readInt(sc);
                    System.out.print("Nouvelle quantité : ");
                    int nq = readInt(sc);
                    System.out.println(inventory.updateQuantity(uid, nq));
                    break;
                case 4:
                    System.out.print("Identifiant : ");
                    System.out.println(inventory.deleteProduct(readInt(sc)));
                    break;
                case 5:
                    System.out.print("Identifiant : ");
                    Product p = inventory.findProduct(readInt(sc));
                    System.out.println(p == null ? "Produit introuvable." : p);
                    break;
                case 0:
                    System.out.println("Au revoir.");
                    break;
                default:
                    System.out.println("Choix invalide.");
            }
        } while (choice != 0);
    }

    private static int readInt(Scanner sc) {
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Entier attendu, réessayez : ");
            }
        }
    }
}
