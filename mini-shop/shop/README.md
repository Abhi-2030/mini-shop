# Mini Shop (Java 17, Maven)

Build:  mvn clean package
Run:    docker compose up --build
Open:   http://localhost:8080

Without Docker, run each in its own terminal:
    java -jar user-service/target/user-service.jar
    java -jar product-service/target/product-service.jar
    java -jar order-service/target/order-service.jar
