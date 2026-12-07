import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

/**
 * Etape 2 - Publisher JMS (Publish/Subscribe).
 * Publie un evenement OrderCreated dans le Topic orders.topic.
 *
 * Usage : mvn exec:java -Dexec.mainClass=OrderPublisher [-Dexec.args="CMD-1001"]
 */
public class OrderPublisher {

    static final String BROKER_URL = System.getProperty("broker", "tcp://localhost:61616");
    static final String TOPIC_NAME = "orders.topic";

    public static void main(String[] args) throws Exception {
        String orderId = args.length > 0 ? args[0] : "CMD-1001";

        ConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Topic topic = session.createTopic(TOPIC_NAME);
            MessageProducer publisher = session.createProducer(topic);

            TextMessage event = session.createTextMessage(
                    "{\"eventType\":\"OrderCreated\",\"orderId\":\"" + orderId + "\"}");
            publisher.send(event);

            System.out.println("[OrderPublisher] Evenement OrderCreated (" + orderId
                    + ") publie dans " + TOPIC_NAME);
            publisher.close();
            session.close();
        }
    }
}
