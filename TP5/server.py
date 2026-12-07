import grpc
import time
from concurrent import futures

import monitoring_pb2
import monitoring_pb2_grpc

# Donnees des machines
machines = {
    1: {"name": "Machine-A", "location": "Atelier-1", "status": "ACTIVE"},
    2: {"name": "Machine-B", "location": "Atelier-2", "status": "ACTIVE"},
    3: {"name": "Machine-C", "location": "Atelier-3", "status": "MAINTENANCE"},
}


# Implementation du service gRPC
class MonitoringServiceImpl(monitoring_pb2_grpc.MonitoringServiceServicer):

    # Methode Unary RPC
    def GetMachine(self, request, context):
        machine_id = request.machine_id

        if machine_id not in machines:
            context.abort(grpc.StatusCode.NOT_FOUND, "Machine introuvable")

        machine = machines[machine_id]
        return monitoring_pb2.MachineResponse(
            id=machine_id,
            name=machine["name"],
            location=machine["location"],
            status=machine["status"],
        )

    # Methode Server Streaming
    def StreamMeasurements(self, request, context):
        machine_id = request.machine_id

        if machine_id not in machines:
            context.abort(grpc.StatusCode.NOT_FOUND, "Machine introuvable")

        machine = machines[machine_id]

        # Simulation de cinq mesures successives
        temperatures = [35.2, 36.1, 38.5, 42.8, 45.3]

        for temperature in temperatures:
            measurement = monitoring_pb2.Measurement(
                machine_id=machine_id,
                machine_name=machine["name"],
                temperature=temperature,
                timestamp=int(time.time()),
                unit="Celsius",
            )
            print(f"Mesure envoyee : {temperature} C pour {machine['name']}")
            yield measurement
            # Pause pour simuler une mesure progressive
            time.sleep(1)


# Fonction de demarrage du serveur
def serve():
    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    monitoring_pb2_grpc.add_MonitoringServiceServicer_to_server(
        MonitoringServiceImpl(), server
    )

    port = server.add_insecure_port("[::]:50051")
    if port == 0:
        raise RuntimeError("Impossible d'ouvrir le port 50051")

    server.start()
    print(f"Serveur gRPC demarre sur le port {port}")

    try:
        server.wait_for_termination()
    except KeyboardInterrupt:
        print("Arret du serveur...")
        server.stop(grace=0)


if __name__ == "__main__":
    serve()
