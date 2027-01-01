package com.capcutlite.editor;

import android.content.Context;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

public class VoiceAssistant {

    private TextToSpeech textToSpeech;
    private boolean ready = false;

    public VoiceAssistant(Context context) {
        textToSpeech = new TextToSpeech(
            context.getApplicationContext(),
            result -> {
                if (result == TextToSpeech.SUCCESS) {
                    int languageResult =
                        textToSpeech.setLanguage(new Locale("hi", "IN"));

                    ready = languageResult !=
                        TextToSpeech.LANG_MISSING_DATA &&
                        languageResult !=
                        TextToSpeech.LANG_NOT_SUPPORTED;
                }
            }
        );
    }

    public Intent getSpeechIntent() {
        Intent intent = new Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            "hi-IN"
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_PROMPT,
            "बोलिए, मैं सुन रहा हूँ..."
        );

        return intent;
    }

    public void speak(String message) {
        if (ready && message != null && !message.trim().isEmpty()) {
            textToSpeech.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "capcut_ai_reply"
            );
        }
    }

    public void stop() {
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
    }

    public void release() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
    }
}
