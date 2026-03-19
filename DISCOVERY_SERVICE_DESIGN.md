# Discovery Service - Detailed Design Document

## Service Overview

**Service Name:** Discovery Service (Eureka Server)  
**Port:** 8761  
**Purpose:** Service Discovery, Service Registration, Load Balancing, Health Monitoring  
**Framework:** Spring Cloud Netflix Eureka

---

## 1. What is Service Discovery?

Service Discovery is a pattern in microservices architecture that allows services to find and communicate with each other without hard-coding hostnames and ports. The Discovery Service acts as a registry where all microservices register themselves and discover other services.

### Key Benefits:
- **Dynamic Service Location:** Services can be added, removed, or moved without reconfiguring other services
- **Load Balancing:** Automatic client-side load balancing across multiple instances
- **Health Monitoring:** Automatic detection of unhealthy service instances
- **Fault Tolerance:** Automatic failover to healthy instances
- **Scalability:** Easy horizontal scaling of services

---

## 2. Technology Stack

```xml
<!-- pom.xml dependencies -->
<project>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.3</version>
    </parent>
    
    <properties>
        <java.version>17</java.version>
        <spring-cloud.version>2023.0.0</spring-cloud.version>
    </properties>
    
    <dependencies>
        <!-- Eureka Server -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
        </dependency>
        
        <!-- Spring Boot Actuator for Health Checks -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <!-- Optional: Spring Security for Dashboard -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
    
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

---

## 3. Project Structure

```
discovery-service/
├── src/
│   ├── main/
│   │   ├── java/com/erp/discovery/
│   │   │   ├── DiscoveryServiceApplication.java
│   │   │   └── config/
│   │   │       └── SecurityConfig.java (optional)
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-docker.yml
│   │       └── application-prod.yml
│   └── test/
│       └── java/com/erp/discovery/
├── Dockerfile
└── pom.xml
```

---

## 4. Main Application Class

### DiscoveryServiceApplication.java

```java
package com.erp.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}
```

**Key Annotations:**
- `@EnableEurekaServer`: Enables the Eureka Server functionality
- `@SpringBootApplication`: Standard Spring Boot application annotation

---

## 5. Configuration Files

### 5.1 application.yml (Development/Standalone Mode)

```yaml
spring:
  application:
    name: discovery-service

server:
  port: 8761

eureka:
  instance:
    hostname: localhost
    prefer-ip-address: false
  
  client:
    # Don't register this Eureka server with itself
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://${eureka.instance.hostname}:${server.port}/eureka/
  
  server:
    # Disable self-preservation mode in development
    enable-self-preservation: false
    # Response cache update interval
    response-cache-update-interval-ms: 5000
    # Eviction interval for expired instances
    eviction-interval-timer-in-ms: 5000
    # Renewal threshold percentage
    renewal-percent-threshold: 0.85
    # Expected number of renewal per minute
    expected-client-renewal-interval-seconds: 30

# Actuator Configuration
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,env
  endpoint:
    health:
      show-details: always

# Logging
logging:
  level:
    root: INFO
    com.netflix.eureka: INFO
    com.netflix.discovery: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

### 5.2 application-docker.yml (Docker Environment)

```yaml
spring:
  application:
    name: discovery-service

server:
  port: 8761

eureka:
  instance:
    hostname: discovery-service
    prefer-ip-address: true
  
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://${eureka.instance.hostname}:${server.port}/eureka/
  
  server:
    enable-self-preservation: true
    response-cache-update-interval-ms: 5000
    eviction-interval-timer-in-ms: 10000
    renewal-percent-threshold: 0.85

logging:
  level:
    root: INFO
    com.netflix.eureka: INFO
```

### 5.3 application-prod.yml (Production Environment)

```yaml
spring:
  application:
    name: discovery-service

server:
  port: 8761

eureka:
  instance:
    hostname: ${EUREKA_HOSTNAME:discovery-service}
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30
    lease-expiration-duration-in-seconds: 90
  
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://${eureka.instance.hostname}:${server.port}/eureka/
  
  server:
    # Enable self-preservation in production
    enable-self-preservation: true
    # Wait time before accepting requests (ms)
    wait-time-in-ms-when-sync-empty: 5000
    response-cache-update-interval-ms: 10000
    eviction-interval-timer-in-ms: 15000
    renewal-percent-threshold: 0.85
    # Number of threads for replication
    max-threads-for-peer-replication: 20

# Security (if enabled)
# spring:
#   security:
#     user:
#       name: ${EUREKA_USERNAME:admin}
#       password: ${EUREKA_PASSWORD:admin123}

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when-authorized

logging:
  level:
    root: WARN
    com.netflix.eureka: INFO
    com.netflix.discovery: INFO
```

