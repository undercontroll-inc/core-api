package com.undercontroll.application.usecase.transcription;

import com.undercontroll.domain.exception.InvalidTranscriptionException;
import com.undercontroll.application.exception.TranscriptionUnavailableException;
import com.undercontroll.application.port.out.AudioTranscriptionGateway;
import com.undercontroll.domain.model.AudioClip;
import com.undercontroll.domain.model.AudioFormat;
import com.undercontroll.domain.service.transcription.AudioClipValidator;
import com.undercontroll.application.dto.transcription.TranscribeAudioCommand;
import com.undercontroll.domain.support.Durations;
import com.undercontroll.application.port.in.transcription.TranscribeAudioUseCase;
import lombok.extern.slf4j.Slf4j;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;

@Slf4j
public class TranscribeAudioService implements TranscribeAudioUseCase {

    private final Supplier<AudioTranscriptionGateway> audioTranscriptionGateway;
    private final Duration maxDuration;

    public TranscribeAudioService(
            Supplier<AudioTranscriptionGateway> audioTranscriptionGateway,
            Duration maxDuration
    ) {
        this.audioTranscriptionGateway = audioTranscriptionGateway;
        this.maxDuration = maxDuration;
    }

    @Override
    public String execute(TranscribeAudioCommand audio) {
        AudioClip clip = AudioClipValidator.validate(audio == null ? null
                : new AudioClip(audio.content(), audio.contentType(), audio.filename()), maxDuration);
        long started = System.nanoTime();
        log.info("Transcription requested format={} byteSize={}", clip.format(), clip.size());
        AudioTranscriptionGateway gateway = audioTranscriptionGateway.get();
        if (gateway == null) {
            log.warn("Transcription gateway is not available");
            throw new TranscriptionUnavailableException();
        }
        if (!gateway.supportedFormats().contains(clip.format())) {
            throw new InvalidTranscriptionException(
                    "Audio format " + clip.format().extension() + " is not supported by the transcription provider");
        }
        try {
            String text = gateway.transcribe(clip);
            if (text == null || text.isBlank()) {
                throw new TranscriptionUnavailableException();
            }
            String trimmed = text.trim();
            log.info(
                    "Transcription finished chars={} durationMs={}",
                    trimmed.length(),
                    Durations.millisSince(started)
            );
            return trimmed;
        } catch (TranscriptionUnavailableException | InvalidTranscriptionException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new TranscriptionUnavailableException(ex);
        }
    }
}
