# Spring microservices mapping

```mermaid
graph TD
    Client[Client] -->|Request| APIGateway[API Gateway <br> localhost:9000]

    subgraph "Hệ thống Microservices"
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

- **Resilience (Khả năng phục hồi)**: Sử dụng Resilience4J để triển khai các mẫu như Circuit Breaker. Khi PRODUCT-SERVICE bị lỗi, ORDER-SERVICE sẽ không phải chờ đợi mãi mà có thể trả về một phản hồi mặc định (fallback), tránh làm sập cả hệ thống.
- **Distributed Tracing (Truy vết Phân tán)**: Sử dụng Spring Cloud Sleuth và Zipkin để theo dõi một yêu cầu khi nó đi qua nhiều microservices, giúp gỡ lỗi dễ dàng hơn.
- **Security (Bảo mật)**: Sử dụng Spring Security với OAuth2/JWT tại API Gateway để xác thực và phân quyền tập trung.
- **Asynchronous Communication (Giao tiếp Bất đồng bộ)**: Đối với các tác vụ không cần phản hồi ngay lập tức, sử dụng hàng đợi tin nhắn như RabbitMQ hoặc Apache Kafka để giảm sự phụ thuộc và tăng khả năng phục hồi.
- **Containerization (Đóng gói)**: Đóng gói mỗi microservice thành một Docker container và sử dụng Docker Compose (cho môi trường phát triển) hoặc Kubernetes (cho môi trường production) để quản lý và điều phối chúng.
