"""
Etape 4 - Consumer Groups et Offsets.

Usage :
    python consumer_group.py payment-group
    python consumer_group.py payment-group manual   # commit manuel (enable_auto_commit=False)
"""
import sys
import json
from kafka import KafkaConsumer

# Etape 6 : remplacer par l'IP du PC 1, ex. "192.168.1.10:9092"
BOOTSTRAP = "localhost:9092"

group_name = sys.argv[1]
manual = len(sys.argv) > 2 and sys.argv[2] == "manual"

consumer = KafkaConsumer(
    "orders-events",
    bootstrap_servers=BOOTSTRAP,
    group_id=group_name,
    auto_offset_reset="earliest",
    enable_auto_commit=not manual,
    value_deserializer=lambda v: json.loads(v.decode("utf-8")),
)

print(f"[{group_name}] Demarrage (commit {'manuel' if manual else 'automatique'})")
for message in consumer:
    print("Groupe :", group_name)
    print("Partition :", message.partition)
    print("Offset :", message.offset)
    print("Evenement :", message.value)
    print("-" * 40)
    if manual:
        consumer.commit()  # validation apres traitement
