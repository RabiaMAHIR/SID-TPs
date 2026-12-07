import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

/**
 * Etape 5 - OrderService : publie une commande dans la Queue JMS orders.queue.
 * (reutilise le Producer de l'etape 1)
 *
 * Usage : mvn exec:java -Dexec.mainClass=OrderService -Dexec.args="CMD-1001 Ahmed Laptop 8500.0"
 *         (tous les arguments sont optionnels)
 * Etape 6 : -Dbroker=tcp://192.168.1.10:61616
 */
public class OrderService {

    static final String BROKER_URL = System.getProperty("broker", "tcp://localhost:61616");
    static final String QUEUE_NAME = "orders.queue";

    public static void main(String[] args) throws Exception {
        String orderId  = args.length > 0 ? args[0] : "CMD-1001";
        String customer = args.length > 1 ? args[1] : "Ahmed";
        String product  = args.length > 2 ? args[2] : "Laptop";
        String amount   = args.length > 3 ? args[3] : "8500.0";

        ConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Queue queue = session.createQueue(QUEUE_NAME);
            MessageProducer producer = session.createProducer(queue);
            producer.setDeliveryMode(DeliveryMode.PERSISTENT);

            String json = "{\"orderId\":\"" + orderId + "\",\"customer\":\"" + customer
                    + "\",\"product\":\"" + product + "\",\"amount\":" + amount + "}";
            producer.send(session.createTextMessage(json));

            System.out.println("========== ORDER SERVICE ==========");
            System.out.println("Commande " + orderId + " publiee dans JMS");
        }
    }
}