---

## 6. Important Eureka Configuration Properties

### Instance Configuration
```yaml
eureka:
  instance:
    # The hostname/IP of the service instance
    hostname: localhost
    
    # Use IP address instead of hostname
    prefer-ip-address: true
    
    # Instance ID (should be unique)
    instance-id: ${spring.application.name}:${random.value}
    
    # Heartbeat interval (default: 30s)
    lease-renewal-interval-in-seconds: 30
    
    # Lease expiration (default: 90s)
    lease-expiration-duration-in-seconds: 90
```

### Client Configuration
```yaml
eureka:
  client:
    # Register this service with Eureka
    register-with-eureka: false  # false for Eureka server itself
    
    # Fetch registry from Eureka
    fetch-registry: false  # false for Eureka server itself
    
    # Eureka server URL
    service-url:
      defaultZone: http://localhost:8761/eureka/
    
    # Registry fetch interval (default: 30s)
    registry-fetch-interval-seconds: 30
```

### Server Configuration
```yaml
eureka:
  server:
    # Self-preservation mode (protects against network issues)
    enable-self-preservation: true
    
    # Response cache update interval
    response-cache-update-interval-ms: 10000
    
    # Eviction interval for expired instances
    eviction-interval-timer-in-ms: 15000
    
    # Renewal threshold percentage
    renewal-percent-threshold: 0.85
    
    # Expected renewal interval
    expected-client-renewal-interval-seconds: 30
```

---

## 7. How Services Register with Eureka

### Client Service Configuration Example

**Auth Service application.yml:**
```yaml
spring:
  application:
    name: auth-service

server:
  port: 8081

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
  
  instance:
    hostname: localhost
    prefer-ip-address: true
    instance-id: ${spring.application.name}:${random.value}
    lease-renewal-interval-in-seconds: 30
    lease-expiration-duration-in-seconds: 90
```

**Client Service Dependencies:**
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

**Client Service Main Class:**
```java
@SpringBootApplication
@EnableDiscoveryClient  // or @EnableEurekaClient
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
```

---

## 8. Service-to-Service Communication

### 8.1 Using Feign Client (Recommended)

```java
@FeignClient(name = "auth-service")
public interface AuthServiceClient {
    
    @GetMapping("/api/auth/validate")
    ValidationResponse validateToken(@RequestHeader("Authorization") String token);
}
```

**How it works:**
1. Feign client looks up "auth-service" in Eureka
2. Gets list of available instances
3. Performs client-side load balancing
4. Makes the HTTP request to selected instance

### 8.2 Using RestTemplate with LoadBalancer

```java
@Configuration
public class RestTemplateConfig {
    
    @Bean
    @LoadBalanced  // Enable client-side load balancing
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

@Service
public class SomeService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    public String callAuthService() {
        // Use service name instead of hostname:port
        String url = "http://auth-service/api/auth/validate";
        return restTemplate.getForObject(url, String.class);
    }
}
```

### 8.3 Using WebClient with LoadBalancer

```java
@Configuration
public class WebClientConfig {
    
    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}

@Service
public class SomeService {
    
    private final WebClient webClient;
    
    public SomeService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }
    
    public Mono<String> callAuthService() {
        return webClient.get()
            .uri("http://auth-service/api/auth/validate")
            .retrieve()
            .bodyToMono(String.class);
    }
}
```

---

## 9. Eureka Dashboard

The Eureka Server provides a web dashboard at:
```
http://localhost:8761
```

### Dashboard Features:
- **Instance Registry:** Lists all registered services and their instances
- **Instance Status:** Shows health status of each instance
- **Lease Information:** Displays renewal intervals and lease expiration
- **System Status:** Shows server uptime and environment information
- **DS Replicas:** Shows replication status (for clustered Eureka)

### Dashboard Information:
```
General Info:
- Environment: test
- Data center: default
- Current time: 2026-03-19 10:00:00

Registered Instances:
Application         AMIs        Availability Zones    Status
AUTH-SERVICE        1           (1) (1)              UP (1) - auth-service:8081
USER-SERVICE        1           (1) (1)              UP (1) - user-service:8082
PRODUCT-SERVICE     1           (1) (1)              UP (1) - product-service:8083
```

---

## 10. Docker Configuration

### Dockerfile

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

