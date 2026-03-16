package com.novamind.assistant.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.hilt.navigation.compose.hiltViewModel
import com.novamind.assistant.ui.components.SpeechState
import com.novamind.assistant.ui.components.rememberSpeechRecognizerController
import com.novamind.assistant.ui.theme.GeminiBubble
import java.util.Calendar

private fun getTimeOfDayGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        in 18..21 -> "Good evening"
        else -> "Good night"
    }
}

data class QuickAction(
    val label: String,
    val icon: ImageVector,
    val tint: Color = Color.Unspecified
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToChat: (Long, String?) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onOpenDrawer: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val haptic = LocalHapticFeedback.current
    val userName by viewModel.userName.collectAsState()
    var inputText by remember { mutableStateOf("") }
    
    val quickActions = listOf(
        QuickAction("Create image", Icons.Outlined.Image, Color(0xFFE2726E)),
        QuickAction("Create music", Icons.Outlined.MusicNote, Color(0xFFE2726E)),
        QuickAction("Help me learn", Icons.Outlined.School, Color(0xFFE2726E)),
        QuickAction("Write anything", Icons.Outlined.Edit, Color(0xFFE2726E))
    )

    LaunchedEffect(Unit) {
        viewModel.navigateToChat.collect { (conversationId, prompt) ->
            onNavigateToChat(conversationId, prompt)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Aethera", 
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    Surface(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { onNavigateToSettings() },
                        color = Color(0xFF6B4E3D)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (userName.isNotEmpty()) userName.take(1).uppercase() else "P",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            BottomInputBar(
                inputText = inputText,
                onValueChange = { inputText = it },
                onSend = {
                    if (inputText.isNotBlank()) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.onSendClick(inputText)
                        inputText = ""
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = if (userName.isNotEmpty()) "${getTimeOfDayGreeting()}, $userName" else getTimeOfDayGreeting(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 32.sp,
                    lineHeight = 40.sp
                ),
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "What can I help you with?",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White.copy(alpha = 0.6f),
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(32.dp))

            AnimatedVisibility(
                visible = inputText.isBlank(),
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    quickActions.forEach { action ->
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.onQuickActionClick(action.label)
                            },
                            shape = RoundedCornerShape(24.dp),
                            color = GeminiBubble,
                            modifier = Modifier.wrapContentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = action.tint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = action.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomInputBar(
    inputText: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onFocusChanged: ((Boolean) -> Unit)? = null
) {
    val speechController = rememberSpeechRecognizerController { result ->
        if (result.isNotBlank()) onValueChange(result)
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) speechController.startListening()
    }
    val isListening = speechController.state.value == SpeechState.LISTENING
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val micScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_scale"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = GeminiBubble,
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            TextField(
                value = inputText,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { onFocusChanged?.invoke(it.isFocused) },
                placeholder = { 
                    Text(
                        "Ask Aethera", 
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyLarge
                    ) 
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color.White,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() })
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { /* TODO: Plus */ }) {
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.LightGray)
                    }
                    IconButton(onClick = { /* TODO: Layout */ }) {
                        Icon(Icons.Outlined.Dashboard, contentDescription = "Layout", tint = Color.LightGray)
                    }
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF2D2D2D),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            "Fast", 
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                    
                    IconButton(
                        onClick = {
                            if (isListening) {
                                speechController.stopListening()
                            } else {
                                micPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = "Voice",
                            tint = if (isListening) Color.White else Color.LightGray,
                            modifier = Modifier.scale(if (isListening) micScale else 1f)
                        )
                    }
                    
                    IconButton(
                        onClick = onSend,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Transparent)
                    ) {
                        Icon(
                            imageVector = if (inputText.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Default.AutoAwesome,
                            contentDescription = "Send",
                            tint = if (inputText.isNotBlank()) Color.White else Color.LightGray,
                            modifier = Modifier.size(if (inputText.isNotBlank()) 26.dp else 24.dp)
                        )
                    }
                }
            }
        }
    }
}
