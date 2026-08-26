package com.sajhanews.api;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class NewsBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(NewsBackendApplication.class, args);
    }

    @Bean
    CommandLineRunner ensureSchemaUpdates(JdbcTemplate jdbcTemplate) {
        return args -> {
            jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS gallery_photos (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  gallery_id INT NOT NULL,
                  image_url VARCHAR(255) NOT NULL,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  FOREIGN KEY (gallery_id) REFERENCES gallery(id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """);
            jdbcTemplate.execute("ALTER TABLE settings ADD COLUMN IF NOT EXISTS logo_size INT DEFAULT 110");
        };
    }
}
