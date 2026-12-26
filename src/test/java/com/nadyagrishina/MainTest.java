package com.nadyagrishina;

import com.nadyagrishina.dto.OrderDto;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    @Transactional
    void demoCanRestart(@Autowired com.nadyagrishina.service.SalesService sales,
                        @Autowired com.nadyagrishina.service.CatalogService catalog,
                        @Autowired com.nadyagrishina.service.WarehouseService inventory) {
        var demo = new DemoData(sales, catalog, inventory);
        demo.run(null);
        demo.run(null);
        assertEquals(10, catalog.products().size());
        assertEquals(6, catalog.categories().size());
        assertEquals(5, sales.customers().size());
        assertEquals(6, sales.orders().size());
        assertEquals(Set.of("ACCEPTED", "PAID", "SHIPPED", "CANCELLED"),
                sales.orders().stream().map(OrderDto::status).collect(Collectors.toSet()));
    }

    @Test
    void homePageAndStockApi(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(get("/")).andExpect(view().name("index"));
        String html = mvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(UTF_8);
        assertTrue(html.contains("Přehled zásob"));
        assertTrue(html.contains("Dřevěná káča"));
        for (String page : new String[]{"products", "categories", "warehouses", "movements",
                "customers", "orders", "report"}) {
            mvc.perform(get("/" + page)).andExpect(status().isOk()).andExpect(view().name(page));
        }
        for (String page : java.util.List.of("products", "categories", "customers", "warehouses", "orders")) {
            mvc.perform(get("/" + page + "/create")).andExpect(status().isOk());
        }
        for (String kind : java.util.List.of("TRANSFER", "RECEIPT", "ADJUSTMENT")) {
            mvc.perform(get("/movements/create").param("kind", kind)).andExpect(status().isOk());
        }
        String edit = mvc.perform(get("/products/1/edit")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(UTF_8);
        assertTrue(edit.contains("value=\"KAC-01\""));
        assertTrue(edit.contains("checked=\"checked\""));
        mvc.perform(get("/api/stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].total").value(18))
                .andExpect(jsonPath("$[0].toOrder").value(0))
                .andExpect(jsonPath("$[1].total").value(4))
                .andExpect(jsonPath("$[1].toOrder").value(1));
    }

    @Test
    @Transactional
    void editCatalog(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(post("/api/categories").contentType("application/json")
                .content("""
                        {"name":"Novinky"}
                        """)).andExpect(status().isOk());
        mvc.perform(get("/api/categories")).andExpect(jsonPath("$.length()").value(3));
        String product = """
                {"sku":"ABC","name":"Kostky","salePrice":20,"purchasePrice":10,
                 "minimumStock":3,"categoryIds":[1,2]}
                """;
        mvc.perform(post("/api/products").contentType("application/json").content(product))
                .andExpect(status().isOk());
        mvc.perform(get("/api/products")).andExpect(jsonPath("$[0].categoryIds.length()").value(2));
        mvc.perform(get("/api/stock")).andExpect(jsonPath("$[0].toOrder").value(3));
        mvc.perform(post("/api/products").contentType("application/json")
                .content(product.replace("ABC", "KAC-01").replace("{", "{\"id\":1,").replace("[1,2]", "[2]")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/products")).andExpect(jsonPath("$[1].name").value("Kostky"))
                .andExpect(jsonPath("$[1].categoryIds.length()").value(1));
        mvc.perform(post("/api/products").contentType("application/json").content(product.replace(":20", ":-1")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/products").contentType("application/json").content(product))
                .andExpect(status().isConflict());
    }

    @Test
    @Transactional
    void warehouseOperations(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(post("/api/warehouses").contentType("application/json")
                .content("""
                        {"name":"Praha","description":"Nový sklad"}
                        """)).andExpect(status().isOk());
        mvc.perform(get("/api/warehouses")).andExpect(jsonPath("$.length()").value(3));
        String transfer = """
                {"kind":"TRANSFER","productId":1,"warehouseId":1,"destinationId":2,
                 "quantity":5,"reason":"Doplnění"}
                """;
        mvc.perform(post("/api/movements").contentType("application/json").content(transfer))
                .andExpect(status().isOk());
        mvc.perform(get("/api/stock"))
                .andExpect(jsonPath("$[0].warehouses['Hradec Králové']").value(7))
                .andExpect(jsonPath("$[0].warehouses['Třebechovice']").value(11))
                .andExpect(jsonPath("$[0].total").value(18));
        for (String invalid : new String[]{transfer.replace(":5", ":8"), transfer.replace(":5", ":1.5"),
                transfer.replace("Id\":2", "Id\":1"), transfer.replace(":5", ":0")}) {
            mvc.perform(post("/api/movements").contentType("application/json").content(invalid))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(get("/api/movements")).andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[?(@.kind == 'TRANSFER')].transferId").isNotEmpty());
        mvc.perform(post("/api/movements").contentType("application/json").content("""
                {"kind":"RECEIPT","productId":1,"warehouseId":2,"quantity":3,"reason":"Dodávka"}
                """)).andExpect(status().isOk());
        mvc.perform(get("/api/stock")).andExpect(jsonPath("$[0].total").value(21));
        mvc.perform(post("/api/movements").contentType("application/json").content("""
                {"kind":"ADJUSTMENT","productId":1,"warehouseId":1,"quantity":0,"reason":"Inventura"}
                """)).andExpect(status().isOk());
        mvc.perform(get("/api/stock")).andExpect(jsonPath("$[0].total").value(14));
    }

    @Test
    void rejectOversizedOrder(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(post("/orders").param("customerId", "1")
                        .param("productId", "2").param("quantity", "5"))
                .andExpect(redirectedUrl("/orders")).andExpect(flash().attributeCount(1));
        mvc.perform(get("/api/orders")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/stock")).andExpect(jsonPath("$[1].total").value(4));
    }

    @Test
    @Transactional
    void thymeleafOrders(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        var result = mvc.perform(post("/orders").param("customerId", "1")
                        .param("productId", "1", "2").param("quantity", "14", "1"))
                .andExpect(redirectedUrl("/orders"));
        org.junit.jupiter.api.Assertions.assertTrue(result.andReturn().getFlashMap().isEmpty());

        var sales = context.getBean(com.nadyagrishina.service.SalesService.class);
        long id = sales.orders().getFirst().id();
        String url = "/orders/" + id;
        String html = mvc.perform(get("/orders")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(UTF_8);
        assertTrue(html.contains(url + "/PAID"));
        assertTrue(html.contains("Dřevěný vláček"));
        mvc.perform(post(url + "/PAID")).andExpect(redirectedUrl("/orders"));
        mvc.perform(post(url + "/SHIPPED")).andExpect(redirectedUrl("/orders"));
        String report = mvc.perform(get("/report")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(UTF_8);
        assertTrue(report.contains("Dárky do 500 Kč"));
        assertTrue(report.contains("61,2 %"));
    }

    @Test
    @Transactional
    void thymeleafForms(@Autowired WebApplicationContext context) throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(post("/products").param("id", "").param("name", "Kostky")
                        .param("sku", "TEST-01").param("description", "Dřevo")
                        .param("minimumStock", "1").param("purchasePrice", "90.20")
                        .param("salePrice", "150").param("categoryIds", "1", "2"))
                .andExpect(redirectedUrl("/products")).andExpect(flash().attributeCount(0));
        mvc.perform(post("/categories").param("id", "").param("name", "Hry"))
                .andExpect(redirectedUrl("/categories")).andExpect(flash().attributeCount(0));
        mvc.perform(post("/categories").param("id", "1").param("name", "Hračky pro děti"))
                .andExpect(redirectedUrl("/categories")).andExpect(flash().attributeCount(0));
        mvc.perform(get("/categories"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Hračky pro děti")));
        mvc.perform(post("/warehouses").param("id", "").param("name", "Nový sklad")
                        .param("description", "Test"))
                .andExpect(redirectedUrl("/warehouses")).andExpect(flash().attributeCount(0));
        mvc.perform(post("/customers").param("id", "").param("name", "Anna")
                        .param("email", "anna@example.test"))
                .andExpect(redirectedUrl("/customers")).andExpect(flash().attributeCount(0));
        mvc.perform(post("/movements").param("kind", "TRANSFER").param("productId", "1")
                        .param("warehouseId", "1").param("destinationId", "2")
                        .param("quantity", "1").param("reason", "Test"))
                .andExpect(redirectedUrl("/movements")).andExpect(flash().attributeCount(0));
        mvc.perform(get("/movements")).andExpect(status().isOk());
        mvc.perform(get("/products")).andExpect(content().string(org.hamcrest.Matchers.containsString("TEST-01")));
    }
}
