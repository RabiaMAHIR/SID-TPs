"""
Etape 5 - ReportingService (groupe reporting-group).
Conserve les evenements OrderPaid (affichage + fichier report.jsonl) pour produire des rapports.
"""
import json
from kafka import KafkaConsumer


# Etape 6 : remplacer par l'IP du PC 1, ex. "192.168.1.10:9092"
BOOTSTRAP = "192.168.0.104:9092"

consumer = KafkaConsumer(
    "orders-events",
    bootstrap_servers=BOOTSTRAP,
    group_id="reporting-group",
    auto_offset_reset="earliest",
    enable_auto_commit=True,
    value_deserializer=lambda v: json.loads(v.decode("utf-8")),
)

print("[ReportingService] En attente d'evenements ...")
with open("report.jsonl", "a", encoding="utf-8") as report:
    for message in consumer:
        event = message.value
        if event.get("eventType") != "OrderPaid":
            continue
        report.write(json.dumps(event) + "\n")
        report.flush()
        print("========== REPORTING SERVICE ==========")
        print(f"Commande {event['orderId']} | Client : {event['customer']} | Montant : {event['amount']}")
        print(f"Evenement enregistre (partition {message.partition}, offset {message.offset})")
