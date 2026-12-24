package com.nadyagrishina.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class StockRepository {
    private final JdbcTemplate db;

    public StockRepository(JdbcTemplate db) {
        this.db = db;
    }

    public record Row(String sku, String product, String warehouse, long quantity, int minimum) {}

    public List<Row> findStock() {
        return db.query("""
                SELECT p.sku, p.name, w.name, COALESCE(s.quantity, 0), p.minimum_stock
                FROM products p CROSS JOIN warehouses w
                LEFT JOIN stock s ON s.product_id = p.id AND s.warehouse_id = w.id
                ORDER BY p.sku, w.name
                """, (rs, i) -> new Row(rs.getString(1), rs.getString(2), rs.getString(3),
                                        rs.getLong(4), rs.getInt(5)));
    }
}
