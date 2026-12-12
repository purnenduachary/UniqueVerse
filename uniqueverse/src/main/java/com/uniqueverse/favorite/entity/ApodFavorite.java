
package com.uniqueverse.favorite.entity;

import com.uniqueverse.apod.entity.ApodEntry;
import com.uniqueverse.auth.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "apod_favorites",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_apod_favorites_user_date",
                        columnNames = {"user_id", "apod_date"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_apod_favorites_user_id",
                        columnList = "user_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ApodFavorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apod_date", referencedColumnName = "date", nullable = false)
    private ApodEntry apodEntry;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
