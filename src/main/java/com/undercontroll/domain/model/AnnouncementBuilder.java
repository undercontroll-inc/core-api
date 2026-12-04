package com.undercontroll.domain.model;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import java.time.LocalDateTime;

public final class AnnouncementBuilder {
    private Integer id;
    private String title;
    private String content;
    private String imageKey;
    private AnnouncementType type;
    private LocalDateTime publishedAt;
    private LocalDateTime updatedAt;

    AnnouncementBuilder() {
    }

    public AnnouncementBuilder id(final Integer id) {
        this.id = id;
        return this;
    }

    public AnnouncementBuilder title(final String title) {
        this.title = title;
        return this;
    }

    public AnnouncementBuilder content(final String content) {
        this.content = content;
        return this;
    }

    public AnnouncementBuilder imageKey(final String imageKey) {
        this.imageKey = imageKey;
        return this;
    }

    public AnnouncementBuilder type(final AnnouncementType type) {
        this.type = type;
        return this;
    }

    public AnnouncementBuilder publishedAt(final LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
        return this;
    }

    public AnnouncementBuilder updatedAt(final LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Announcement build() {
        return new Announcement(this.id, this.title, this.content, this.imageKey, this.type, this.publishedAt, this.updatedAt);
    }

    @Override
    public java.lang.String toString() {
        return "AnnouncementBuilder(id=" + this.id + ", title=" + this.title + ", content=" + this.content + ", imageKey=" + this.imageKey + ", type=" + this.type + ", publishedAt=" + this.publishedAt + ", updatedAt=" + this.updatedAt + ")";
    }
}
