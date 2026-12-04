package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.response.transcription.TranscribeAudioResponse;
import com.undercontroll.presentation.rest.mapper.TranscriptionDtoMapper;
import com.undercontroll.application.port.in.transcription.TranscribeAudioUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class TranscriptionController implements TranscriptionApi {

    private final TranscribeAudioUseCase transcribeAudioPort;
    private final TranscriptionDtoMapper transcriptionDtoMapper;

    @Override
    public ResponseEntity<TranscribeAudioResponse> transcribe(MultipartFile audio) {
        String text = transcribeAudioPort.execute(transcriptionDtoMapper.toClip(audio));
        return ResponseEntity.ok(transcriptionDtoMapper.toResponse(text));
    }
}
