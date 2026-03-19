package vn.derp.discoveryerpservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class DiscoveryErpServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryErpServiceApplication.class, args);
    }

}
