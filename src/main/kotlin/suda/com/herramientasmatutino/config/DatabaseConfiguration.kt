package suda.com.herramientasmatutino.config

import org.flywaydb.core.Flyway
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.core.JdbcTemplate
import javax.sql.DataSource

@Configuration
class DatabaseConfiguration {

    @Bean("mainDataSource")
    @Primary
    fun mainDataSource(
        @Value("\${spring.datasource.url}") url: String,
        @Value("\${spring.datasource.username}") username: String,
        @Value("\${spring.datasource.password}") password: String
    ): DataSource = DataSourceBuilder.create()
        .driverClassName("org.postgresql.Driver")
        .url(url)
        .username(username)
        .password(password)
        .build()

    @Bean("mainJdbcTemplate")
    fun mainJdbcTemplate(@Qualifier("mainDataSource") dataSource: DataSource): JdbcTemplate =
        JdbcTemplate(dataSource)

    @Bean("flyway", initMethod = "migrate")
    fun mainFlyway(@Qualifier("mainDataSource") dataSource: DataSource): Flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .baselineOnMigrate(true)
            .load()

    @Bean("clientDataSource")
    fun clientDataSource(
        @Value("\${app.client-datasource.url}") url: String,
        @Value("\${app.client-datasource.username}") username: String,
        @Value("\${app.client-datasource.password}") password: String
    ): DataSource = DataSourceBuilder.create()
        .driverClassName("org.postgresql.Driver")
        .url(url)
        .username(username)
        .password(password)
        .build()

    @Bean("clientJdbcTemplate")
    fun clientJdbcTemplate(@Qualifier("clientDataSource") dataSource: DataSource): JdbcTemplate =
        JdbcTemplate(dataSource)

    @Bean("clientFlyway", initMethod = "migrate")
    fun clientFlyway(@Qualifier("clientDataSource") dataSource: DataSource): Flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/client-migration")
            .baselineOnMigrate(true)
            .load()
}
