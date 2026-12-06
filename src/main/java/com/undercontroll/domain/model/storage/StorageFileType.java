package com.undercontroll.domain.model.storage;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public enum StorageFileType {
    JPEG("image/jpeg", Set.of("image/jpeg", "image/jpg", "image/pjpeg")),
    PNG("image/png", Set.of("image/png")),
    WEBP("image/webp", Set.of("image/webp")),
    PDF("application/pdf", Set.of("application/pdf"));

    private final String mimeType;
    private final Set<String> aliases;

    StorageFileType(String mimeType, Set<String> aliases) {
        this.mimeType = mimeType;
        this.aliases = aliases;
    }

    public String mimeType() {
        return mimeType;
    }

    public static Optional<StorageFileType> fromMimeType(String mimeType) {
        if (mimeType == null) {
            return Optional.empty();
        }
        String normalized = mimeType.toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(type -> type.aliases.contains(normalized)).findFirst();
    }

    public static Optional<StorageFileType> detect(byte[] content) {
        if (content == null || content.length < 4) {
            return Optional.empty();
        }
        if ((content[0] & 0xFF) == 0xFF && (content[1] & 0xFF) == 0xD8 && (content[2] & 0xFF) == 0xFF) {
            return Optional.of(JPEG);
        }
        if ((content[0] & 0xFF) == 0x89 && content[1] == 'P' && content[2] == 'N' && content[3] == 'G') {
            return Optional.of(PNG);
        }
        if (content.length >= 12 && ascii(content, 0, 4).equals("RIFF") && ascii(content, 8, 4).equals("WEBP")) {
            return Optional.of(WEBP);
        }
        if (ascii(content, 0, Math.min(content.length, 1024)).contains("%PDF-")) {
            return Optional.of(PDF);
        }
        return Optional.empty();
    }

    private static String ascii(byte[] content, int offset, int length) {
        return new String(content, offset, Math.min(length, content.length - offset), StandardCharsets.ISO_8859_1);
    }
}
