# Spring microservices mapping

```mermaid
graph TD
    Client[Client] -->|Request| APIGateway[API Gateway <br> localhost:9000]

    subgraph "Microservices System"
        APIGateway -->|routes to<br>/orders/**| OrderService[ORDER-SERVICE]
        OrderService -->|OpenFeign call| ProductService[PRODUCT-SERVICE]
        
        APIGateway -->|routes to<br>/products/**| ProductService

        OrderService -- registers & discovers --> Eureka[Eureka Server <br> localhost:8761]
        ProductService -- registers & discovers --> Eureka
        APIGateway -- discovers --> Eureka
        ConfigServer -- registers & discovers --> Eureka
        
        OrderService -->|gets config| ConfigServer[Config Server <br> localhost:8888]
        ProductService -->|gets config| ConfigServer
    end

    ConfigServer -->|reads from| GitRepo[Git Repository]
```

## Best Practices

* **Resilience**: Use **Resilience4J** to implement patterns like *Circuit Breaker*. When the **PRODUCT-SERVICE** fails, the **ORDER-SERVICE** won’t keep waiting indefinitely — instead, it can return a default **fallback response**, preventing the entire system from going down.
* **Distributed Tracing**: Use **Spring Cloud Sleuth** and **Zipkin** to trace a single request as it flows through multiple microservices, making debugging and performance analysis much easier.
* **Security**: Use **Spring Security** with **OAuth2/JWT** at the **API Gateway** to provide centralized authentication and authorization.
* **Asynchronous Communication**: For tasks that don’t require an immediate response, use message queues such as **RabbitMQ** or **Apache Kafka** to reduce service coupling and increase fault tolerance.
* **Containerization**: Package each microservice into a **Docker container** and use **Docker Compose** (for development) or **Kubernetes** (for production) to manage and orchestrate them.
