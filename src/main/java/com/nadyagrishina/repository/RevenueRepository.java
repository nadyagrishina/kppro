package com.nadyagrishina.repository;

import com.nadyagrishina.dto.RevenueDto;
import com.nadyagrishina.entity.Revenue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.List;

public interface RevenueRepository extends JpaRepository<Revenue, Revenue.Key> {
    @Query("""
            select new com.nadyagrishina.dto.RevenueDto(c.name, sum(r.amount))
            from Revenue r
            join SalesOrder o on o.id = r.id.orderId
            join Category c on c.id = r.id.categoryId
            where o.status = 'SHIPPED' and o.shippedAt >= ?1 and o.shippedAt < ?2
            group by c.id, c.name order by sum(r.amount) desc, c.name
            """)
    List<RevenueDto> report(OffsetDateTime start, OffsetDateTime end);
}
