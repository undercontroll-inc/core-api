package com.undercontroll.presentation.rest.response.announcement;

import java.util.List;

public record GetPaginatedAnnouncementResponse(
        List<AnnouncementDto> announcements,
        long totalElements,
        int totalPages,
        Integer page,
        Integer size
) {
}
