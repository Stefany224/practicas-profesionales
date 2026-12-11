package cl.ipss.practicas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.mongo.MongoClientSettingsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class MongoConfig {

    @Bean
    public MongoClientSettingsBuilderCustomizer ajustesMongo(
            @Value("${app.mongodb.connect-timeout-ms}") int connectTimeout,
            @Value("${app.mongodb.server-selection-timeout-ms}") int serverSelectionTimeout,
            @Value("${app.mongodb.max-pool-size}") int maxPoolSize) {
        return builder -> builder
                .applyToSocketSettings(socket -> socket.connectTimeout(connectTimeout, TimeUnit.MILLISECONDS))
                .applyToClusterSettings(cluster -> cluster.serverSelectionTimeout(serverSelectionTimeout, TimeUnit.MILLISECONDS))
                .applyToConnectionPoolSettings(pool -> pool.maxSize(maxPoolSize));
    }
}
