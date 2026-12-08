package com.inventory_service.adapter.out.stockmovement.persistence.entity;

import com.inventory_service.domain.model.enums.StockMovementReference;
import com.inventory_service.domain.model.enums.StockMovementType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stock_movements")
@Getter
@Setter
@NoArgsConstructor
public class StockMovementJpaEntity {

    /** Thứ tự chèn do DB cấp; dùng để sắp xếp ổn định khi nhiều dòng cùng thời điểm. */
    @Column(name = "seq", insertable = false, updatable = false)
    private Long seq;

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "inventory_id", nullable = false, updatable = false)
    private UUID inventoryId;

    @Column(name = "variant_id", nullable = false, updatable = false)
    private UUID variantId;

    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(name = "shop_id", nullable = false, updatable = false)
    private UUID shopId;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, updatable = false, length = 20)
    private StockMovementType type;

    @Column(name = "on_hand_delta", nullable = false, updatable = false)
    private long onHandDelta;

    @Column(name = "reserved_delta", nullable = false, updatable = false)
    private long reservedDelta;

    @Column(name = "on_hand_after", nullable = false, updatable = false)
    private long onHandAfter;

    @Column(name = "reserved_after", nullable = false, updatable = false)
    private long reservedAfter;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type", nullable = false, updatable = false, length = 20)
    private StockMovementReference referenceType;

    @Column(name = "reference_id", updatable = false)
    private UUID referenceId;

    @Column(name = "actor_id", updatable = false)
    private UUID actorId;

    @Column(name = "note", length = 500, updatable = false)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
