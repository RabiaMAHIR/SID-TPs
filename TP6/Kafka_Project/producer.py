"""
Etapes 3 et 4 - Producer Kafka.

Usage :
    python producer.py                 # 5 evenements, sans cle
    python producer.py 10              # 10 evenements, sans cle
    python producer.py 10 keys         # 10 evenements avec cle (USR-25, USR-26, USR-27 en rotation)
    python producer.py 6 same          # 6 evenements avec la MEME cle USR-25
"""
import json
import sys
from kafka import KafkaProducer

# Etape 6 : remplacer par l'IP du PC 1, ex. "192.168.1.10:9092"
BOOTSTRAP = "localhost:9092"
TOPIC = "orders-events"

count = int(sys.argv[1]) if len(sys.argv) > 1 else 5
mode = sys.argv[2] if len(sys.argv) > 2 else "nokey"

producer = KafkaProducer(
    bootstrap_servers=BOOTSTRAP,
    key_serializer=lambda k: k.encode("utf-8") if k else None,
    value_serializer=lambda v: json.dumps(v).encode("utf-8"),
)

users = ["USR-25", "USR-26", "USR-27"]

for i in range(1, count + 1):
    event = {
        "eventId": f"EVT-{1000 + i}",
        "eventType": "OrderCreated",
        "orderId": f"CMD-{1000 + i}",
        "customer": "Ahmed",
        "amount": 8500.0,
    }
    if mode == "keys":
        key = users[(i - 1) % len(users)]
    elif mode == "same":
        key = "USR-25"
    else:
        key = None

    metadata = producer.send(TOPIC, key=key, value=event).get(timeout=10)
    print(f"{event['eventId']} | cle={key} | Partition : {metadata.partition} | Offset : {metadata.offset}")

producer.flush()
producer.close()
