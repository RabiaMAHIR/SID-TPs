package inventory;

import javax.xml.ws.Endpoint;

/**
 * Publie le service SOAP. Le WSDL est généré automatiquement.
 */
public class InventoryServer {
    public static void main(String[] args) {
        String url = "http://localhost:8080/inventory";
        Endpoint.publish(url, new InventoryServiceImpl());
        System.out.println("Service SOAP publié.");
        System.out.println("WSDL : " + url + "?wsdl");
    }
}
