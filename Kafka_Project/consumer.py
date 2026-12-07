"""
Etape 3 - Consumer Kafka simple (groupe orders-group).
"""
import json
from kafka import KafkaConsumer

# Etape 6 : remplacer par l'IP du PC 1, ex. "192.168.1.10:9092"
BOOTSTRAP = "localhost:9092"

consumer = KafkaConsumer(
    "orders-events",
    bootstrap_servers=BOOTSTRAP,
    group_id="orders-group",
    auto_offset_reset="earliest",
    enable_auto_commit=True,
    value_deserializer=lambda v: json.loads(v.decode("utf-8")),
)

print("[consumer] En attente d'evenements sur orders-events ...")
for message in consumer:
    print("Partition :", message.partition)
    print("Offset :", message.offset)
    print("Evenement :", message.value)
    print("-" * 40)
