package com.undercontroll.application.port.in.transcription;

import com.undercontroll.application.dto.transcription.TranscribeAudioCommand;

public interface TranscribeAudioUseCase {

    String execute(TranscribeAudioCommand audio);
}
