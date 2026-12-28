FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
RUN mkdir -p /root/.m2 && printf '<settings><mirrors><mirror><id>gcs</id><url>https://%s.%s/maven2</url><mirrorOf>central</mirrorOf></mirror></mirrors></settings>' "maven-central.storage-download" "googleapis.com" > /root/.m2/settings.xml
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
