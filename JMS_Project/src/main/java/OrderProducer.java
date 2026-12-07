import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

/**
 * Etape 1 - Producer JMS (Point-to-Point).
 * Publie des commandes dans la Queue orders.queue.
 *
 * Usage : mvn exec:java -Dexec.mainClass=OrderProducer [-Dexec.args="3"]
 *   (argument optionnel = nombre de commandes a envoyer, defaut 1)
 */
public class OrderProducer {

    // Remplacer localhost par l'IP du PC 1 pour l'Etape 6 (test distribue)
    static final String BROKER_URL = System.getProperty("broker", "tcp://localhost:61616");
    static final String QUEUE_NAME = "orders.queue";

    public static void main(String[] args) throws Exception {
        int count = args.length > 0 ? Integer.parseInt(args[0]) : 1;

        ConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Queue queue = session.createQueue(QUEUE_NAME);
            MessageProducer producer = session.createProducer(queue);
            producer.setDeliveryMode(DeliveryMode.PERSISTENT);

            for (int i = 1; i <= count; i++) {
                String orderId = "CMD-" + (1000 + i);
                TextMessage message = session.createTextMessage(
                        "{\"orderId\":\"" + orderId + "\",\"customer\":\"Ahmed\","
                                + "\"product\":\"Laptop\",\"amount\":8500.0}");
                producer.send(message);
                System.out.println("[OrderProducer] Commande " + orderId + " envoyee dans " + QUEUE_NAME);
            }
            producer.close();
            session.close();
        }
    }
}
