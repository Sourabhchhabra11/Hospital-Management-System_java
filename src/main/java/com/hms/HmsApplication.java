package com.hms;
import com.hms.config.EnvironmentConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(exclude = org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration.class)
public class HmsApplication {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(HmsApplication.class);
        application.addInitializers(new EnvironmentConfig());
        application.run(args);
    }
}
