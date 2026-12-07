import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;

/**
 * Etape 2 - Subscriber JMS (Publish/Subscribe).
 *
 * Usage :
 *   Non durable : java OrderSubscriber PaymentService
 *   Durable     : java OrderSubscriber NotificationService durable
 *
 * Abonnement durable : clientId + nom d'abonnement stables (ici = nom du service),
 * ce qui permet de recuperer les messages publies pendant l'absence de l'abonne.
 */
public class OrderSubscriber {

    static final String BROKER_URL = System.getProperty("broker", "tcp://localhost:61616");
    static final String TOPIC_NAME = "orders.topic";

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage : OrderSubscriber <NomService> [durable]");
            System.exit(1);
        }
        String service = args[0];
        boolean durable = args.length > 1 && args[1].equalsIgnoreCase("durable");

        ConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);
        Connection connection = factory.createConnection();
        if (durable) {
            connection.setClientID(service); // identifiant client stable
        }

        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        Topic topic = session.createTopic(TOPIC_NAME);

        MessageConsumer consumer = durable
                ? session.createDurableSubscriber(topic, service + "-sub") // nom d'abonnement stable
                : session.createConsumer(topic);

        connection.start();
        System.out.println("[" + service + "] Abonne a " + TOPIC_NAME
                + (durable ? " (DURABLE)" : " (non durable)"));

        while (true) {
            Message m = consumer.receive();
            if (m instanceof TextMessage) {
                System.out.println("[" + service + "] Evenement recu : " + ((TextMessage) m).getText());
            }
        }
    }
}