# Copy Maven files
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src src

# Build application
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy JAR from builder
COPY --from=builder /app/target/*.jar app.jar

# Create non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Expose Eureka port
EXPOSE 8761

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8761/actuator/health || exit 1

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## 11. Docker Compose Integration

### docker-compose.yml (excerpt)

```yaml
version: '3.8'

services:
  # Discovery Service (Eureka Server)
  discovery-service:
    build: ./discovery-service
    container_name: discovery-service
    ports:
      - "8761:8761"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
    networks:
      - erp-network
    healthcheck:
      test: ["CMD", "wget", "--spider", "-q", "http://localhost:8761/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 5
      start_period: 60s

  # Auth Service
  auth-service:
    build: ./auth-service
    ports:
      - "8081:8081"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - EUREKA_CLIENT_SERVICE-URL_DEFAULTZONE=http://discovery-service:8761/eureka/
      - DB_PASSWORD=${AUTH_DB_PASSWORD}
    depends_on:
      discovery-service:
        condition: service_healthy
      auth-db:
        condition: service_started
    networks:
      - erp-network

  # User Service
  user-service:
    build: ./user-service
    ports:
      - "8082:8082"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - EUREKA_CLIENT_SERVICE-URL_DEFAULTZONE=http://discovery-service:8761/eureka/
      - DB_PASSWORD=${USER_DB_PASSWORD}
    depends_on:
      discovery-service:
        condition: service_healthy
      user-db:
        condition: service_started
    networks:
      - erp-network

  # Product Service
  product-service:
    build: ./product-service
    ports:
      - "8083:8083"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - EUREKA_CLIENT_SERVICE-URL_DEFAULTZONE=http://discovery-service:8761/eureka/
      - DB_PASSWORD=${PRODUCT_DB_PASSWORD}
    depends_on:
      discovery-service:
        condition: service_healthy
      product-db:
        condition: service_started
    networks:
      - erp-network

networks:
  erp-network:
    driver: bridge
```

---

## 12. Service Registration Flow

### Step-by-Step Registration Process:

1. **Service Startup:**
   - Service starts and loads Eureka client configuration
   - Reads `eureka.client.service-url.defaultZone` to find Eureka server

2. **Registration:**
   - Service sends registration request to Eureka server
   - Includes: service name, host, port, health check URL, metadata

3. **Heartbeat (Lease Renewal):**
   - Service sends heartbeat every 30 seconds (default)
   - Tells Eureka "I'm still alive"

4. **Registry Fetch:**
   - Service fetches registry of other services every 30 seconds
   - Updates local cache of available services

5. **De-registration:**
   - On graceful shutdown, service sends de-registration request
   - Eureka immediately removes it from registry

6. **Lease Expiration:**
   - If no heartbeat received for 90 seconds (default)
   - Eureka marks instance as DOWN
   - After eviction interval, removes from registry

---

## 13. Health Check Integration

### Service Health Endpoint

Each registered service should expose a health endpoint:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: always
```

**Health Check URL:** `http://service-host:port/actuator/health`

### Eureka Health Indicator

Eureka automatically includes a health indicator:

```json
{
  "status": "UP",
  "components": {
    "eureka": {
      "status": "UP",
      "details": {
        "applications": {
          "AUTH-SERVICE": 1,
          "USER-SERVICE": 1,
          "PRODUCT-SERVICE": 1
        }
      }
    }
  }
}
```

---

## 14. High Availability Setup (Optional)

For production environments, run multiple Eureka servers:

### Eureka Server 1 (application-ha-1.yml):
```yaml
eureka:
  instance:
    hostname: eureka-server-1
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://eureka-server-2:8761/eureka/
```

### Eureka Server 2 (application-ha-2.yml):
```yaml
eureka:
  instance:
    hostname: eureka-server-2
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://eureka-server-1:8761/eureka/
```

### Client Configuration for HA:
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://eureka-server-1:8761/eureka/,http://eureka-server-2:8761/eureka/
```

---

## 15. Troubleshooting Guide

### Common Issues:

**1. Service Not Registering:**
```
Check:
- Eureka server is running
- Network connectivity between service and Eureka
- eureka.client.register-with-eureka=true
- Correct defaultZone URL
```

**2. Service Shows as DOWN:**
```
Check:
- Health endpoint is accessible
- Heartbeat interval is appropriate
- No network issues
- Service is actually running
```

**3. Self-Preservation Mode Triggered:**
```
Message: "EMERGENCY! EUREKA MAY BE INCORRECTLY CLAIMING INSTANCES ARE UP WHEN THEY'RE NOT"

Reason: Less than 85% of services are sending heartbeats
Solution: 
- Check network connectivity
- Verify services are running
- In dev: disable with enable-self-preservation: false
```

**4. Instances Not Visible:**
```
Check:
- Response cache update interval
- Registry fetch interval
- Wait for cache refresh (default 30s)
```

---

## 16. Monitoring and Metrics

### Key Metrics to Monitor:

```yaml
# Expose Prometheus metrics
management:
  metrics:
    export:
      prometheus:
        enabled: true
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

**Important Metrics:**
- `eureka.server.numOfReplicasInSync` - Number of replicas in sync
- `eureka.server.numOfKnownPeers` - Number of known peer nodes
- `eureka.server.numberOfRenewsInLastMin` - Heartbeats per minute
- `eureka.server.numberOfReplicationsInLastMin` - Replication events
- `eureka.client.registry.count` - Number of registered instances

---

## 17. Security Configuration (Optional)

### Enable Basic Authentication:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());
        
        return http.build();
    }
    
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.builder()
            .username("admin")
            .password("{noop}admin123")
            .roles("ADMIN")
            .build();
        
        return new InMemoryUserDetailsManager(user);
    }
}
```

**Client Configuration with Security:**
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://admin:admin123@discovery-service:8761/eureka/
```

---

## 18. Environment Variables

```bash
# Eureka Server Configuration
EUREKA_HOSTNAME=discovery-service
EUREKA_PORT=8761

# Security (if enabled)
EUREKA_USERNAME=admin
EUREKA_PASSWORD=admin123

# Self-Preservation
ENABLE_SELF_PRESERVATION=true

# Cache Settings
RESPONSE_CACHE_UPDATE_INTERVAL=10000
EVICTION_INTERVAL=15000
```

---

## 19. Testing the Discovery Service

### 1. Check Eureka Dashboard:
```bash
curl http://localhost:8761
```

### 2. Check Health:
```bash
curl http://localhost:8761/actuator/health
```

### 3. Get Registered Services (REST API):
```bash
curl http://localhost:8761/eureka/apps
```

### 4. Get Specific Service:
```bash
curl http://localhost:8761/eureka/apps/AUTH-SERVICE
```

### 5. Check Service Instance:
```bash
curl http://localhost:8761/eureka/apps/AUTH-SERVICE/auth-service:8081
```

---

## 20. Startup Sequence

**Recommended Order:**
1. Start Discovery Service (Eureka Server)
2. Wait for Eureka to be ready (~30 seconds)
3. Start Database Services
4. Start Auth Service
5. Start User Service
6. Start Product Service

**With Docker Compose:**
```bash
# Start Discovery Service first
docker-compose up -d discovery-service

# Wait for health check
sleep 30

# Start other services
docker-compose up -d
```

---

## 21. Benefits for Your ERP System

### 1. Dynamic Service Discovery:
- Services find each other automatically
- No hard-coded URLs or ports
- Easy to add new service instances

### 2. Load Balancing:
- Automatic distribution across multiple instances
- Built-in client-side load balancing
- No need for external load balancer

### 3. Fault Tolerance:
- Automatic failover to healthy instances
- Circuit breaker integration (with Resilience4j)
- Self-healing capabilities

### 4. Scalability:
```bash
# Scale User Service to 3 instances
docker-compose up -d --scale user-service=3

# Eureka automatically:
# 1. Registers all 3 instances
# 2. Distributes requests across them
# 3. Removes failed instances
```

### 5. Zero-Downtime Deployments:
- Deploy new version alongside old
- Gradually shift traffic
- Roll back if issues detected

---

## 22. Best Practices

1. **Always Start Eureka First:** Ensure Discovery Service is running before starting other services

2. **Use Health Checks:** Implement proper health endpoints in all services

3. **Configure Timeouts Appropriately:**
   - Development: Short timeouts for fast feedback
   - Production: Longer timeouts for stability

4. **Monitor Self-Preservation:** Understand when it triggers and why

5. **Use Instance IDs:** Ensure unique instance IDs for multiple instances

6. **Secure in Production:** Enable authentication for Eureka dashboard

7. **High Availability:** Run multiple Eureka servers in production

8. **Network Stability:** Ensure stable network between services and Eureka

---

**Service Status:** Ready for Implementation  
**Last Updated:** March 19, 2026  
**Eureka Version:** Spring Cloud 2023.0.0
