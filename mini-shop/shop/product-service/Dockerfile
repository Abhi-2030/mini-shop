FROM eclipse-temurin:17-jre-alpine
COPY target/product-service.jar /app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app.jar"]
