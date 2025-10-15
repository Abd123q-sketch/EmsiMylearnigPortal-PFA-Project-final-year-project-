package ma.bankatiii.emsimylearning;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class EmsiMylearningApplication {

    private static final Logger logger = LoggerFactory.getLogger(EmsiMylearningApplication.class);

    public static void main(String[] args) {
        try {
            SpringApplication.run(EmsiMylearningApplication.class, args);
            logger.info("Application démarrée avec succès!");
        } catch (Exception e) {
            logger.error("Erreur lors du démarrage de l'application", e);
            throw e;
        }
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOriginPatterns("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .maxAge(3600);
            }
        };
    }
}
