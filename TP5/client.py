import grpc

import monitoring_pb2
import monitoring_pb2_grpc


# Appel Unary RPC
def get_machine(stub, machine_id):
    request = monitoring_pb2.MachineRequest(machine_id=machine_id)

    try:
        response = stub.GetMachine(request)
        print("\n--- Informations de la machine ---")
        print("ID :", response.id)
        print("Nom :", response.name)
        print("Localisation :", response.location)
        print("Etat :", response.status)
    except grpc.RpcError as error:
        print("\nErreur lors de la consultation")
        print("Code :", error.code())
        print("Details :", error.details())


# Appel Server Streaming
def stream_measurements(stub, machine_id):
    request = monitoring_pb2.MachineRequest(machine_id=machine_id)

    try:
        print("\n--- Flux des mesures ---")
        responses = stub.StreamMeasurements(request)
        for measurement in responses:
            print(
                f"Machine : {measurement.machine_name} | "
                f"Temperature : {measurement.temperature} "
                f"{measurement.unit} | "
                f"Timestamp : {measurement.timestamp}"
            )
    except grpc.RpcError as error:
        print("\nErreur lors du streaming")
        print("Code :", error.code())
        print("Details :", error.details())


# Programme principal
def main():
    with grpc.insecure_channel("172.16.96.114:50051") as channel:
        stub = monitoring_pb2_grpc.MonitoringServiceStub(channel)

        # Tests Unary RPC
        get_machine(stub, 1)
        get_machine(stub, 3)
        get_machine(stub, 10)
        print("RABIA MAHIR")
        # Tests Server Streaming
        stream_measurements(stub, 1)
        stream_measurements(stub, 10)


if __name__ == "__main__":
    main()
    print("RABIA MAHIR")
