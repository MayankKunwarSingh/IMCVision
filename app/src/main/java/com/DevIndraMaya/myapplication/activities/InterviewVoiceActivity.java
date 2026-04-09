package com.DevIndraMaya.myapplication.activities;

import android.content.Context;
import android.speech.SpeechRecognizer;

public abstract class InterviewVoiceActivity extends Context {
    SpeechRecognizer sr = SpeechRecognizer.createSpeechRecognizer(this);

}
