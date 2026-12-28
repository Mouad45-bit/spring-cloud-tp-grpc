# TP gRPC

## Objectif

Développer un serveur et des clients gRPC en Java couvrant les quatre modes de communication :
unary, server streaming, client streaming et bidirectional streaming.

## Technologies

Java 17, gRPC 1.58.0, Protocol Buffers 3.24.4, protoc-jar-maven-plugin, JUnit 5, Maven Wrapper.

## Structure

- `tpgrpcserver` : service `CalculatorService` et serveur sur le port 9999 ;
- `tpgrpcclient` : un client par mode de communication.

Les stubs sont générés à la compilation à partir de `src/main/resources/calculator.proto` et ne sont pas versionnés.

## Lancement

Serveur :

```bash
cd tpgrpcserver
./mvnw compile exec:java -Dexec.mainClass=ma.formations.grpc.server.GrpcServer
```

Clients, dans un autre terminal :

```bash
cd tpgrpcclient
./mvnw compile exec:java -Dexec.mainClass=ma.formations.grpc.UnaryModelClient
./mvnw compile exec:java -Dexec.mainClass=ma.formations.grpc.ServerStreamingClient
./mvnw compile exec:java -Dexec.mainClass=ma.formations.grpc.ClientStreamingClient
./mvnw compile exec:java -Dexec.mainClass=ma.formations.grpc.BidirictionnalModelClient
```

Dans PowerShell, mettre le paramètre entre guillemets : `"-Dexec.mainClass=..."`.

Les clients de streaming échangent un message par seconde pendant 10 secondes. `ServerStreamingClient`
et `ClientStreamingClient` se terminent en appuyant sur Entrée.

| Méthode | Mode | Rôle |
|---|---|---|
| `sum` | Unary | Somme de deux nombres |
| `getOperationStream` | Server streaming | Suite d'opérations sur deux nombres |
| `performStream` | Client streaming | Somme des nombres envoyés |
| `fullStream` | Bidirectional streaming | Carré de chaque nombre envoyé |

## Tests

```bash
cd tpgrpcserver
./mvnw test
```
