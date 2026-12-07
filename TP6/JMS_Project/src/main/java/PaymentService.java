import jakarta.jms.*;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;

import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Etape 5 - PaymentService.
 *  - consomme les commandes de la Queue JMS orders.queue
 *  - simule le paiement
 *  - apres succes uniquement, publie l'evenement OrderPaid dans le Topic Kafka orders-events
 *
 * Usage : mvn exec:java -Dexec.mainClass=PaymentService
 * Etape 6 : -Dbroker=tcp://192.168.1.10:61616 -Dkafka=192.168.1.10:9092
 */
public class PaymentService {

    static final String BROKER_URL = System.getProperty("broker", "tcp://localhost:61616");
    static final String KAFKA_SERVERS = System.getProperty("kafka", "localhost:9092");
    static final String QUEUE_NAME = "orders.queue";
    static final String KAFKA_TOPIC = "orders-events";

    static int eventCounter = 0;

    /** Extraction minimaliste d'un champ JSON (evite une dependance externe). */
    static String field(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*\"?([^\",}]+)\"?").matcher(json);
        return m.find() ? m.group(1) : "";
    }

    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put("bootstrap.servers", KAFKA_SERVERS);
        props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        props.put("acks", "all");

        KafkaProducer<String, String> kafka = new KafkaProducer<>(props);
        ConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);

        try (Connection connection = factory.createConnection()) {
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            MessageConsumer consumer = session.createConsumer(session.createQueue(QUEUE_NAME));
            connection.start();

            System.out.println("[PaymentService] En attente de commandes sur " + QUEUE_NAME + " ...");

            while (true) {
                Message msg = consumer.receive();
                if (!(msg instanceof TextMessage)) continue;

                String json = ((TextMessage) msg).getText();
                String orderId  = field(json, "orderId");
                String customer = field(json, "customer");
                String amount   = field(json, "amount");

                System.out.println("========== PAYMENT SERVICE ==========");
                System.out.println("Commande recue : " + orderId);
                System.out.println("Client : " + customer);
                System.out.println("Montant : " + amount);
                System.out.println("Traitement du paiement...");
                Thread.sleep(1000); // simulation
                boolean paid = true; // simulation : paiement toujours accepte
                System.out.println(paid ? "Paiement accepte." : "Paiement refuse.");

                // Publication Kafka uniquement apres reussite du paiement
                if (paid) {
                    eventCounter++;
                    String event = "{\"eventId\":\"EVT-" + (1000 + eventCounter) + "\","
                            + "\"eventType\":\"OrderPaid\",\"orderId\":\"" + orderId + "\","
                            + "\"customer\":\"" + customer + "\",\"amount\":" + amount + ","
                            + "\"status\":\"PAID\"}";
                    // cle = client -> meme client = meme partition (ordre conserve)
                    RecordMetadata md = kafka.send(new ProducerRecord<>(KAFKA_TOPIC, customer, event)).get();
                    System.out.println("Evenement OrderPaid publie dans Kafka (partition="
                            + md.partition() + ", offset=" + md.offset() + ")");
                }
            }
        } finally {
            kafka.close();
        }
    }
}
