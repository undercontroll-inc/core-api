package com.undercontroll.application.usecase.announcement;

import com.undercontroll.application.port.in.announcement.DeleteAnnouncementUseCase;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.exception.AnnouncementNotFoundException;
import com.undercontroll.domain.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteAnnouncementService implements DeleteAnnouncementUseCase {

    private final AnnouncementRepository announcementGateway;

    @Override
    @CacheEvict(value = {"announcements", "lastAnnouncement"}, allEntries = true)
    public void execute(Integer announcementId) {
        Announcement announcement = announcementGateway
                .findById(announcementId)
                .orElseThrow(() -> new AnnouncementNotFoundException(
                        "Announcement with id " + announcementId + " not found"
                ));

        announcementGateway.deleteById(announcement.getId());
    }
}
