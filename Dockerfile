FROM maven:3.9.5-eclipse-temurin-17
WORKDIR /app/
COPY target/*.jar app.jar
RUN mkdir "files"
#COPY files/* .
EXPOSE 9098
ENTRYPOINT ["java","-jar","./app.jar"]
