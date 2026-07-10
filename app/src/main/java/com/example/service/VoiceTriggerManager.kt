package com.example.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import java.util.Locale

class VoiceTriggerManager(
    private val context: Context,
    private val onTriggerActivated: () -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var speechIntent: Intent? = null
    private var isListening = false

    init {
        setupRecognizer()
    }

    private fun setupRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }

            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    Log.d("VoiceTrigger", "Speech recognizer is ready")
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {}

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {}

                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                        SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                        SpeechRecognizer.ERROR_NETWORK -> "Network error"
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                        SpeechRecognizer.ERROR_NO_MATCH -> "No match found"
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service busy"
                        SpeechRecognizer.ERROR_SERVER -> "Server error"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                        else -> "Unknown recognizer error"
                    }
                    Log.e("VoiceTrigger", "Recognizer Error: $message ($error)")

                    // Re-start listening if enabled and not stopped manually
                    if (isListening) {
                        restartListening()
                    }
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    matches?.forEach { phrase ->
                        Log.d("VoiceTrigger", "Speech Result: $phrase")
                        if (checkTriggerPhrase(phrase)) {
                            onTriggerActivated()
                            return
                        }
                    }
                    if (isListening) {
                        restartListening()
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    matches?.forEach { phrase ->
                        Log.d("VoiceTrigger", "Partial Result: $phrase")
                        if (checkTriggerPhrase(phrase)) {
                            onTriggerActivated()
                            return
                        }
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        } else {
            Log.w("VoiceTrigger", "Native Android Speech Recognizer not available on this device")
        }
    }

    private fun checkTriggerPhrase(phrase: String): Boolean {
        val lower = phrase.lowercase(Locale.getDefault())
        return lower.contains("help me") || 
               lower.contains("bachao") || 
               lower.contains("bachao bachao") || 
               lower.contains("save me")
    }

    fun startListening() {
        if (speechRecognizer == null) {
            setupRecognizer()
        }
        speechRecognizer?.let {
            isListening = true
            try {
                it.startListening(speechIntent)
                Log.d("VoiceTrigger", "Speech recognition started listening")
            } catch (e: Exception) {
                Log.e("VoiceTrigger", "Failed to start speech recognition", e)
            }
        }
    }

    fun stopListening() {
        isListening = false
        speechRecognizer?.let {
            try {
                it.stopListening()
                it.cancel()
                Log.d("VoiceTrigger", "Speech recognition stopped")
            } catch (e: Exception) {
                Log.e("VoiceTrigger", "Failed to stop speech recognition", e)
            }
        }
    }

    private fun restartListening() {
        speechRecognizer?.let {
            try {
                it.cancel()
                it.startListening(speechIntent)
                Log.d("VoiceTrigger", "Speech recognition restarted listening")
            } catch (e: Exception) {
                Log.e("VoiceTrigger", "Failed to restart speech recognition", e)
            }
        }
    }

    fun destroy() {
        stopListening()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }
}
