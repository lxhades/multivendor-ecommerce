package com.order_service.adapter.out.persistence.report;

import com.order_service.application.settlement.dto.CommissionRateView;
import com.order_service.application.settlement.port.CommissionRatePort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Repository
public class CommissionRateJdbcAdapter implements CommissionRatePort {

    private final NamedParameterJdbcTemplate jdbc;

    public CommissionRateJdbcAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(readOnly = true)
    public CommissionRateView current() {
        return jdbc.queryForObject(
                "SELECT commission_bps, updated_by, updated_at FROM settlement_settings WHERE id = 1",
                new MapSqlParameterSource(), (rs, n) -> new CommissionRateView(
                        rs.getInt("commission_bps"), rs.getObject("updated_by", UUID.class),
                        rs.getTimestamp("updated_at").toInstant()));
    }

    @Override
    @Transactional
    public void update(int commissionBps, UUID adminId, Instant now) {
        jdbc.update("""
                UPDATE settlement_settings SET commission_bps = :bps, updated_by = :admin, updated_at = :now
                WHERE id = 1
                """, new MapSqlParameterSource("bps", commissionBps).addValue("admin", adminId)
                .addValue("now", Timestamp.from(now)));
    }
}
