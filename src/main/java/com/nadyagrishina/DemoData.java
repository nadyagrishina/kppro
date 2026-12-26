package com.nadyagrishina;

import com.nadyagrishina.dto.CategoryDto;
import com.nadyagrishina.dto.CustomerDto;
import com.nadyagrishina.dto.MovementRequest;
import com.nadyagrishina.dto.OrderItemDto;
import com.nadyagrishina.dto.OrderRequest;
import com.nadyagrishina.dto.ProductDto;
import com.nadyagrishina.service.*;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@ConditionalOnProperty(name = "demo.enabled", havingValue = "true")
public class DemoData implements ApplicationRunner {
    private final SalesService sales;
    private final CatalogService catalog;
    private final WarehouseService inventory;

    public DemoData(SalesService sales, CatalogService catalog, WarehouseService inventory) {
        this.sales = sales;
        this.catalog = catalog;
        this.inventory = inventory;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (!sales.orders().isEmpty() || catalog.products().size() != 2 || sales.customers().size() != 1) {
            return;
        }
        sales.save(new CustomerDto(null, "Klub Sluníčko", "klub@example.test"));
        sales.save(new CustomerDto(null, "Hernička Dub", "dub@example.test"));
        sales.save(new CustomerDto(null, "Školka Sedmikráska", "skolka@example.test"));
        sales.save(new CustomerDto(null, "Dětský koutek Luna", "luna@example.test"));

        catalog.saveCategory(new CategoryDto(null, "Puzzle"));
        catalog.saveCategory(new CategoryDto(null, "Zvířátka"));
        catalog.saveCategory(new CategoryDto(null, "Stavebnice"));
        catalog.saveCategory(new CategoryDto(null, "Vozidla"));
        add("KOS-01", "Barevné kostky", "Stavebnice", 280, 490, 24);
        add("AUT-02", "Modré autíčko", "Vozidla", 125, 219, 12);
        add("MOS-01", "Dřevěný most", "Stavebnice", 180, 329, 4);
        add("BUS-01", "Školní autobus", "Vozidla", 350, 620, 8);
        add("PUZ-01", "Puzzle Lesní svět", "Puzzle", 145, 279, 16);
        add("PUZ-02", "Mapa Česka", "Puzzle", 320, 569, 8);
        add("LIS-01", "Liška na kolečkách", "Zvířátka", 155, 289, 10);
        add("MED-01", "Houpací medvídek", "Zvířátka", 480, 849, 5);

        long first = order("dub@example.test", item("AUT-02", 3), item("BUS-01", 2));
        sales.change(first, "PAID");
        sales.change(first, "SHIPPED");

        long second = order("skolka@example.test", item("KOS-01", 4), item("PUZ-01", 2));
        sales.change(second, "PAID");
        sales.change(second, "SHIPPED");

        long cancelled = order("luna@example.test", item("MED-01", 1));
        sales.change(cancelled, "CANCELLED");

        long paid = order("klub@example.test", item("PUZ-02", 3), item("LIS-01", 1));
        sales.change(paid, "PAID");

        order("dub@example.test", item("MOS-01", 1), item("KOS-01", 2));
        order("demo@example.test", item("AUT-02", 2));
    }

    private long order(String email, OrderItemDto... items) {
        var customer = sales.customers().stream()
                .filter(c -> c.email().equals(email))
                .findFirst().orElseThrow();
        return sales.accept(new OrderRequest(customer.id(), List.of(items)));
    }

    private OrderItemDto item(String sku, int quantity) {
        return new OrderItemDto(productId(sku), quantity);
    }

    private long productId(String sku) {
        return catalog.products().stream()
                .filter(p -> p.sku().equals(sku))
                .findFirst().orElseThrow().id();
    }

    private void add(String sku, String name, String category, int cost, int price, int count) {
        var ids = catalog.categories().stream().filter(c -> c.name().equals(category)
                || c.name().equals("Dřevěné hračky") || (price <= 500 && c.name().equals("Dárky do 500 Kč")))
                .map(CategoryDto::id).toList();
        catalog.saveProduct(new ProductDto(null, sku, name, "", BigDecimal.valueOf(cost),
                BigDecimal.valueOf(price), 6, ids));
        long id = productId(sku);
        inventory.record(new MovementRequest(MovementRequest.Kind.RECEIPT, id,
                inventory.warehouses().getFirst().id(), null, count, "Ukázkový příjem"));
    }
}
