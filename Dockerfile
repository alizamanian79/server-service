FROM openjdk:17-jdk-alpine

WORKDIR /app

COPY target/server-0.0.1-SNAPSHOT.jar server-service.jar

EXPOSE 8181

CMD ["java" , "-jar" , "server-service.jar"]

