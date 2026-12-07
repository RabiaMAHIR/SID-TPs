"""
Etape 5 - NotificationService (groupe notification-group).
Simule l'envoi d'une notification au client pour chaque evenement OrderPaid.
"""
import json
from kafka import KafkaConsumer

# Etape 6 : remplacer par l'IP du PC 1, ex. "192.168.1.10:9092"
BOOTSTRAP = "192.168.0.104:9092"

consumer = KafkaConsumer(
    "orders-events",
    bootstrap_servers=BOOTSTRAP,
    group_id="notification-group",
    auto_offset_reset="earliest",
    enable_auto_commit=True,
    value_deserializer=lambda v: json.loads(v.decode("utf-8")),
)

print("[NotificationService] En attente d'evenements ...")
for message in consumer:
    event = message.value
    if event.get("eventType") != "OrderPaid":
        continue
    print("========== NOTIFICATION SERVICE ==========")
    print(f"Commande {event['orderId']}")
    print(f"Notification envoyee au client {event['customer']}")
