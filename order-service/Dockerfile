FROM maven:3.9.5-eclipse-temurin-17 AS build

WORKDIR /app

# Copy parent pom
COPY pom.xml ../pom.xml

# Copy service pom and source
COPY order-service/pom.xml ./pom.xml
COPY order-service/src ./src

# Build the application
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy the jar from build stage
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
