package com.nadyagrishina.repository;

import com.nadyagrishina.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, OrderItem.Key> {
    record OrderLine(Long orderId, String name, Integer quantity, BigDecimal price) {}

    @Query("""
            select new com.nadyagrishina.repository.OrderItemRepository$OrderLine(
                i.id.orderId, p.name, i.quantity, i.unitPrice)
            from OrderItem i join Product p on p.id = i.id.productId
            order by i.id.orderId, p.id
            """)
    List<OrderLine> findOrderLines();

    @Query("""
            select i.id.productId from OrderItem i
            where i.id.orderId = ?1 order by i.id.productId
            """)
    List<Long> findProductIds(long orderId);
}
