package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.presentation.rest.response.announcement.AnnouncementDto;
import com.undercontroll.application.dto.announcement.AnnouncementOutput;
import com.undercontroll.application.dto.announcement.CreateAnnouncementCommand;
import com.undercontroll.presentation.rest.request.announcement.CreateAnnouncementRequest;
import com.undercontroll.presentation.rest.response.announcement.CreateAnnouncementResponse;
import com.undercontroll.application.dto.announcement.CreateAnnouncementResult;
import com.undercontroll.presentation.rest.response.announcement.GenerateUploadUrlResponse;
import com.undercontroll.application.dto.announcement.GetAnnouncementsResult;
import com.undercontroll.presentation.rest.response.announcement.GetPaginatedAnnouncementResponse;
import com.undercontroll.application.dto.announcement.UpdateAnnouncementCommand;
import com.undercontroll.presentation.rest.request.announcement.UpdateAnnouncementRequest;
import com.undercontroll.presentation.rest.response.announcement.UpdateAnnouncementResponse;
import com.undercontroll.application.dto.announcement.UpdateAnnouncementResult;
import com.undercontroll.application.dto.storage.PresignedUploadUrl;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AnnouncementDtoMapper {

    CreateAnnouncementCommand toInput(CreateAnnouncementRequest request);

    UpdateAnnouncementCommand toInput(UpdateAnnouncementRequest request);

    AnnouncementDto toDto(AnnouncementOutput output);

    default GenerateUploadUrlResponse toDto(PresignedUploadUrl upload) {
        if (upload == null) {
            return null;
        }
        return new GenerateUploadUrlResponse(upload.url(), upload.key(), upload.expiresAt().toEpochMilli(),
                upload.method(), upload.headers());
    }

    CreateAnnouncementResponse toResponse(CreateAnnouncementResult output);

    UpdateAnnouncementResponse toResponse(UpdateAnnouncementResult output);

    GetPaginatedAnnouncementResponse toResponse(GetAnnouncementsResult output);
}
