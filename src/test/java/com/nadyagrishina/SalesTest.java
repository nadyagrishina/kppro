package com.nadyagrishina;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.YearMonth;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sales;MODE=PostgreSQL",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:db/migration/V1__schema.sql",
        "spring.sql.init.data-locations=classpath:db/migration/V2__demo.sql,classpath:db/migration/V3__sales.sql"
})
class SalesTest {
    @Test
    void customerEmailIsUnique(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String customer = """
                {"name":"Test","email":"TEST@example.test"}
                """;
        mvc.perform(post("/api/customers").contentType("application/json").content(customer))
                .andExpect(status().isOk());
        mvc.perform(post("/api/customers").contentType("application/json").content(customer.toLowerCase()))
                .andExpect(status().isConflict());
    }

    @Test
    void orderLifecycle(@Autowired WebApplicationContext context, @Autowired JdbcTemplate db) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        var month = YearMonth.now(ZoneId.of("Europe/Prague")).toString();
        String order = """
                {"customerId":1,"items":[{"productId":1,"quantity":14},{"productId":2,"quantity":1}]}
                """;
        mvc.perform(post("/api/orders").contentType("application/json")
                .content(order.replace("quantity\":1}", "quantity\":5}")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/movements")).andExpect(jsonPath("$.length()").value(4));

        String id = mvc.perform(post("/api/orders").contentType("application/json").content(order))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        mvc.perform(get("/api/stock")).andExpect(jsonPath("$[0].total").value(4));
        mvc.perform(post("/api/orders/" + id + "/PAID")).andExpect(status().isOk());
        mvc.perform(post("/api/orders/" + id + "/CANCELLED")).andExpect(status().isOk());
        mvc.perform(post("/api/orders/" + id + "/CANCELLED")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/stock")).andExpect(jsonPath("$[0].warehouses['Hradec Králové']").value(12))
                .andExpect(jsonPath("$[0].warehouses['Třebechovice']").value(6))
                .andExpect(jsonPath("$[1].total").value(4));

        id = mvc.perform(post("/api/orders").contentType("application/json").content(order))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        mvc.perform(post("/api/orders/" + id + "/PAID")).andExpect(status().isOk());
        mvc.perform(get("/api/report").param("month", month)).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(post("/api/orders/" + id + "/SHIPPED")).andExpect(status().isOk());
        mvc.perform(post("/api/orders/" + id + "/CANCELLED")).andExpect(status().isBadRequest());
        db.update("UPDATE products SET sale_price=1");
        db.update("DELETE FROM product_categories WHERE category_id=2");
        mvc.perform(get("/api/orders")).andExpect(jsonPath("$[0].total").value(2685.0));
        mvc.perform(get("/api/report").param("month", month))
                .andExpect(jsonPath("$[0].amount").value(1642.0))
                .andExpect(jsonPath("$[1].amount").value(1043.0));
    }
}
