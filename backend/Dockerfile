FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY . ./
RUN chmod +x mvnw && ./mvnw package -DskipTests
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "target/backend-0.0.1-SNAPSHOT.jar"]