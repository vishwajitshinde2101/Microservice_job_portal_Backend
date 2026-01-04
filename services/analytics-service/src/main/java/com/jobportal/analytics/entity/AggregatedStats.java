package com.jobportal.analytics.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "aggregated_stats")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AggregatedStats {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String metricName;

    @Column(nullable = false)
    private String dimension;

    @Column(nullable = false)
    private String dimensionValue;

    @Column(nullable = false)
    private BigDecimal metricValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Period period;

    @Column(nullable = false)
    private LocalDate date;

    public enum Period {
        DAILY,
        WEEKLY,
        MONTHLY
    }
}
