FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM tomcat:9.0-jdk17-temurin
RUN useradd --system --no-create-home portal
COPY --from=build /app/target/nexabank-portal-3.2.0.war /usr/local/tomcat/webapps/ROOT.war
USER portal
EXPOSE 8080
