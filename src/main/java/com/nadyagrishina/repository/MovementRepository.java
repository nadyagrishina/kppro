package com.nadyagrishina.repository;

import com.nadyagrishina.dto.MovementDto;
import com.nadyagrishina.entity.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovementRepository extends JpaRepository<Movement, Long> {
    record StockRow(String sku, String product, String warehouse, Long quantity, Integer minimum) {}
    record Allocation(Long warehouse, Long quantity) {}

    List<Movement> findByOrderIdAndKind(long orderId, String kind);

    @Query("""
            select coalesce(sum(m.delta), 0L) from Movement m
            where m.productId = ?1 and m.warehouseId = ?2
            """)
    long quantity(long productId, long warehouseId);

    @Query("""
            select new com.nadyagrishina.repository.MovementRepository$Allocation(
                m.warehouseId, sum(m.delta))
            from Movement m where m.productId = ?1
            group by m.warehouseId having sum(m.delta) > 0
            order by sum(m.delta) desc, m.warehouseId
            """)
    List<Allocation> available(long productId);

    @Query("""
            select new com.nadyagrishina.repository.MovementRepository$StockRow(
                p.sku, p.name, w.name, coalesce(sum(m.delta), 0L), p.minimumStock)
            from Product p cross join Warehouse w
            left join Movement m on m.productId = p.id and m.warehouseId = w.id
            group by p.id, p.sku, p.name, p.minimumStock, w.id, w.name
            order by p.sku, w.name
            """)
    List<StockRow> findStock();

    @Query("""
            select new com.nadyagrishina.dto.MovementDto(
                m.id, m.occurredAt, m.kind, p.name, p.sku, w.id, w.name,
                m.delta, m.reason, m.transferId, m.orderId)
            from Movement m
            join Product p on p.id = m.productId
            join Warehouse w on w.id = m.warehouseId
            order by m.occurredAt desc, m.id desc
            """)
    List<MovementDto> history();
}
