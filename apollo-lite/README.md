# apollo-lite

A minimal, runnable Apollo-style configuration system featuring:

- Admin Service (publish configs)
- Config Service (serve configs, long-poll notifications)
- Java Client with Spring Boot autoconfiguration (hot inject properties)
- MySQL + Redis infra via docker-compose

## Run locally

1. Start infra:
```bash
cd apollo-lite
docker compose up -d mysql redis
```

2. Build services (requires JDK 17 + Maven):
```bash
mvn -f pom.xml -DskipTests package
```

3. Start Config Service and Admin Service:
```bash
(java -jar apollo-config-service/target/apollo-config-service-0.1.0-SNAPSHOT.jar &) 
(java -jar apollo-admin-service/target/apollo-admin-service-0.1.0-SNAPSHOT.jar &)
```

4. Initialize sample namespace (via DB or extend admin APIs to create app/cluster/namespace/items) and publish:
```bash
curl -X POST http://localhost:8081/api/admin/publish -H 'Content-Type: application/json' \
  -d '{"appId":"sample-app","clusterName":"default","namespaceName":"application"}'
```

5. Run sample app:
```bash
java -jar apollo-sample/target/apollo-sample-0.1.0-SNAPSHOT.jar
curl localhost:8085/hello
```

Notes: This is a simplified reference; production needs auth, RBAC, error handling, gray rules, and more.
