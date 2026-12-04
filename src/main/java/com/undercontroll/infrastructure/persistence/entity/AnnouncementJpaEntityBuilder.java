package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import java.time.LocalDateTime;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class AnnouncementJpaEntityBuilder {
    private Integer id;
    private String title;
    private String content;
    private String imageKey;
    private AnnouncementType type;
    private LocalDateTime publishedAt;
    private LocalDateTime updatedAt;

    AnnouncementJpaEntityBuilder() {}

    public AnnouncementJpaEntity build() {
        return new AnnouncementJpaEntity(
                id,
                title,
                content,
                imageKey,
                type,
                publishedAt,
                updatedAt);
    }
}
