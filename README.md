# TP6 – Architecture distribuée avec JMS (ActiveMQ Artemis) et Apache Kafka

ENSIASD – Taroudant · Systèmes d'Information Distribués – MGSI7

> **Note importante** : les brokers (Artemis, Kafka) n'ont pas pu être exécutés dans l'environnement
> où ce dossier a été généré. Les sorties ci-dessous sont donc les **résultats attendus** (conformes
> au comportement de JMS/Kafka et à l'énoncé). Les **captures d'écran réelles** demandées dans les
> livrables doivent être faites par votre binôme en exécutant les commandes indiquées.

## Contenu du dossier

```
tp6/
├── README.md                  (ce compte rendu)
├── architecture.mmd           (schéma Mermaid de l'architecture finale)
├── JMS_Project/
│   ├── pom.xml
│   └── src/main/java/
│       ├── OrderProducer.java      Étape 1 – Point-to-Point (producteur)
│       ├── OrderConsumer.java      Étape 1 – Point-to-Point (consommateur)
│       ├── OrderPublisher.java     Étape 2 – Publish/Subscribe (publieur)
│       ├── OrderSubscriber.java    Étape 2 – abonné (durable ou non)
│       ├── OrderService.java       Étape 5 – envoie la commande dans JMS
│       └── PaymentService.java     Étape 5 – JMS consumer + Kafka producer
└── Kafka_Project/
    ├── producer.py             Étapes 3-4
    ├── consumer.py             Étape 3
    ├── consumer_group.py       Étape 4
    ├── notification_service.py Étape 5
    ├── analytics_service.py    Étape 5
    └── reporting_service.py    Étape 5
```

## Schéma de l'architecture réalisée

```mermaid
flowchart LR
    C[Client] --> OS[Order Service<br/>Java]
    OS -->|send| Q[(ActiveMQ Artemis<br/>orders.queue)]
    Q -->|receive| PS[Payment Service<br/>consommateur JMS<br/>+ producteur Kafka]
    PS -->|OrderPaid| K[(Kafka<br/>orders-events<br/>3 partitions)]
    K -->|analytics-group| AN[Analytics Service]
    K -->|notification-group| NO[Notification Service]
    K -->|reporting-group| RE[Reporting Service]
```

## Préparation

```bat
java -version
mvn -version
python --version
pip install kafka-python
```

Kafka (depuis le dossier racine de Kafka) :

```bat
bin\windows\kafka-broker-api-versions.bat --bootstrap-server localhost:9092
bin\windows\kafka-topics.bat --create --topic orders-events --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin\windows\kafka-topics.bat --describe --topic orders-events --bootstrap-server localhost:9092
```

Compilation du projet Java :

```bat
cd JMS_Project
mvn compile
```

Les classes se lancent avec `mvn exec:java -Dexec.mainClass=<Classe> -Dexec.args="..."`.

---

## Étape 1 – JMS Point-to-Point

Terminal 1 : `mvn exec:java -Dexec.mainClass=OrderConsumer`
Terminal 2 : `mvn exec:java -Dexec.mainClass=OrderProducer -Dexec.args="3"`

Sortie attendue du consommateur :

```
[Consumer] Commande recue : {"orderId":"CMD-1001","customer":"Ahmed","product":"Laptop","amount":8500.0}
[Consumer] Commande recue : {"orderId":"CMD-1002", ...}
[Consumer] Commande recue : {"orderId":"CMD-1003", ...}
```

| Expérience | Comportement attendu |
|---|---|
| Consommateur arrêté, 2 commandes envoyées, consommateur redémarré | Les 2 messages sont reçus : le broker les a conservés dans la queue (messages persistants). |
| Deux consommateurs sur la même queue | Chaque message est reçu par **un seul** consommateur (répartition, souvent en alternance). |

**Observations** : le broker joue le rôle d'intermédiaire et de tampon ; producteur et consommateur sont
**découplés** dans le temps (le producteur n'attend pas que le consommateur soit disponible) ; en
Point-to-Point, un message n'est consommé qu'une seule fois.

## Étape 2 – JMS Publish/Subscribe

Trois terminaux :

```bat
mvn exec:java -Dexec.mainClass=OrderSubscriber -Dexec.args="PaymentService"
mvn exec:java -Dexec.mainClass=OrderSubscriber -Dexec.args="NotificationService"
mvn exec:java -Dexec.mainClass=OrderSubscriber -Dexec.args="StatisticsService"
```

Publication : `mvn exec:java -Dexec.mainClass=OrderPublisher -Dexec.args="CMD-1001"`

Résultat attendu : les **trois** abonnés affichent `{"eventType":"OrderCreated","orderId":"CMD-1001"}`.

- **Abonnés non durables** : si NotificationService est arrêté pendant la publication, il **perd** l'événement
  et ne reçoit que les suivants après redémarrage ; les deux autres services l'ont reçu.
- **Abonnement durable** (`... -Dexec.args="NotificationService durable"`) : le broker conserve les
  messages publiés pendant l'absence ; au redémarrage avec le même `clientId` et le même nom d'abonnement,
  le service **reçoit les événements manqués**.

## Étape 3 – Kafka : topic, producer, consumer

```bat
cd Kafka_Project
python consumer.py          (terminal 1)
python producer.py 5        (terminal 2)
```

Sortie attendue du producteur (sans clé, la répartition entre partitions varie) :

```
EVT-1001 | cle=None | Partition : 1 | Offset : 0
EVT-1002 | cle=None | Partition : 1 | Offset : 1
EVT-1003 | cle=None | Partition : 2 | Offset : 0
...
```

Si le consommateur est arrêté, de nouveaux événements publiés, puis le consommateur relancé avec le **même
groupe** (`orders-group`) : il reprend **à partir du dernier offset validé** et ne reçoit que les nouveaux
événements (les anciens ne sont pas relus). Kafka conserve les événements (rétention), contrairement à une
queue JMS où le message est supprimé après consommation.

## Étape 4 – Partitions, offsets, consumer groups

**Clés** : `python producer.py 9 keys` / `python producer.py 6 same`
Avec le partitionneur par défaut, une même clé (ex. `USR-25`) est toujours envoyée dans la **même partition**
(ordre conservé pour ce client) ; des clés différentes peuvent atterrir dans des partitions différentes.

| Test | Commande | Résultat attendu |
|---|---|---|
| 1 | 2 × `python consumer_group.py payment-group` | Les 3 partitions sont réparties (ex. 2 + 1) ; chaque événement est traité par **un seul** des deux consommateurs. |
| 2 | 3 × `payment-group` | Une partition par consommateur. |
| 3 | 4 × `payment-group` | Le 4e consommateur est **inactif** (max. 1 consommateur par partition dans un groupe). |
| 4 | `payment-group` + `notification-group` | Chaque groupe reçoit **tous** les événements, indépendamment. |

**Offsets** : un groupe qui redémarre reprend à son dernier offset validé ; un **nouveau groupe** sans offset
utilise `auto_offset_reset="earliest"` et relit tout l'historique. Avec `python consumer_group.py <groupe> manual`
(`enable_auto_commit=False` + `consumer.commit()` après traitement), l'offset n'avance qu'après le traitement :
si le programme s'arrête avant le commit, l'événement est relivré (sémantique *at-least-once*).

## Étape 5 – Projet final JMS + Kafka

Ordre de démarrage (un terminal chacun) :

```bat
mvn exec:java -Dexec.mainClass=PaymentService          (JMS_Project)
python analytics_service.py                             (Kafka_Project)
python notification_service.py
python reporting_service.py
mvn exec:java -Dexec.mainClass=OrderService -Dexec.args="CMD-1001 Ahmed Laptop 8500.0"
```

Sortie attendue (conforme à l'énoncé) :

```
========== ORDER SERVICE ==========
Commande CMD-1001 publiee dans JMS
========== PAYMENT SERVICE ==========
Commande recue : CMD-1001
Client : Ahmed
Montant : 8500.0
Traitement du paiement...
Paiement accepte.
Evenement OrderPaid publie dans Kafka (partition=.., offset=..)
========== ANALYTICS SERVICE ==========
Commande CMD-1001 | Montant : 8500.0
Statistiques mises a jour : 1 commande(s), total = 8500.0
========== NOTIFICATION SERVICE ==========
Commande CMD-1001
Notification envoyee au client Ahmed
========== REPORTING SERVICE ==========
Commande CMD-1001 | Client : Ahmed | Montant : 8500.0
Evenement enregistre (partition .., offset ..)
```

**Expérience complémentaire** : NotificationService arrêté → nouvelle commande → redémarrage avec le même
groupe `notification-group` : il reçoit l'événement manqué, car son offset n'a pas avancé et Kafka a conservé
l'événement (tant que la rétention, 7 jours par défaut, n'est pas dépassée). Analytics et Reporting, eux,
l'ont reçu immédiatement : les groupes sont indépendants.

## Étape 6 – Test distribué (2 ou 3 PC)

1. `ipconfig` sur chaque PC pour relever l'IPv4 (ex. PC 1 = 192.168.1.10).
2. **Artemis** (PC 1) : dans `broker.xml`, remplacer `localhost` par `0.0.0.0` dans l'acceptor
   `tcp://0.0.0.0:61616`, puis redémarrer.
3. **Kafka** (PC 1), fichier de config KRaft :
   ```
   listeners=PLAINTEXT://0.0.0.0:9092
   advertised.listeners=PLAINTEXT://192.168.1.10:9092
   ```
   puis redémarrer. (Si `advertised.listeners` annonce `localhost`, les clients distants échouent.)
4. Pare-feu Windows du PC 1 : autoriser les ports TCP **61616** et **9092** (ne pas désactiver le pare-feu).
5. Vérifier depuis PC 2/3 :
   ```powershell
   ping 192.168.1.10
   Test-NetConnection 192.168.1.10 -Port 61616
   Test-NetConnection 192.168.1.10 -Port 9092
   ```
   `TcpTestSucceeded : True` attendu.
6. Côté Java, utiliser les propriétés prévues (pas de modification du code) :
   ```bat
   mvn exec:java -Dexec.mainClass=OrderService -Dbroker=tcp://192.168.1.10:61616
   mvn exec:java -Dexec.mainClass=PaymentService -Dbroker=tcp://192.168.1.10:61616 -Dkafka=192.168.1.10:9092
   ```
   Côté Python, remplacer `BOOTSTRAP = "localhost:9092"` par `"192.168.1.10:9092"` dans chaque script.
7. Lancer le scénario comme à l'étape 5 ; les journaux doivent montrer l'envoi sur le PC 2, la réception du
   paiement sur le PC 3, la publication Kafka, puis la réception par les trois groupes.

Ne pas exposer ces ports sur Internet : réseau local uniquement.

## Bilan

- **JMS** (Artemis) : bien adapté à la livraison fiable d'un message à **un** consommateur (queue) ou
  diffusion éphémère/durable (topic) ; le message est supprimé une fois consommé.
- **Kafka** : journal d'événements **persistant et rejouable**, parallélisme par partitions, plusieurs
  groupes de consommateurs indépendants, reprise via les offsets.
- L'intégration combine les deux : JMS pour la commande (travail à exécuter une fois), Kafka pour
  l'événement métier (information à diffuser et conserver). Les services ne communiquent jamais
  directement entre eux : ils sont découplés par les brokers.

## Livrables restant à produire par le binôme

- [x] Projet Java JMS · [x] Projet Python Kafka · [x] Code du projet final · [x] Schéma d'architecture
- [ ] Captures d'écran réelles : expériences JMS, expériences Kafka, exécution complète, test distribué
      (avec une courte explication du comportement observé).
