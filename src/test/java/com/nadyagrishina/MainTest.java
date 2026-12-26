package com.nadyagrishina;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:inventory;MODE=PostgreSQL",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:db/migration/V1__schema.sql",
        "spring.sql.init.data-locations=classpath:db/migration/V2__demo.sql,classpath:db/migration/V3__sales.sql"
})
class MainTest {
    @Test
    void homePageAndStockApi(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(get("/")).andExpect(forwardedUrl("index.html"));
        String html = mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(UTF_8);
        assertTrue(html.contains("Přehled zásob"));
        mvc.perform(get("/api/stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].total").value(18))
                .andExpect(jsonPath("$[0].toOrder").value(0))
                .andExpect(jsonPath("$[1].total").value(4))
                .andExpect(jsonPath("$[1].toOrder").value(1));
    }
}
