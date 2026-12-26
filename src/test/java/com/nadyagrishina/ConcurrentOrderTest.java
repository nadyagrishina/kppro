package com.nadyagrishina;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:concurrent;MODE=PostgreSQL",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:db/migration/V1__schema.sql",
        "spring.sql.init.data-locations=classpath:db/migration/V2__demo.sql,classpath:db/migration/V3__sales.sql"
})
class ConcurrentOrderTest {
    @Test
    void lastFourTrainsCanOnlyBeSoldOnce(@Autowired WebApplicationContext context) throws Exception {
        verifyConcurrentOrders(context);
    }

    static void verifyConcurrentOrders(WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        var barrier = new CyclicBarrier(2);
        Callable<Integer> buy = () -> {
            barrier.await(5, TimeUnit.SECONDS);
            return mvc.perform(post("/api/orders").contentType("application/json").content("""
                    {"customerId":1,"items":[{"productId":2,"quantity":4}]}
                    """)).andReturn().getResponse().getStatus();
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(buy);
            var second = pool.submit(buy);
            var statuses = List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
            assertEquals(List.of(200, 400), statuses.stream().sorted().toList());
        }
        mvc.perform(get("/api/orders")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/stock")).andExpect(jsonPath("$[1].total").value(0));
    }
}
