package com.order_service.adapter.out.persistence.report;

import com.order_service.application.settlement.dto.PageResult;
import com.order_service.application.settlement.dto.PeriodSummary;
import com.order_service.application.settlement.dto.SettlementItemView;
import com.order_service.application.settlement.dto.SettlementQuery;
import com.order_service.application.settlement.dto.SettlementView;
import com.order_service.application.settlement.port.SettlementQueryPort;
import com.order_service.application.settlement.port.SettlementSourcePort;
import com.order_service.domain.model.enums.SettlementStatus;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Đọc bảng quyết toán và đơn chưa quyết toán bằng SQL, không tải aggregate. */
@Repository
@Transactional(readOnly = true)
public class SettlementJdbcAdapter implements SettlementQueryPort, SettlementSourcePort {

    private static final String SETTLEMENT_COLUMNS = """
            id, shop_id, period, order_count, gross_amount, commission_bps, commission_amount, net_amount,
            status, seller_id, shop_name, bank_name, bank_account_number, bank_account_name, hold_reason,
            reviewed_by, reviewed_at, transfer_reference, paid_by, paid_at, created_at, updated_at
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public SettlementJdbcAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ---------- SettlementSourcePort ----------

    @Override
    public List<UUID> shopsWithUnsettledOrders(Instant until) {
        return jdbc.query("""
                SELECT DISTINCT o.shop_id FROM orders o
                WHERE o.order_status = 'DELIVERED' AND o.updated_at < :until
                  AND NOT EXISTS (SELECT 1 FROM settlement_items i WHERE i.order_id = o.id)
                """, new MapSqlParameterSource("until", Timestamp.from(until)),
                (rs, n) -> rs.getObject("shop_id", UUID.class));
    }

    @Override
    public List<DeliveredOrder> unsettledOrders(UUID shopId, Instant until) {
        return jdbc.query("""
                SELECT o.id, o.subtotal, o.updated_at FROM orders o
                WHERE o.shop_id = :shopId AND o.order_status = 'DELIVERED' AND o.updated_at < :until
                  AND NOT EXISTS (SELECT 1 FROM settlement_items i WHERE i.order_id = o.id)
                ORDER BY o.updated_at, o.id
                """, new MapSqlParameterSource("shopId", shopId).addValue("until", Timestamp.from(until)),
                (rs, n) -> new DeliveredOrder(rs.getObject("id", UUID.class), rs.getLong("subtotal"),
                        rs.getTimestamp("updated_at").toInstant()));
    }

    // ---------- SettlementQueryPort ----------

    @Override
    public PageResult<SettlementView> list(SettlementQuery q) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (q.period() != null) {
            where.append(" AND period = :period");
            params.addValue("period", q.period());
        }
        if (q.year() != null) {
            where.append(" AND period LIKE :year");
            params.addValue("year", q.year() + "-%");
        }
        if (q.status() != null) {
            where.append(" AND status = :status");
            params.addValue("status", q.status().name());
        }
        if (q.shopId() != null) {
            where.append(" AND shop_id = :shopId");
            params.addValue("shopId", q.shopId());
        }
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM monthly_settlements" + where, params, Long.class);
        params.addValue("limit", q.size()).addValue("offset", (long) q.page() * q.size());
        List<SettlementView> rows = jdbc.query(
                "SELECT " + SETTLEMENT_COLUMNS + " FROM monthly_settlements" + where
                        + " ORDER BY period DESC, net_amount DESC, id LIMIT :limit OFFSET :offset",
                params, SettlementJdbcAdapter::mapSettlement);
        return new PageResult<>(rows, total == null ? 0 : total, q.page(), q.size());
    }

    @Override
    public Optional<SettlementView> find(UUID settlementId) {
        return jdbc.query("SELECT " + SETTLEMENT_COLUMNS + " FROM monthly_settlements WHERE id = :id",
                new MapSqlParameterSource("id", settlementId), SettlementJdbcAdapter::mapSettlement)
                .stream().findFirst();
    }

    @Override
    public PageResult<SettlementItemView> items(UUID settlementId, int page, int size) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", settlementId);
        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM settlement_items WHERE settlement_id = :id", params, Long.class);
        params.addValue("limit", size).addValue("offset", (long) page * size);
        List<SettlementItemView> rows = jdbc.query("""
                SELECT order_id, amount, delivered_at FROM settlement_items
                WHERE settlement_id = :id ORDER BY delivered_at, order_id LIMIT :limit OFFSET :offset
                """, params, (rs, n) -> new SettlementItemView(rs.getObject("order_id", UUID.class),
                rs.getLong("amount"), rs.getTimestamp("delivered_at").toInstant()));
        return new PageResult<>(rows, total == null ? 0 : total, page, size);
    }

    @Override
    public PeriodSummary summary(String period) {
        MapSqlParameterSource params = new MapSqlParameterSource("period", period);
        Map<SettlementStatus, Long> byStatus = new EnumMap<>(SettlementStatus.class);
        for (SettlementStatus s : SettlementStatus.values()) {
            byStatus.put(s, 0L);
        }
        long[] totals = new long[6];
        jdbc.query("""
                SELECT status, COUNT(*) AS cnt, SUM(order_count) AS orders, SUM(gross_amount) AS gross,
                       SUM(commission_amount) AS commission, SUM(net_amount) AS net
                FROM monthly_settlements WHERE period = :period GROUP BY status
                """, params, (ResultSet rs) -> {
            SettlementStatus status = SettlementStatus.valueOf(rs.getString("status"));
            long count = rs.getLong("cnt");
            byStatus.put(status, count);
            totals[0] += count;
            totals[1] += rs.getLong("orders");
            totals[2] += rs.getLong("gross");
            totals[3] += rs.getLong("commission");
            totals[4] += rs.getLong("net");
            if (status == SettlementStatus.PAID) {
                totals[5] += rs.getLong("net");
            }
        });
        return new PeriodSummary(period, totals[0], totals[1], totals[2], totals[3], totals[4], totals[5], byStatus);
    }

    private static SettlementView mapSettlement(ResultSet rs, int row) throws SQLException {
        return new SettlementView(
                rs.getObject("id", UUID.class), rs.getObject("shop_id", UUID.class), rs.getString("period"),
                rs.getInt("order_count"), rs.getLong("gross_amount"), rs.getInt("commission_bps"),
                rs.getLong("commission_amount"), rs.getLong("net_amount"),
                SettlementStatus.valueOf(rs.getString("status")),
                rs.getObject("seller_id", UUID.class), rs.getString("shop_name"), rs.getString("bank_name"),
                rs.getString("bank_account_number"), rs.getString("bank_account_name"), rs.getString("hold_reason"),
                rs.getObject("reviewed_by", UUID.class), instant(rs, "reviewed_at"),
                rs.getString("transfer_reference"), rs.getObject("paid_by", UUID.class), instant(rs, "paid_at"),
                instant(rs, "created_at"), instant(rs, "updated_at"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp t = rs.getTimestamp(column);
        return t == null ? null : t.toInstant();
    }
}
