"""
Etape 5 - AnalyticsService (groupe analytics-group).
Affiche le montant et met a jour un compteur de commandes + un chiffre d'affaires cumule.
"""
import json
from kafka import KafkaConsumer

# Etape 6 : remplacer par l'IP du PC 1, ex. "192.168.1.10:9092"
BOOTSTRAP = "192.168.0.104:9092"

consumer = KafkaConsumer(
    "orders-events",
    bootstrap_servers=BOOTSTRAP,
    group_id="analytics-group",
    auto_offset_reset="earliest",
    enable_auto_commit=True,
    value_deserializer=lambda v: json.loads(v.decode("utf-8")),
)

order_count = 0
total_amount = 0.0

print("[AnalyticsService] En attente d'evenements ...")
for message in consumer:
    event = message.value
    if event.get("eventType") != "OrderPaid":
        continue
    order_count += 1
    total_amount += float(event["amount"])
    print("========== ANALYTICS SERVICE ==========")
    print(f"Commande {event['orderId']} | Montant : {event['amount']}")
    print(f"Statistiques mises a jour : {order_count} commande(s), total = {total_amount}")
