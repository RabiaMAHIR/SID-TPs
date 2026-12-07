import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

/**
 * Etape 1 - Consumer JMS (Point-to-Point).
 * Recoit en boucle les commandes de orders.queue.
 * Arret automatique apres 30 s sans message (Ctrl+C possible a tout moment).
 *
 * Usage : mvn exec:java -Dexec.mainClass=OrderConsumer [-Dexec.args="Consumer-A"]
 */
public class OrderConsumer {

    static final String BROKER_URL = System.getProperty("broker", "tcp://localhost:61616");
    static final String QUEUE_NAME = "orders.queue";

    public static void main(String[] args) throws Exception {
        String name = args.length > 0 ? args[0] : "Consumer";

        ConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Queue queue = session.createQueue(QUEUE_NAME);
            MessageConsumer consumer = session.createConsumer(queue);
            connection.start();

            System.out.println("[" + name + "] En attente de commandes sur " + QUEUE_NAME + " ...");

            while (true) {
                Message received = consumer.receive(30000);
                if (received == null) {
                    System.out.println("[" + name + "] Aucun message depuis 30 s, arret.");
                    break;
                }
                if (received instanceof TextMessage) {
                    System.out.println("[" + name + "] Commande recue : " + ((TextMessage) received).getText());
                }
            }
        }
    }
}
