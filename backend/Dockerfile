FROM maven:3.8.8-jdk-8 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -DskipTests package -B

FROM openjdk:8-jre
WORKDIR /app
COPY --from=build /app/target/customer-management-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
