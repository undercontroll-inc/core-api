package com.undercontroll.application.port.in.transcription;

import com.undercontroll.domain.model.AudioClip;

public interface TranscribeAudioUseCase {

    String execute(AudioClip audio);
}
