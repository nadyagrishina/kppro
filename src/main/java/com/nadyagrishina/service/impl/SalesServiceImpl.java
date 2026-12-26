package com.nadyagrishina.service.impl;

import com.nadyagrishina.service.SalesService;

import com.nadyagrishina.dto.CustomerDto;
import com.nadyagrishina.dto.OrderDto;
import com.nadyagrishina.dto.OrderItemDto;
import com.nadyagrishina.dto.OrderLineDto;
import com.nadyagrishina.dto.OrderRequest;
import com.nadyagrishina.dto.RevenueDto;
import com.nadyagrishina.entity.*;
import com.nadyagrishina.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;

@Service
public class SalesServiceImpl implements SalesService {
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final OrderItemRepository orderItems;
    private final ProductRepository products;
    private final MovementRepository movements;
    private final RevenueRepository revenues;

    public SalesServiceImpl(CustomerRepository customers, OrderRepository orders,
                        OrderItemRepository orderItems, ProductRepository products,
                        MovementRepository movements, RevenueRepository revenues) {
        this.customers = customers;
        this.orders = orders;
        this.orderItems = orderItems;
        this.products = products;
        this.movements = movements;
        this.revenues = revenues;
    }

    @Override
    public List<CustomerDto> customers() {
        return customers.findByActiveTrueOrderByNameAsc().stream()
                .map(c -> new CustomerDto(c.getId(), c.getName(), c.getEmail())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> orders() {
        var allOrders = orders.findAllByOrderByIdDesc();
        Map<Long, List<OrderLineDto>> lines = new HashMap<>();
        for (var row : orderItems.findOrderLines()) {
            lines.computeIfAbsent(row.orderId(), key -> new ArrayList<>())
                    .add(new OrderLineDto(row.name(), row.quantity(), row.price()));
        }

        List<OrderDto> result = new ArrayList<>();
        for (var order : allOrders) {
            var items = lines.getOrDefault(order.getId(), List.of());
            var total = items.stream().map(i -> i.price().multiply(BigDecimal.valueOf(i.quantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.add(new OrderDto(order.getId(), order.getCustomer().getName(), order.getCreatedAt(), order.getStatus(), total, items));
        }
        return result;
    }

    @Override
    @Transactional
    public void save(CustomerDto c) {
        if (c.name() == null || c.name().isBlank() || c.name().length() > 150 ||
                c.email() == null || c.email().length() > 254 ||
                !c.email().strip().matches("[^@\\s]+@[^@\\s]+[.][^@\\s]+")) {
            throw new IllegalArgumentException("Zkontrolujte jméno a e-mail.");
        }

        var customer = c.id() == null ? new Customer() : customers.findById(c.id())
                .orElseThrow(() -> new IllegalArgumentException("Zákazník neexistuje."));
        customer.setName(c.name().strip());
        customer.setEmail(c.email().strip().toLowerCase(Locale.ROOT));
        customers.saveAndFlush(customer);
    }

    @Override
    @Transactional
    public long accept(OrderRequest request) {
        var customer = customers.findByIdAndActiveTrue(request.customerId())
                .orElseThrow(() -> new IllegalArgumentException("Vyberte zákazníka."));

        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Přidejte alespoň jeden produkt.");
        }

        // Produkty zamykáme podle ID, aby souběžné objednávky používaly stejné pořadí.
        Map<Long, OrderItemDto> items = new TreeMap<>();
        for (OrderItemDto item : request.items()) {
            if (item == null || item.quantity() <= 0 || items.put(item.productId(), item) != null) {
                throw new IllegalArgumentException("Každý produkt zadejte jednou s kladným množstvím.");
            }
        }

        var order = new Order();
        order.setCustomer(customer);
        orders.save(order);
        for (OrderItemDto item : items.values()) {
            var product = lockProduct(item.productId());
            var line = new OrderItem();
            line.setId(new OrderItem.Key(order.getId(), product.getId()));
            line.setQuantity(item.quantity());
            line.setUnitPrice(product.getSalePrice());
            orderItems.save(line);

            BigDecimal amount = line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
            splitRevenue(order.getId(), product, amount);
            issue(order.getId(), item);
        }
        return order.getId();
    }

    private Product lockProduct(long id) {
        return products.lockById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produkt neexistuje."));
    }

    private void issue(long orderId, OrderItemDto item) {
        int remaining = item.quantity();
        for (var stock : movements.available(item.productId())) {
            int count = (int) Math.min(remaining, stock.quantity());
            var sale = new Movement(item.productId(), stock.warehouse(), "SALE", -count,
                    "Přijetí objednávky");
            sale.setOrderId(orderId);
            movements.save(sale);
            remaining -= count;
            if (remaining == 0) {
                return;
            }
        }
        throw new IllegalArgumentException(
                "Nedostatek zásob u produktu č. " + item.productId() + ". Chybí " + remaining + " ks.");
    }

    private void splitRevenue(long order, Product product, BigDecimal amount) {
        List<Long> categories = product.getCategories().stream().map(c -> c.getId()).sorted().toList();
        if (categories.isEmpty()) {
            throw new IllegalArgumentException("Doplňte kategorii produktu.");
        }

        BigDecimal share = amount.divide(BigDecimal.valueOf(categories.size()), 2, RoundingMode.DOWN);
        BigDecimal remainder = amount.subtract(share.multiply(BigDecimal.valueOf(categories.size())));
        for (int i = 0; i < categories.size(); i++) {
            var revenue = new Revenue();
            revenue.setId(new Revenue.Key(order, product.getId(), categories.get(i)));
            revenue.setAmount(i == 0 ? share.add(remainder) : share);
            revenues.save(revenue);
        }
    }

    @Override
    @Transactional
    public void change(long id, String next) {
        var order = orders.lockById(id)
                .orElseThrow(() -> new IllegalArgumentException("Objednávka neexistuje."));

        boolean allowed = switch (order.getStatus()) {
            case "ACCEPTED" -> next.equals("PAID") || next.equals("CANCELLED");
            case "PAID" -> next.equals("SHIPPED") || next.equals("CANCELLED");
            default -> false;
        };

        if (!allowed) {
            throw new IllegalArgumentException("Tato změna stavu není možná.");
        }

        if (next.equals("CANCELLED")) {
            for (long product : orderItems.findProductIds(id)) {
                lockProduct(product);
            }
            for (var sale : movements.findByOrderIdAndKind(id, "SALE")) {
                var reversal = new Movement(sale.getProductId(), sale.getWarehouseId(), "CANCELLATION",
                        -sale.getDelta(), "Storno objednávky");
                reversal.setOrderId(id);
                movements.save(reversal);
            }
        }

        order.setStatus(next);
        if (next.equals("SHIPPED")) {
            order.setShippedAt(OffsetDateTime.now());
        }
    }

    @Override
    public List<RevenueDto> report(YearMonth month) {
        var start = month.atDay(1).atStartOfDay(ZoneId.of("Europe/Prague"));
        return revenues.report(start.toOffsetDateTime(), start.plusMonths(1).toOffsetDateTime());
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto findCustomerById(long id) {
        var c = customers.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Zákazník neexistuje."));
        return new CustomerDto(c.getId(), c.getName(), c.getEmail());
    }
}
