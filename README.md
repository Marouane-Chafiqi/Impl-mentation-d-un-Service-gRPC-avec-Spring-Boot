# TP 18 - Service gRPC avec Spring Boot

## Lancer
    mvn clean install      (génère les stubs dans target/generated-sources/protobuf)
    mvn spring-boot:run

Serveur gRPC : localhost:9090 | H2 console : http://localhost:8080/h2-console (jdbc:h2:mem:testdb, user sa)

## Tester (BloomRPC / Postman / grpcurl)
Importer src/main/proto/CompteService.proto, adresse localhost:9090.

SaveCompte :
    {"compte": {"solde": 1500, "dateCreation": "2026-12-19", "type": "EPARGNE"}}
AllComptes : {}
CompteById : {"id": "<id retourné par SaveCompte>"}
TotalSolde : {}

grpcurl (reflection activée) :
    grpcurl -plaintext localhost:9090 list
    grpcurl -plaintext -d '{"compte":{"solde":1500,"type":"EPARGNE"}}' localhost:9090 CompteService/SaveCompte
