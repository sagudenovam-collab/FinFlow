package pet.proect.finflow;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import pet.proect.finflow.config.JwtProperties;

@EnableScheduling
@SpringBootApplication
public class FinflowApplication {
    @Bean
    CommandLineRunner checkJwtSecret(JwtProperties jwtProperties) {
        return args -> System.out.println("JWT secret length: " + jwtProperties.getSecret().length());
    }

	public static void main(String[] args) {
		SpringApplication.run(FinflowApplication.class, args);
	}

}
