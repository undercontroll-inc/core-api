package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "announcement")
public class AnnouncementJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    private String content;

    private String imageKey;

    @Enumerated(EnumType.STRING)
    private AnnouncementType type;

    @CreationTimestamp
    private LocalDateTime publishedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public static AnnouncementJpaEntityBuilder builder() {
        return new AnnouncementJpaEntityBuilder();
    }
}
