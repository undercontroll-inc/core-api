package com.undercontroll.application.dto.announcement;

import java.util.List;

public record GetAnnouncementsResult(
        List<AnnouncementOutput> announcements,
        long totalElements,
        int totalPages,
        Integer page,
        Integer size
) {
}
