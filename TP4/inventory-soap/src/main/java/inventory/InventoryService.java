package inventory;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;

/**
 * Contrat du service (équivalent du fichier IDL en CORBA).
 */
@WebService(name = "InventoryPortType", targetNamespace = "http://inventory/")
public interface InventoryService {

    @WebMethod
    Product[] getProducts();
    @WebMethod
    String addProduct(@WebParam(name = "id") int id, @WebParam(name = "name") String name, @WebParam(name = "quantity") int quantity);
    @WebMethod
    String updateQuantity(@WebParam(name = "id") int id, @WebParam(name = "newQuantity") int newQuantity);

    @WebMethod
    String deleteProduct(@WebParam(name = "id") int id);

    @WebMethod
    Product findProduct(@WebParam(name = "id") int id);
}
