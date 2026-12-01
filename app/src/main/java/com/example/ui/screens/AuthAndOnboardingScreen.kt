package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.remote.onGoogleSignInClicked
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.AvatarSwatches
import com.example.ui.theme.LocalNabdColors
import com.example.util.LocalNabdStrings
import com.example.util.NabdLanguage
import com.example.util.parseHexColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class SignupProfileDraft(
    val name: String = "",
    val username: String = "",
    val bio: String = "",
    val location: String = "",
    val avatarColor: String = AvatarSwatches.first(),
    val isPrivate: Boolean = false
)

@Composable
fun NabdLanguagePickerPill(
    currentLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val current = NabdLanguage.fromCode(currentLanguageCode)

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, LocalNabdColors.current.hairline),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .clickable { expanded = true }
                .testTag("language_picker_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Language,
                    contentDescription = current.nativeLabel,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = current.nativeLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            NabdLanguage.entries.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = lang.nativeLabel,
                                fontWeight = if (lang == current) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (lang == current) {
                                Spacer(Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelectLanguage(lang.code)
                    }
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    currentLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    onFinish: () -> Unit
) {
    val strings = LocalNabdStrings.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            NabdLanguagePickerPill(
                currentLanguageCode = currentLanguageCode,
                onSelectLanguage = onSelectLanguage
            )
            TextButton(
                onClick = onFinish,
                modifier = Modifier.testTag("onboarding_skip_btn")
            ) {
                Text(strings.skip, style = MaterialTheme.typography.labelLarge)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 500.dp)
            ) {
                OnboardingEditorialMockupCard(page = page)
                Spacer(Modifier.height(28.dp))
                val (title, desc) = when (page) {
                    0 -> strings.slide1Title to strings.slide1Desc
                    1 -> strings.slide2Title to strings.slide2Desc
                    2 -> strings.slide3Title to strings.slide3Desc
                    else -> strings.slide4Title to strings.slide4Desc
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = LocalNabdColors.current.mutedText,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { idx ->
                    val active = pagerState.currentPage == idx
                    val width by animateDpAsState(
                        targetValue = if (active) 24.dp else 8.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "dotWidth"
                    )
                    val color by animateColorAsState(
                        targetValue = if (active) MaterialTheme.colorScheme.primary else LocalNabdColors.current.hairline,
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < 3) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onFinish()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("onboarding_next_btn")
            ) {
                Text(
                    text = if (pagerState.currentPage == 3) strings.getStarted else strings.next,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun OnboardingEditorialMockupCard(page: Int) {
    val extColors = LocalNabdColors.current
    val strings = LocalNabdStrings.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, extColors.hairline),
        color = extColors.cardElevated,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 380.dp)
    ) {
        when (page) {
            0 -> Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MonogramAvatar(name = "Salma Nour", colorHex = "#0D9488", avatarPattern = "pulse", size = 40.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Salma Nour", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(4.dp))
                            VerifiedBadge("personal")
                        }
                        Text("@salma_writes · ${String.format(strings.timeMinutesFormat, 2)}", style = MaterialTheme.typography.labelMedium, color = extColors.mutedText)
                    }
                }
                Text(
                    text = strings.slide1Desc,
                    style = MaterialTheme.typography.bodyLarge
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, extColors.hairline),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(strings.pollDemoChoice, style = MaterialTheme.typography.labelLarge)
                        Text("78%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            1 -> Surface(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0F172A), Color(0xFF0D9488))
                            )
                        )
                        .padding(22.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "نَبْض الكلمة الصادقة",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.storyDemoLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            2 -> Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Icon(Icons.Outlined.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.voiceNoteDemo, style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Editorial_Brief.pdf · 240 KB", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            else -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VerifiedBadge("personal")
                    VerifiedBadge("business")
                    VerifiedBadge("government")
                }
                Text(
                    text = "AR · EN · TR · FR · ES · DE",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun AuthScreen(
    currentLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    onAuthSuccess: (SignupProfileDraft?) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalNabdStrings.current
    val extColors = LocalNabdColors.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedAuthTab by remember { mutableIntStateOf(0) } // 0 = Sign In, 1 = Create Account
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showConsoleInfo by remember { mutableStateOf(false) }

    // Sign In quick handle field
    var signInHandle by remember { mutableStateOf("") }

    // Create Account interactive registration fields
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(AvatarSwatches.first()) }
    var isPrivate by remember { mutableStateOf(false) }

    val cleanUsername = username.trim().lowercase()
    val isSignupFormValid = fullName.trim().isNotEmpty() && cleanUsername.matches(Regex("^[a-z0-9_]{3,24}$"))

    val infiniteTransition = rememberInfiniteTransition(label = "auth_hero_pulse")
    val emblemHalo by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblemHalo"
    )

    val fieldShape = RoundedCornerShape(14.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = extColors.hairline
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Editorial Dark-Teal Atmospheric Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF09131D), Color(0xFF0E2C33), Color(0xFF0B1620))
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 14.dp, bottom = 52.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Security,
                                    contentDescription = null,
                                    tint = Color(0xFF2DD4BF),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = strings.nabdIdentity,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        NabdLanguagePickerPill(
                            currentLanguageCode = currentLanguageCode,
                            onSelectLanguage = onSelectLanguage
                        )
                    }

                    Spacer(Modifier.height(22.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(88.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size((74f * emblemHalo).dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF14B8A6).copy(alpha = 0.18f))
                        )
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF0B111A),
                            border = BorderStroke(1.5.dp, Color(0xFF2DD4BF).copy(alpha = 0.55f)),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                val path = Path().apply {
                                    moveTo(0f, size.height * 0.55f)
                                    lineTo(size.width * 0.22f, size.height * 0.55f)
                                    lineTo(size.width * 0.35f, size.height * 0.18f)
                                    lineTo(size.width * 0.52f, size.height * 0.85f)
                                    lineTo(size.width * 0.68f, size.height * 0.34f)
                                    lineTo(size.width * 0.8f, size.height * 0.55f)
                                    lineTo(size.width, size.height * 0.55f)
                                }
                                drawPath(
                                    path = path,
                                    color = Color(0xFF2DD4BF),
                                    style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Elevated Frosted Card Overlapping Hero Seam
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
                    .padding(horizontal = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    tonalElevation = 4.dp,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, extColors.hairline),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        // Segmented Pill Tabs: Sign In vs Create Account
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, extColors.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(4.dp)) {
                                listOf(strings.signInTab, strings.createAccountTab).forEachIndexed { idx, label ->
                                    val active = selectedAuthTab == idx
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                selectedAuthTab = idx
                                                errorMessage = null
                                            }
                                            .testTag(if (idx == 0) "auth_tab_signin" else "auth_tab_signup")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) MaterialTheme.colorScheme.onPrimary else extColors.mutedText,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = selectedAuthTab,
                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                            label = "auth_tab_content"
                        ) { tab ->
                            if (tab == 0) {
                                // SIGN IN TAB
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text(
                                        text = strings.signInHeadline,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.signInSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extColors.mutedText
                                    )

                                    OutlinedTextField(
                                        value = signInHandle,
                                        onValueChange = {
                                            signInHandle = it.lowercase()
                                                .filter { c -> c in 'a'..'z' || c in '0'..'9' || c == '_' }
                                                .take(24)
                                        },
                                        label = { Text(strings.quickHandlePlaceholder) },
                                        prefix = { Text("@") },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Outlined.AlternateEmail,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        singleLine = true,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signin_handle_input")
                                    )

                                    Button(
                                        onClick = {
                                            errorMessage = null
                                            isLoading = true
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isLoading = false
                                                    val handleDraft = signInHandle.trim().takeIf { it.isNotEmpty() }?.let {
                                                        SignupProfileDraft(username = it)
                                                    }
                                                    onAuthSuccess(handleDraft)
                                                },
                                                onAuthError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = { isLoading = false }
                                            )
                                        },
                                        enabled = !isLoading,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("google_sign_in_button")
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.White,
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "G",
                                                        color = Color(0xFF0D9488),
                                                        fontWeight = FontWeight.ExtraBold,
                                                        style = MaterialTheme.typography.labelLarge
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = strings.continueWithGoogle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = BorderStroke(0.5.dp, extColors.hairline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { showConsoleInfo = !showConsoleInfo }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Info,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = strings.googleAuthNotice.substringBefore('.'),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Icon(
                                                    imageVector = if (showConsoleInfo) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                                    contentDescription = null,
                                                    tint = extColors.mutedText,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            AnimatedVisibility(visible = showConsoleInfo) {
                                                Text(
                                                    text = strings.googleAuthNotice,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = extColors.mutedText,
                                                    modifier = Modifier.padding(top = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                // CREATE ACCOUNT TAB WITH FULL PROFILE FORM + LIVE AVATAR PREVIEW
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = strings.createAccountHeadline,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.createAccountSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extColors.mutedText
                                    )

                                    // Live Identity Preview Card + Color Swatches
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, extColors.hairline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.padding(14.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                MonogramAvatar(
                                                    name = fullName.ifBlank { "Nabd" },
                                                    colorHex = selectedColor,
                                                    avatarPattern = "pulse",
                                                    size = 54.dp
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = fullName.ifBlank { strings.fullNameLabel },
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = if (cleanUsername.isNotEmpty()) "@$cleanUsername" else "@nabd_user",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = strings.avatarAccentLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = extColors.mutedText
                                                )
                                                Spacer(Modifier.width(2.dp))
                                                AvatarSwatches.forEach { hex ->
                                                    val isSelected = selectedColor == hex
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(26.dp)
                                                            .clip(CircleShape)
                                                            .background(parseHexColor(hex))
                                                            .border(
                                                                width = if (isSelected) 2.dp else 0.dp,
                                                                color = MaterialTheme.colorScheme.onBackground,
                                                                shape = CircleShape
                                                            )
                                                            .clickable { selectedColor = hex }
                                                    ) {
                                                        if (isSelected) {
                                                            Icon(
                                                                Icons.Outlined.CheckCircle,
                                                                contentDescription = hex,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = fullName,
                                        onValueChange = { if (it.length <= 60) fullName = it },
                                        label = { Text(strings.fullNameLabel) },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        },
                                        singleLine = true,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_fullname_input")
                                    )

                                    OutlinedTextField(
                                        value = username,
                                        onValueChange = {
                                            username = it.lowercase()
                                                .filter { c -> c in 'a'..'z' || c in '0'..'9' || c == '_' }
                                                .take(24)
                                        },
                                        label = { Text(strings.usernameLabel) },
                                        prefix = { Text("@") },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        },
                                        singleLine = true,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        isError = username.isNotEmpty() && !cleanUsername.matches(Regex("^[a-z0-9_]{3,24}$")),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_username_input")
                                    )

                                    OutlinedTextField(
                                        value = bio,
                                        onValueChange = { if (it.length <= 160) bio = it },
                                        label = { Text(strings.bioLabel) },
                                        minLines = 2,
                                        maxLines = 3,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_bio_input")
                                    )

                                    OutlinedTextField(
                                        value = location,
                                        onValueChange = { if (it.length <= 60) location = it },
                                        label = { Text(strings.locationLabel) },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        },
                                        singleLine = true,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_location_input")
                                    )

                                    Surface(
                                        shape = fieldShape,
                                        border = BorderStroke(1.dp, extColors.hairline),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Lock,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(10.dp))
                                                Column {
                                                    Text(strings.privateAccountTitle, style = MaterialTheme.typography.titleSmall)
                                                    Text(
                                                        strings.privateAccountDesc,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = extColors.mutedText
                                                    )
                                                }
                                            }
                                            Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                                        }
                                    }

                                    Text(
                                        text = strings.formReadyHint,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extColors.mutedText
                                    )

                                    Button(
                                        onClick = {
                                            errorMessage = null
                                            isLoading = true
                                            val draft = SignupProfileDraft(
                                                name = fullName.trim(),
                                                username = cleanUsername,
                                                bio = bio.trim(),
                                                location = location.trim(),
                                                avatarColor = selectedColor,
                                                isPrivate = isPrivate
                                            )
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isLoading = false
                                                    onAuthSuccess(draft)
                                                },
                                                onAuthError = { msg ->
                                                    isLoading = false
                                                    errorMessage = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = { isLoading = false }
                                            )
                                        },
                                        enabled = !isLoading && (isSignupFormValid || (fullName.isBlank() && username.isBlank())),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("google_sign_up_button")
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else {
                                            Text(
                                                text = if (isSignupFormValid) strings.createAndVerifyWithGoogle else strings.signUpWithGoogle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ProfileSetupScreen(
    initialName: String,
    initialDraft: SignupProfileDraft? = null,
    isSaving: Boolean,
    onCheckUsername: suspend (String) -> Boolean,
    onSaveProfile: (
        name: String,
        username: String,
        bio: String,
        location: String,
        website: String,
        avatarColor: String,
        isPrivate: Boolean
    ) -> Unit
) {
    val strings = LocalNabdStrings.current
    var name by remember {
        mutableStateOf(
            initialDraft?.name?.takeIf { it.isNotBlank() }
                ?: initialName.ifBlank { strings.memberFallback }
        )
    }
    var username by remember {
        mutableStateOf(
            initialDraft?.username?.takeIf { it.length >= 3 }
                ?: initialName.lowercase().replace(Regex("[^a-z0-9_]"), "").take(16).ifBlank { "nabd_user" }
        )
    }
    var bio by remember { mutableStateOf(initialDraft?.bio ?: "") }
    var location by remember { mutableStateOf(initialDraft?.location ?: "") }
    var website by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(initialDraft?.avatarColor ?: AvatarSwatches.first()) }
    var isPrivate by remember { mutableStateOf(initialDraft?.isPrivate ?: false) }

    var usernameAvailable by remember { mutableStateOf<Boolean?>(null) }
    var checkingUsername by remember { mutableStateOf(false) }

    LaunchedEffect(username) {
        val clean = username.trim().lowercase()
        if (!clean.matches(Regex("^[a-z0-9_]{3,24}$"))) {
            usernameAvailable = null
            checkingUsername = false
            return@LaunchedEffect
        }
        checkingUsername = true
        delay(350L)
        usernameAvailable = onCheckUsername(clean)
        checkingUsername = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
            Text(
                text = strings.createAccountHeadline,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.createAccountSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalNabdColors.current.mutedText
            )

            Spacer(Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MonogramAvatar(name = name, colorHex = selectedColor, size = 68.dp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.avatarAccentLabel, style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AvatarSwatches.forEach { hex ->
                            val isSelected = selectedColor == hex
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(hex))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = hex }
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Outlined.CheckCircle,
                                        contentDescription = strings.selectedColorLabel,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 60) name = it },
                label = { Text(strings.fullNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("setup_name_input")
            )

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.lowercase().filter { c -> c in 'a'..'z' || c in '0'..'9' || c == '_' }.take(24) },
                label = { Text(strings.usernameLabel) },
                prefix = { Text("@") },
                singleLine = true,
                supportingText = {
                    when {
                        checkingUsername -> Text(strings.checkingAvailability)
                        username.length < 3 -> Text(strings.minUsernameChars)
                        usernameAvailable == true -> Text(strings.usernameAvailableLabel, color = LocalNabdColors.current.repostEmerald)
                        usernameAvailable == false -> Text(strings.usernameUnavailableLabel, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("setup_username_input")
            )

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 160) bio = it },
                label = { Text("${strings.bioLabel} (${bio.length}/160)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("setup_bio_input")
            )

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { if (it.length <= 60) location = it },
                    label = { Text(strings.locationLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = website,
                    onValueChange = { if (it.length <= 120) website = it },
                    label = { Text(strings.websiteLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LocalNabdColors.current.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.privateAccountTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            strings.privateAccountDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalNabdColors.current.mutedText
                        )
                    }
                    Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    onSaveProfile(name, username, bio, location, website, selectedColor, isPrivate)
                },
                enabled = !isSaving && name.isNotBlank() && usernameAvailable == true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("complete_setup_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text(strings.getStarted, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
