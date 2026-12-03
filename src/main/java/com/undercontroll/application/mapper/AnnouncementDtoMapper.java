package com.undercontroll.application.mapper;

import com.undercontroll.application.dto.announcement.AnnouncementDto;
import com.undercontroll.application.dto.announcement.CreateAnnouncementRequest;
import com.undercontroll.application.dto.announcement.CreateAnnouncementResponse;
import com.undercontroll.application.dto.announcement.GenerateUploadUrlResponse;
import com.undercontroll.application.dto.announcement.GetPaginatedAnnouncementResponse;
import com.undercontroll.application.dto.announcement.UpdateAnnouncementRequest;
import com.undercontroll.application.dto.announcement.UpdateAnnouncementResponse;
import com.undercontroll.domain.storage.PresignedUploadUrl;
import com.undercontroll.application.dto.announcement.AnnouncementOutput;
import com.undercontroll.application.port.in.announcement.CreateAnnouncementUseCase;
import com.undercontroll.application.port.in.announcement.GetAnnouncementsUseCase;
import com.undercontroll.application.port.in.announcement.UpdateAnnouncementUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AnnouncementDtoMapper {

    CreateAnnouncementUseCase.Input toInput(CreateAnnouncementRequest request);

    UpdateAnnouncementUseCase.Input toInput(UpdateAnnouncementRequest request);

    AnnouncementDto toDto(AnnouncementOutput output);

    default GenerateUploadUrlResponse toDto(PresignedUploadUrl upload) {
        if (upload == null) {
            return null;
        }
        return new GenerateUploadUrlResponse(upload.url(), upload.key(), upload.expiresAt().toEpochMilli(),
                upload.method(), upload.headers());
    }

    CreateAnnouncementResponse toResponse(CreateAnnouncementUseCase.Output output);

    UpdateAnnouncementResponse toResponse(UpdateAnnouncementUseCase.Output output);

    GetPaginatedAnnouncementResponse toResponse(GetAnnouncementsUseCase.Output output);
}
