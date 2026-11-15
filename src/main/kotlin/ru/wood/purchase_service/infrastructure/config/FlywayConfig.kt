package ru.wood.purchase_service.infrastructure.config

import org.flywaydb.core.Flyway
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.flyway.autoconfigure.FlywayProperties
import org.springframework.boot.r2dbc.autoconfigure.R2dbcProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(FlywayProperties::class, R2dbcProperties::class)
class FlywayConfig {

    @Bean(initMethod = "migrate")
    fun flyway(flywayProps: FlywayProperties, r2dbcProps: R2dbcProperties): Flyway {
        return Flyway.configure()
            .dataSource(r2dbcProps.url!!.replace("r2dbc:", "jdbc:").replace("postgresql://", "postgresql://"),
                r2dbcProps.username, r2dbcProps.password)
            .locations(*flywayProps.locations.toTypedArray())
            .baselineOnMigrate(true)
            .load()
    }
}
