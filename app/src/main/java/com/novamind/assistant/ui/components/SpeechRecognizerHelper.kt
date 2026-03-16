package com.novamind.assistant.ui.components

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

enum class SpeechState { IDLE, LISTENING, ERROR }

class SpeechRecognizerController(
    private val speechRecognizer: SpeechRecognizer,
    val state: MutableState<SpeechState>,
    val onResult: MutableState<String>
) {
    fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        state.value = SpeechState.LISTENING
        speechRecognizer.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer.stopListening()
        state.value = SpeechState.IDLE
    }

    fun destroy() {
        speechRecognizer.destroy()
    }
}

@Composable
fun rememberSpeechRecognizerController(onResult: (String) -> Unit): SpeechRecognizerController {
    val context = LocalContext.current
    val stateHolder = remember { mutableStateOf(SpeechState.IDLE) }
    val resultHolder = remember { mutableStateOf("") }
    val currentOnResult by rememberUpdatedState(onResult)

    val controller = remember {
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val ctrl = SpeechRecognizerController(recognizer, stateHolder, resultHolder)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull() ?: ""
                resultHolder.value = text
                stateHolder.value = SpeechState.IDLE
                currentOnResult(text)
            }
            override fun onError(error: Int) {
                stateHolder.value = SpeechState.ERROR
            }
            override fun onReadyForSpeech(params: Bundle?) { stateHolder.value = SpeechState.LISTENING }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        ctrl
    }

    DisposableEffect(Unit) {
        onDispose { controller.destroy() }
    }

    return controller
}
