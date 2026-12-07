package com.ticketing.ticketing_service.event;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "seats")
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @JoinColumn(name = "event_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Event event;

    @Column(name = "sector", nullable = false, length = 64)
    private String sector;

    @Column(name = "row_num", nullable = false)
    private Integer rowNum;

    @Column(name = "seat_num", nullable = false)
    private Integer seatNum;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private SeatStatus status;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version;








}
