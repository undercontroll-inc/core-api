package com.undercontroll.application.dto.transcription;

public record TranscribeAudioCommand(byte[] content, String contentType, String filename) {
    public long size() {
        return content == null ? 0L : content.length;
    }
}
