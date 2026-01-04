package com.jobportal.analytics.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job_view_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobViewEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID jobId;

    private UUID userId;

    @Column(nullable = false)
    private LocalDateTime viewedAt;

    @Enumerated(EnumType.STRING)
    private ViewSource source;

    @PrePersist
    protected void onCreate() {
        viewedAt = LocalDateTime.now();
    }

    public enum ViewSource {
        SEARCH,
        DIRECT_LINK,
        RECOMMENDATION
    }
}
