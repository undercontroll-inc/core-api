package com.undercontroll.application.usecase.announcement;

import com.undercontroll.application.dto.announcement.AnnouncementOutput;
import com.undercontroll.application.dto.announcement.GetAnnouncementsResult;
import com.undercontroll.application.port.in.announcement.GetAnnouncementsUseCase;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.PaginatedResult;
import com.undercontroll.application.dto.announcement.AnnouncementType;
import com.undercontroll.domain.repository.AnnouncementRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetAnnouncementsService implements GetAnnouncementsUseCase {

    private final AnnouncementRepository announcementGateway;
    private final ObjectStorageGateway storageGateway;

    @Override
    public GetAnnouncementsResult execute(Integer page, Integer size, AnnouncementType type) {
        PaginatedResult<Announcement> result = announcementGateway
                .findAllPaginated(page, size, AnnouncementType.toDomain(type));

        List<AnnouncementOutput> announcements = result.content().stream()
                .map(announcement -> AnnouncementOutputs.from(announcement, storageGateway))
                .toList();

        int totalPages = size > 0
                ? (int) Math.ceil((double) result.totalElements() / size)
                : 0;

        return new GetAnnouncementsResult(announcements, result.totalElements(), totalPages, page, size);
    }
}
