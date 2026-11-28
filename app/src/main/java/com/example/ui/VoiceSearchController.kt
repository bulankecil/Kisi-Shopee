package com.example.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

sealed interface VoiceSearchState {
  data object Idle : VoiceSearchState

  data class Listening(val partialText: String = "") : VoiceSearchState

  data class Error(val message: String) : VoiceSearchState
}

class VoiceSearchController(
  private val context: Context,
  private val onStateChange: (VoiceSearchState) -> Unit,
  private val onRecognizedQuery: (String) -> Unit,
) {
  private var speechRecognizer: SpeechRecognizer? = null

  fun isInlineRecognitionAvailable(): Boolean =
    SpeechRecognizer.isRecognitionAvailable(context)

  fun startListening() {
    if (!isInlineRecognitionAvailable()) {
      onStateChange(
        VoiceSearchState.Error("Layanan suara langsung tidak tersedia di perangkat ini.")
      )
      return
    }

    stopListening()

    val recognizer =
      SpeechRecognizer.createSpeechRecognizer(context).also { speechRecognizer = it }

    recognizer.setRecognitionListener(
      object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
          onStateChange(VoiceSearchState.Listening(""))
        }

        override fun onBeginningOfSpeech() {}

        override fun onRmsChanged(rmsdB: Float) {}

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {}

        override fun onError(error: Int) {
          val message =
            when (error) {
              SpeechRecognizer.ERROR_AUDIO -> "Gagal merekam audio mikrofon."
              SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                "Izin mikrofon diperlukan untuk pencarian suara."
              SpeechRecognizer.ERROR_NETWORK,
              SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Koneksi internet dibutuhkan untuk pengenalan suara."
              SpeechRecognizer.ERROR_NO_MATCH ->
                "Suara tidak dikenali. Coba ucapkan lebih jelas."
              SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                "Tidak ada suara terdeteksi. Silakan coba lagi."
              SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                "Pengenalan suara sedang sibuk, coba sebentar lagi."
              else -> "Terjadi kendala pada pencarian suara."
            }
          cleanupRecognizer()
          onStateChange(VoiceSearchState.Error(message))
        }

        override fun onResults(results: Bundle?) {
          val matches =
            results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          val bestMatch = matches?.firstOrNull()?.trim().orEmpty()
          cleanupRecognizer()
          onStateChange(VoiceSearchState.Idle)
          if (bestMatch.isNotEmpty()) {
            onRecognizedQuery(bestMatch)
          } else {
            onStateChange(
              VoiceSearchState.Error("Suara tidak dikenali. Coba ucapkan lagi.")
            )
          }
        }

        override fun onPartialResults(partialResults: Bundle?) {
          val matches =
            partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          val partial = matches?.firstOrNull()?.trim().orEmpty()
          if (partial.isNotEmpty()) {
            onStateChange(VoiceSearchState.Listening(partial))
            onRecognizedQuery(partial)
          }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
      }
    )

    val intent =
      Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(
          RecognizerIntent.EXTRA_LANGUAGE_MODEL,
          RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
        )
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
      }

    onStateChange(VoiceSearchState.Listening(""))
    recognizer.startListening(intent)
  }

  fun stopListening() {
    speechRecognizer?.stopListening()
    cleanupRecognizer()
    onStateChange(VoiceSearchState.Idle)
  }

  fun destroy() {
    cleanupRecognizer()
  }

  private fun cleanupRecognizer() {
    speechRecognizer?.cancel()
    speechRecognizer?.destroy()
    speechRecognizer = null
  }

  companion object {
    fun createFallbackSpeechIntent(): Intent =
      Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(
          RecognizerIntent.EXTRA_LANGUAGE_MODEL,
          RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
        )
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
        putExtra(
          RecognizerIntent.EXTRA_PROMPT,
          "Ucapkan kata kunci pertanyaan atau jawaban (cth: mamalia)",
        )
      }
  }
}
