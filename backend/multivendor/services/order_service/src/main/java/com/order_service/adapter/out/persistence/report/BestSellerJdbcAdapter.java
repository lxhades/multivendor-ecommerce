package com.order_service.adapter.out.persistence.report;

import com.order_service.application.report.port.BestSellerQueryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public class BestSellerJdbcAdapter implements BestSellerQueryPort {
    // Không tính đơn đã hủy, đang chờ giữ hàng hoặc chờ thanh toán.
    private static final String SQL = """
            SELECT i.product_id, SUM(i.quantity) AS sold
            FROM orders o JOIN order_items i ON i.order_id = o.id
            WHERE o.created_at >= ? AND o.order_status IN ('CONFIRMED','PROCESSING','SHIPPED','DELIVERED')
            GROUP BY i.product_id
            ORDER BY sold DESC, i.product_id
            LIMIT ?
            """;

    private final JdbcTemplate jdbc;

    public BestSellerJdbcAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<BestSeller> topSince(Instant since, int limit) {
        return jdbc.query(SQL, (row, index) -> new BestSeller(row.getObject("product_id", UUID.class), row.getLong("sold")),
                Timestamp.from(since), limit);
    }
}
