package com.undercontroll.domain.service.transcription;

import com.undercontroll.domain.exception.InvalidTranscriptionException;
import com.undercontroll.domain.model.AudioClip;
import com.undercontroll.domain.model.AudioFormat;
import com.undercontroll.domain.model.AudioFormatDetector;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;

public final class AudioClipValidator {
    public static final long MAX_BYTES = 8L * 1024 * 1024;

    private AudioClipValidator() {}

    public static AudioClip validate(AudioClip audio, Duration maxDuration) {
        if (audio == null || audio.content() == null) {
            throw new InvalidTranscriptionException("Audio file is required");
        }
        if (audio.size() <= 0) {
            throw new InvalidTranscriptionException("Audio file is empty");
        }
        if (audio.size() > MAX_BYTES) {
            throw new InvalidTranscriptionException("Audio file exceeds 8MB");
        }
        AudioFormat detected = AudioFormatDetector.detect(audio.content())
                .orElseThrow(() -> new InvalidTranscriptionException(
                        "Unsupported or unrecognized audio content; use webm, ogg, wav, mp3 or m4a"));
        String declared = mediaType(audio.contentType());
        if (declared != null) {
            Optional<AudioFormat> declaredFormat = AudioFormat.fromMimeType(declared);
            if (declaredFormat.isEmpty()) {
                throw new InvalidTranscriptionException("Unsupported audio type " + declared);
            }
            if (declaredFormat.get() != detected) {
                throw new InvalidTranscriptionException("Declared type " + declared
                        + " does not match the audio content (" + detected.extension() + ")");
            }
        }
        Optional<Duration> duration = AudioFormatDetector.wavDuration(audio.content());
        if (duration.isPresent() && duration.get().compareTo(maxDuration) > 0) {
            throw new InvalidTranscriptionException("Audio is longer than " + maxDuration.toSeconds() + " seconds");
        }
        return audio.normalized(detected);
    }

    private static String mediaType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return null;
        }
        String type = contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
        return type.isEmpty() || "application/octet-stream".equals(type) ? null : type;
    }
}
