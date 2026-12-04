package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.response.announcement.AnnouncementDto;
import com.undercontroll.presentation.rest.request.announcement.CreateAnnouncementRequest;
import com.undercontroll.presentation.rest.response.announcement.CreateAnnouncementResponse;
import com.undercontroll.presentation.rest.response.announcement.GetPaginatedAnnouncementResponse;
import com.undercontroll.presentation.rest.request.announcement.UpdateAnnouncementRequest;
import com.undercontroll.presentation.rest.response.announcement.UpdateAnnouncementResponse;
import com.undercontroll.presentation.rest.mapper.AnnouncementDtoMapper;
import com.undercontroll.application.dto.announcement.AnnouncementType;
import com.undercontroll.application.port.in.announcement.CreateAnnouncementUseCase;
import com.undercontroll.application.port.in.announcement.DeleteAnnouncementUseCase;
import com.undercontroll.application.port.in.announcement.GetAnnouncementsUseCase;
import com.undercontroll.application.port.in.announcement.GetLastAnnouncementUseCase;
import com.undercontroll.application.port.in.announcement.UpdateAnnouncementUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class AnnouncementController implements AnnouncementApi {

    private final CreateAnnouncementUseCase createAnnouncement;
    private final GetAnnouncementsUseCase getAnnouncements;
    private final UpdateAnnouncementUseCase updateAnnouncement;
    private final DeleteAnnouncementUseCase deleteAnnouncement;
    private final GetLastAnnouncementUseCase getLastAnnouncement;
    private final AnnouncementDtoMapper mapper;

    @Override
    public ResponseEntity<CreateAnnouncementResponse> createAnnouncement(
            CreateAnnouncementRequest request,
            String auth
    ) {
        String token = auth.split("Bearer ")[1];
        return ResponseEntity.status(201)
                .body(mapper.toResponse(createAnnouncement.execute(mapper.toInput(request), token)));
    }

    @Override
    public ResponseEntity<GetPaginatedAnnouncementResponse> getAllAnnouncements(
            Integer page,
            Integer size,
            AnnouncementType type
    ) {
        return ResponseEntity.ok(mapper.toResponse(getAnnouncements.execute(page, size, type)));
    }

    @Override
    public ResponseEntity<UpdateAnnouncementResponse> updateAnnouncement(
            UpdateAnnouncementRequest request,
            Integer announcementId
    ) {
        return ResponseEntity.ok(mapper.toResponse(updateAnnouncement.execute(announcementId, mapper.toInput(request))));
    }

    @Override
    public ResponseEntity<Void> deleteAnnouncement(Integer announcementId) {
        deleteAnnouncement.execute(announcementId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<AnnouncementDto> getLatestAnnouncement() {
        return getLastAnnouncement.execute()
                .map(mapper::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
