# Image d'exécution uniquement (JRE) : le jar est construit avant par Maven (mvn package)
FROM eclipse-temurin:17-jre-alpine
RUN apk upgrade --no-cache

WORKDIR /app
COPY target/backend-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
