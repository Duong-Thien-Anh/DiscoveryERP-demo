# Discovery ERP Service
A Spring Cloud Netflix Eureka Server for service discovery and registration in the ERP microservices architecture.
## Overview
**Service Name:** Discovery Service (Eureka Server)  
**Port:** 8761  
**Framework:** Spring Cloud Netflix Eureka  
**Java Version:** 17  
## Quick Start
### Prerequisites
- Java 17 or later
- Maven 3.6+
- Docker & Docker Compose (for containerized setup)
### Run Locally
1. **Build the application:**
   \\\ash
   ./mvnw clean install
   \\\
2. **Run the application:**
   \\\ash
   ./mvnw spring-boot:run
   \\\
3. **Access the Eureka Dashboard:**
   - URL: http://localhost:8761
   - Username: admin
   - Password: admin123
### Run with Docker
1. **Build Docker image:**
   \\\ash
   docker build -t discovery-erp-service:1.0.0 .
   \\\
2. **Run with Docker Compose:**
   \\\ash
   docker-compose up -d
   \\\
3. **View logs:**
   \\\ash
   docker-compose logs -f discovery-service
   \\\
## Configuration Profiles
### Development (Default)
- **Profile:** default
- **File:** application.yaml
- **Self-Preservation:** Disabled
- **Cache Update:** 5 seconds
- **Best for:** Local development
### Docker
- **Profile:** docker
- **File:** application-docker.yaml
- **Self-Preservation:** Enabled
- **Cache Update:** 5 seconds
- **Best for:** Docker Compose environments
### Production
- **Profile:** prod
- **File:** application-prod.yaml
- **Self-Preservation:** Enabled
- **Cache Update:** 10 seconds
- **Best for:** Production environments
## API Endpoints
### Health Check
\\\ash
curl http://localhost:8761/actuator/health
\\\
### Get All Registered Services
\\\ash
curl http://localhost:8761/eureka/apps
\\\
### Get Specific Service
\\\ash
curl http://localhost:8761/eureka/apps/AUTH-SERVICE
\\\
### Get Service Instance
\\\ash
curl http://localhost:8761/eureka/apps/AUTH-SERVICE/auth-service:8081
\\\
## Service Registration
### For Client Services
Add Eureka Client Dependency:
\\\xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
\\\
Add to Application Class:
\\\java
@SpringBootApplication
@EnableDiscoveryClient
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
\\\
Configure application.yaml:
\\\yaml
spring:
  application:
    name: auth-service
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
  instance:
    hostname: localhost
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30
    lease-expiration-duration-in-seconds: 90
\\\
## Configuration Properties
### Key Settings
\\\yaml
eureka:
  instance:
    hostname: localhost
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30      # Heartbeat interval
    lease-expiration-duration-in-seconds: 90   # Lease expiration time
  client:
    register-with-eureka: false  # false for Eureka server
    fetch-registry: false         # false for Eureka server
    service-url:
      defaultZone: http://localhost:8761/eureka/
  server:
    enable-self-preservation: false             # Disable in dev, enable in prod
    response-cache-update-interval-ms: 5000    # Cache refresh interval
    eviction-interval-timer-in-ms: 5000        # Instance eviction check
    renewal-percent-threshold: 0.85             # Min renewal threshold
\\\
## Dashboard Features
Access http://localhost:8761 to view:
- **Registered Instances:** All registered services and their health status
- **Instance Status:** UP, DOWN, OUT_OF_SERVICE
- **Lease Information:** Renewal intervals and expiration times
- **System Status:** Server uptime and environment information
## Monitoring & Health
### Actuator Endpoints
\\\ash
# Health Check
curl http://localhost:8761/actuator/health
# Application Info
curl http://localhost:8761/actuator/info
# Metrics
curl http://localhost:8761/actuator/metrics
# Environment
curl http://localhost:8761/actuator/env
\\\
## Troubleshooting
### Services Not Registering
1. Verify Eureka server is running
2. Check network connectivity
3. Verify eureka.client.service-url.defaultZone is correct
4. Check service logs for errors
### Service Shows as DOWN
1. Verify service health endpoint is working
2. Check network connectivity
3. Verify service is actually running
4. Check service logs
### EMERGENCY Self-Preservation Message
This occurs when less than 85% of services are sending heartbeats. This is normal if services are intentionally offline. To disable in development:
\\\yaml
eureka:
  server:
    enable-self-preservation: false
\\\
## Docker Commands
\\\ash
# Start all services
docker-compose up -d
# View logs
docker-compose logs -f discovery-service
# Stop services
docker-compose down
# Stop and remove volumes
docker-compose down -v
# Rebuild image
docker-compose up -d --build
# View service status
docker-compose ps
# Execute command in container
docker-compose exec discovery-service sh
\\\
## Security
Default credentials for Eureka Dashboard:
- **Username:** admin
- **Password:** admin123
Change these credentials in application.yaml or environment variables for production.
## Project Structure
\\\
DiscoveryERP-Service/
├── src/
│   ├── main/
│   │   ├── java/vn/derp/discoveryerpservice/
│   │   │   ├── DiscoveryErpServiceApplication.java
│   │   │   └── config/
│   │   │       └── SecurityConfig.java
│   │   └── resources/
│   │       ├── application.yaml
│   │       ├── application-docker.yaml
│   │       └── application-prod.yaml
│   └── test/
├── Dockerfile
├── .dockerignore
├── pom.xml
└── README.md
\\\
## Dependencies
- Spring Cloud Netflix Eureka Server
- Spring Boot Actuator
- Spring Security
- Lombok
- Java 17
## Version Information
- Spring Boot: 3.2.3
- Spring Cloud: 2023.0.0
- Java: 17
- Maven: 3.6+
## Support & Documentation
- [Spring Cloud Eureka Documentation](https://cloud.spring.io/spring-cloud-netflix/reference/html/)
- [Eureka Wiki](https://github.com/Netflix/eureka/wiki)
- [Design Document](./DISCOVERY_SERVICE_DESIGN.md)
## License
Proprietary - ERP Demo System
