package com.undercontroll.domain.model;

import com.undercontroll.domain.model.announcement.AnnouncementType;
import java.time.LocalDateTime;

public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private String imageKey;
    private AnnouncementType type;
    private LocalDateTime publishedAt;
    private LocalDateTime updatedAt;

    public static AnnouncementBuilder builder() {
        return new AnnouncementBuilder();
    }

    public Integer getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public String getContent() {
        return this.content;
    }

    public String getImageKey() {
        return this.imageKey;
    }

    public AnnouncementType getType() {
        return this.type;
    }

    public LocalDateTime getPublishedAt() {
        return this.publishedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setImageKey(final String imageKey) {
        this.imageKey = imageKey;
    }

    public void setType(final AnnouncementType type) {
        this.type = type;
    }

    public void setPublishedAt(final LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public void setUpdatedAt(final LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(final java.lang.Object o) {
        if (o == this) return true;
        if (!(o instanceof Announcement)) return false;
        final Announcement other = (Announcement) o;
        if (!other.canEqual((java.lang.Object) this)) return false;
        final java.lang.Object this$id = this.getId();
        final java.lang.Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final java.lang.Object this$title = this.getTitle();
        final java.lang.Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final java.lang.Object this$content = this.getContent();
        final java.lang.Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final java.lang.Object this$imageKey = this.getImageKey();
        final java.lang.Object other$imageKey = other.getImageKey();
        if (this$imageKey == null ? other$imageKey != null : !this$imageKey.equals(other$imageKey)) return false;
        final java.lang.Object this$type = this.getType();
        final java.lang.Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final java.lang.Object this$publishedAt = this.getPublishedAt();
        final java.lang.Object other$publishedAt = other.getPublishedAt();
        if (this$publishedAt == null ? other$publishedAt != null : !this$publishedAt.equals(other$publishedAt)) return false;
        final java.lang.Object this$updatedAt = this.getUpdatedAt();
        final java.lang.Object other$updatedAt = other.getUpdatedAt();
        if (this$updatedAt == null ? other$updatedAt != null : !this$updatedAt.equals(other$updatedAt)) return false;
        return true;
    }

    protected boolean canEqual(final java.lang.Object other) {
        return other instanceof Announcement;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final java.lang.Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final java.lang.Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final java.lang.Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final java.lang.Object $imageKey = this.getImageKey();
        result = result * PRIME + ($imageKey == null ? 43 : $imageKey.hashCode());
        final java.lang.Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final java.lang.Object $publishedAt = this.getPublishedAt();
        result = result * PRIME + ($publishedAt == null ? 43 : $publishedAt.hashCode());
        final java.lang.Object $updatedAt = this.getUpdatedAt();
        result = result * PRIME + ($updatedAt == null ? 43 : $updatedAt.hashCode());
        return result;
    }

    @Override
    public java.lang.String toString() {
        return "Announcement(id=" + this.getId() + ", title=" + this.getTitle() + ", content=" + this.getContent() + ", imageKey=" + this.getImageKey() + ", type=" + this.getType() + ", publishedAt=" + this.getPublishedAt() + ", updatedAt=" + this.getUpdatedAt() + ")";
    }

    public Announcement(final Integer id, final String title, final String content, final String imageKey, final AnnouncementType type, final LocalDateTime publishedAt, final LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.imageKey = imageKey;
        this.type = type;
        this.publishedAt = publishedAt;
        this.updatedAt = updatedAt;
    }

    public Announcement() {
    }
}
