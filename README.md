# TP 18 : Implémentation d'un Service gRPC avec Spring Boot

Ouvrez le lab 177. Exécutez `mvn test` puis `mvn spring-boot:run`. Le serveur gRPC local écoute sur `127.0.0.1:9090`. Importez `src/main/proto/CompteService.proto` dans BloomRPC ou dans l’interface gRPC de Postman.

1. Appelez `SaveCompte` avec `{"compte":{"solde":120.5,"dateCreation":"2026-01-01","type":"COURANT"}}`.
2. Reprenez l’identifiant pour `CompteById`, puis vérifiez `AllComptes` et `TotalSolde`.
3. Le test exerce les quatre RPC par un transport gRPC en mémoire avec le serveur Spring et une base H2.

Le contrat utilise le type `float` de l’énoncé pour les montants. La valeur persistée est stockée en décimal à deux chiffres.
