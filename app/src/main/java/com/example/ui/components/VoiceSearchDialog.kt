package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.theme.LocalOpsColors

private enum class VoicePhase {
    LISTENING,
    PROCESSING,
    PERMISSION_REQUIRED,
    ERROR
}

private val QuickVoiceCommands = listOf(
    "En proceso",
    "Pendiente",
    "Entregada RO",
    "Oleogasoducto",
    "Con pronóstico",
    "Limpiar filtros"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceSearchDialog(
    onTranscriptRecognized: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ops = LocalOpsColors.current
    val latestOnTranscript by rememberUpdatedState(onTranscriptRecognized)

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val recognizerAvailable = remember(context) {
        SpeechRecognizer.isRecognitionAvailable(context)
    }
    val systemSpeechIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Di un folio PTE, estatus o descripción")
        }
    }
    val hasSystemSpeechActivity = remember(context) {
        systemSpeechIntent.resolveActivity(context.packageManager) != null
    }

    var voicePhase by remember {
        mutableStateOf(
            when {
                !hasAudioPermission -> VoicePhase.PERMISSION_REQUIRED
                !recognizerAvailable -> VoicePhase.ERROR
                else -> VoicePhase.LISTENING
            }
        )
    }
    var partialTranscript by remember { mutableStateOf("") }
    var rmsLevel by remember { mutableFloatStateOf(0f) }
    var errorMessage by remember {
        mutableStateOf(
            if (!recognizerAvailable && hasAudioPermission) {
                "Este dispositivo no tiene reconocimiento de voz activo en segundo plano."
            } else {
                null
            }
        )
    }
    var sessionKey by remember { mutableIntStateOf(0) }
    var activeRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            if (recognizerAvailable) {
                errorMessage = null
                partialTranscript = ""
                voicePhase = VoicePhase.LISTENING
                sessionKey++
            } else {
                errorMessage = "Este dispositivo no tiene reconocimiento de voz activo en segundo plano."
                voicePhase = VoicePhase.ERROR
            }
        } else {
            voicePhase = VoicePhase.PERMISSION_REQUIRED
        }
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val best = matches?.firstOrNull { it.isNotBlank() }?.trim()
            if (!best.isNullOrEmpty()) {
                latestOnTranscript(best)
            } else {
                errorMessage = "No se detectó ningún comando de voz. Intenta nuevamente."
                voicePhase = VoicePhase.ERROR
            }
        }
    }

    if (hasAudioPermission && recognizerAvailable &&
        (voicePhase == VoicePhase.LISTENING || voicePhase == VoicePhase.PROCESSING)
    ) {
        DisposableEffect(sessionKey, hasAudioPermission) {
            val recognizer = runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
            activeRecognizer = recognizer

            if (recognizer == null) {
                errorMessage = "No se pudo iniciar el micrófono de reconocimiento."
                voicePhase = VoicePhase.ERROR
                onDispose { activeRecognizer = null }
            } else {
                val listener = object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        errorMessage = null
                        voicePhase = VoicePhase.LISTENING
                    }

                    override fun onBeginningOfSpeech() {
                        voicePhase = VoicePhase.LISTENING
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        rmsLevel = normalized
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        rmsLevel = 0f
                        voicePhase = VoicePhase.PROCESSING
                    }

                    override fun onError(error: Int) {
                        rmsLevel = 0f
                        if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                            hasAudioPermission = false
                            voicePhase = VoicePhase.PERMISSION_REQUIRED
                            return
                        }
                        errorMessage = speechErrorToSpanish(error)
                        voicePhase = VoicePhase.ERROR
                    }

                    override fun onResults(results: Bundle?) {
                        rmsLevel = 0f
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val transcript = matches?.firstOrNull { it.isNotBlank() }?.trim()
                        if (!transcript.isNullOrEmpty()) {
                            latestOnTranscript(transcript)
                        } else {
                            errorMessage = "No se entendió el audio. Intenta hablar más cerca del micrófono."
                            voicePhase = VoicePhase.ERROR
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull { it.isNotBlank() }
                        if (!partial.isNullOrBlank()) {
                            partialTranscript = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                }

                recognizer.setRecognitionListener(listener)
                val listenIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }

                runCatching { recognizer.startListening(listenIntent) }
                    .onFailure {
                        errorMessage = "No se pudo activar la escucha de voz en este equipo."
                        voicePhase = VoicePhase.ERROR
                    }

                onDispose {
                    activeRecognizer = null
                    runCatching {
                        recognizer.cancel()
                        recognizer.destroy()
                    }
                }
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "voicePulse")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idlePulseScale"
    )
    val animatedRmsScale by animateFloatAsState(
        targetValue = if (voicePhase == VoicePhase.LISTENING) 1f + (rmsLevel * 0.32f) else 1f,
        animationSpec = spring(stiffness = 380f),
        label = "rmsScale"
    )
    val orbColor by animateColorAsState(
        targetValue = when (voicePhase) {
            VoicePhase.LISTENING -> MaterialTheme.colorScheme.primary
            VoicePhase.PROCESSING -> ops.inProgress
            VoicePhase.PERMISSION_REQUIRED -> ops.pending
            VoicePhase.ERROR -> ops.critical
        },
        label = "orbColor"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 440.dp)
                .testTag("voice_search_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, ops.subtleBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.voice_search_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("voice_cancel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar búsqueda por voz"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(112.dp)
                        .testTag("voice_mic_orb")
                ) {
                    val outerScale = if (voicePhase == VoicePhase.LISTENING) {
                        (idlePulse + rmsLevel * 0.25f).coerceAtMost(1.42f)
                    } else {
                        1f
                    }
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(outerScale)
                            .background(orbColor.copy(alpha = 0.14f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .scale(animatedRmsScale)
                            .background(orbColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (voicePhase) {
                                VoicePhase.LISTENING -> Icons.Rounded.Mic
                                VoicePhase.PROCESSING -> Icons.Rounded.GraphicEq
                                VoicePhase.PERMISSION_REQUIRED, VoicePhase.ERROR -> Icons.Rounded.MicOff
                            },
                            contentDescription = when (voicePhase) {
                                VoicePhase.LISTENING -> "Escuchando voz"
                                VoicePhase.PROCESSING -> "Procesando comando de voz"
                                VoicePhase.PERMISSION_REQUIRED -> "Permiso de micrófono requerido"
                                VoicePhase.ERROR -> "Error en búsqueda por voz"
                            },
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text(
                    text = when (voicePhase) {
                        VoicePhase.LISTENING -> stringResource(R.string.voice_search_listening)
                        VoicePhase.PROCESSING -> "Procesando comando…"
                        VoicePhase.PERMISSION_REQUIRED -> "Activa el micrófono para dictar comandos"
                        VoicePhase.ERROR -> errorMessage ?: "No se pudo completar el reconocimiento."
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (voicePhase == VoicePhase.ERROR) ops.critical else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (partialTranscript.isNotBlank()) {
                            "“$partialTranscript”"
                        } else {
                            stringResource(R.string.voice_search_prompt)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (partialTranscript.isNotBlank()) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Comandos rápidos (di o toca uno):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        QuickVoiceCommands.forEach { command ->
                            AssistChip(
                                onClick = { latestOnTranscript(command) },
                                label = {
                                    Text(
                                        text = command,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (voicePhase == VoicePhase.LISTENING) {
                        OutlinedButton(
                            onClick = {
                                voicePhase = VoicePhase.PROCESSING
                                runCatching { activeRecognizer?.stopListening() }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("voice_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Detener")
                        }
                    }

                    if (voicePhase == VoicePhase.PERMISSION_REQUIRED) {
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("voice_grant_permission_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Permitir micrófono")
                        }
                    }

                    if (voicePhase == VoicePhase.ERROR && hasAudioPermission && recognizerAvailable) {
                        Button(
                            onClick = {
                                errorMessage = null
                                partialTranscript = ""
                                voicePhase = VoicePhase.LISTENING
                                sessionKey++
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("voice_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reintentar")
                        }
                    }

                    if (hasSystemSpeechActivity &&
                        (voicePhase == VoicePhase.ERROR || voicePhase == VoicePhase.PERMISSION_REQUIRED)
                    ) {
                        TextButton(
                            onClick = {
                                runCatching { systemVoiceLauncher.launch(systemSpeechIntent) }
                                    .onFailure {
                                        errorMessage = "No hay servicio de dictado disponible en este dispositivo."
                                        voicePhase = VoicePhase.ERROR
                                    }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("voice_system_fallback_button")
                        ) {
                            Text("Dictado del sistema")
                        }
                    }
                }
            }
        }
    }
}

private fun speechErrorToSpanish(errorCode: Int): String = when (errorCode) {
    SpeechRecognizer.ERROR_AUDIO -> "Error al capturar audio del micrófono."
    SpeechRecognizer.ERROR_CLIENT -> "Se interrumpió la sesión de voz."
    SpeechRecognizer.ERROR_NETWORK,
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Sin conexión para reconocimiento de voz en línea."
    SpeechRecognizer.ERROR_NO_MATCH -> "No se reconoció ningún comando. Intenta hablar más claro."
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "El micrófono está ocupado en otro proceso."
    SpeechRecognizer.ERROR_SERVER -> "El servicio de voz no respondió a tiempo."
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No se detectó voz. Toca Reintentar y habla de nuevo."
    else -> "No se pudo completar el reconocimiento de voz."
}
