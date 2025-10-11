FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY . /workspace
RUN mvn -f /workspace/pom.xml -DskipTests -pl apollo-config-service -am package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/apollo-config-service/target/*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
