package inventory;

import javax.jws.WebService;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation du service. L'état est partagé par tous les clients
 * grâce à la liste statique (protégée par synchronized car le serveur est multi-thread).
 */
@WebService(
        endpointInterface = "inventory.InventoryService",
        serviceName = "InventoryService",
        portName = "InventoryPort",
        targetNamespace = "http://inventory/")
public class InventoryServiceImpl implements InventoryService {

    private static final List<Product> products = new ArrayList<>();
    static {
        products.add(new Product(1, "Clavier", 25));
        products.add(new Product(2, "Souris", 40));
        products.add(new Product(3, "Écran 24 pouces", 10));
    }
    @Override
    public Product[] getProducts() {
        synchronized (products) {
            return products.toArray(new Product[0]);
        }
    }
    @Override
    public String addProduct(int id, String name, int quantity) {
        if (name == null || name.trim().isEmpty()) {
            return "Erreur : le nom ne peut pas être vide.";
        }
        if (quantity < 0) {
            return "Erreur : la quantité doit être positive ou nulle.";
        }
        synchronized (products) {
            for (Product p : products) {
                if (p.getId() == id) {
                    return "Erreur : un produit avec l'identifiant " + id + " existe déjà.";
                }
            }
            products.add(new Product(id, name.trim(), quantity));
            return "Produit ajouté avec succès : " + name.trim();
        }
    }
    @Override
    public String updateQuantity(int id, int newQuantity) {
        if (newQuantity < 0) {
            return "Erreur : la quantité doit être positive ou nulle.";
        }
        synchronized (products) {
            for (Product p : products) {
                if (p.getId() == id) {
                    p.setQuantity(newQuantity);
                    return "Quantité mise à jour : " + p.getName() + " -> " + newQuantity;
                }
            }
        }
        return "Erreur : produit introuvable (id = " + id + ").";
    }
    @Override
    public String deleteProduct(int id) {
        synchronized (products) {
            for (int i = 0; i < products.size(); i++) {
                if (products.get(i).getId() == id) {
                    Product removed = products.remove(i);
                    return "Produit supprimé : " + removed.getName();
                }
            }
        }
        return "Erreur : produit introuvable (id = " + id + ").";
    }
    @Override
    public Product findProduct(int id) {
        synchronized (products) {
            for (Product p : products) {
                if (p.getId() == id) {
                    return p;
                }
            }
        }
        return null;
    }
}
