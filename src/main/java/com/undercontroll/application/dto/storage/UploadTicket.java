package com.undercontroll.application.dto.storage;

import java.util.UUID;

public record UploadTicket(UUID uploadId, PresignedUploadUrl upload) {
}
