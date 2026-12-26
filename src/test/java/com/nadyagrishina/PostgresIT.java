package com.nadyagrishina;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:tc:postgresql:17-alpine:///kppro",
        "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver",
        "spring.datasource.username=",
        "spring.datasource.password=",
        "spring.flyway.enabled=true",
        "spring.sql.init.mode=never",
        "demo.enabled=false"
})
class PostgresIT {
    @Test
    void migrationsAndConcurrentOrders(@Autowired JdbcTemplate db,
                                       @Autowired Flyway flyway,
                                       @Autowired WebApplicationContext context) throws Exception {
        assertEquals("PostgreSQL", db.execute((org.springframework.jdbc.core.ConnectionCallback<String>)
                connection -> connection.getMetaData().getDatabaseProductName()));
        assertEquals(List.of("1", "2", "3"), db.queryForList("""
                SELECT version FROM flyway_schema_history
                WHERE success AND version IS NOT NULL ORDER BY installed_rank
                """, String.class));
        flyway.validate();
        assertEquals(0, flyway.migrate().migrationsExecuted);
        assertEquals(4L, db.queryForObject("SELECT SUM(quantity) FROM stock WHERE product_id=2", Long.class));

        ConcurrentOrderTest.verifyConcurrentOrders(context);
        assertEquals(4L, db.queryForObject("""
                SELECT -SUM(delta) FROM stock_movements WHERE kind='SALE' AND product_id=2
                """, Long.class));
    }
}
