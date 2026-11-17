FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN groupadd --system campus && useradd --system --gid campus campus
COPY --from=build /workspace/target/campus-0.0.1-SNAPSHOT.jar /app/campus.jar
USER campus
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/campus.jar"]
