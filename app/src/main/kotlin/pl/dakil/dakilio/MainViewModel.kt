package pl.dakil.dakilio

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.time.DayOfWeek
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pl.dakil.dakilio.core.data.repository.AppLock
import pl.dakil.dakilio.core.data.repository.LockRepository
import pl.dakil.dakilio.core.data.repository.OnboardingRepository
import pl.dakil.dakilio.core.data.repository.SettingsRepository
import pl.dakil.dakilio.core.designsystem.theme.MotionPreferences
import pl.dakil.dakilio.core.model.ProgressStyle
import pl.dakil.dakilio.core.model.ThemeMode
import pl.dakil.dakilio.core.ui.EntryDisplay

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    lockRepository: LockRepository,
    private val onboarding: OnboardingRepository,
    appLock: AppLock,
) : ViewModel() {
    // Retained across configuration changes. A real stop starts another session on return.
    private var foreground = false
    var supportDue by mutableStateOf(false)
        private set
    var showingSupport by mutableStateOf(false)
        private set

    fun onStart(fromPicker: Boolean) {
        if (foreground) return
        foreground = true
        if (fromPicker || showingSupport || supportDue) return
        viewModelScope.launch {
            try {
                supportDue = settingsRepository.recordAppOpen()
            } catch (_: IOException) {
                // A failed preference write must not block opening the journal.
            }
        }
    }

    fun onStop() {
        foreground = false
        dismissSupport()
    }

    fun showSupport() {
        if (!supportDue) return
        supportDue = false
        viewModelScope.launch {
            try {
                showingSupport = settingsRepository.claimSupportPrompt() && foreground
            } catch (_: IOException) {
                // Only display after a durable claim.
            }
        }
    }

    fun dismissSupport() {
        showingSupport = false
    }

    /** Whether the app lock covers the screen; `null` until known, so the first frame never shows the journal. */
    val locked: StateFlow<Boolean?> = appLock.locked

    /** Unlocked through recovery (a forgotten PIN): the app opens the lock settings to set a new one. */
    val recovered: StateFlow<Boolean> = appLock.recovered

    /** `FLAG_SECURE`: blank in recent apps, no screenshots. */
    val secureScreen: StateFlow<Boolean> = lockRepository.settings
        .map { it.secureScreen }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** `null` until settings are read, so the first frame already uses the chosen theme. */
    val themeMode: StateFlow<ThemeMode?> = settingsRepository.settings
        .map<_, ThemeMode?> { it.themeMode }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val showHints: StateFlow<Boolean> = settingsRepository.settings
        .map { it.showHints }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val entryDisplay: StateFlow<EntryDisplay> = settingsRepository.settings
        .map {
            EntryDisplay(
                timelineTextScale = it.timelineTextScale,
                editorTextScale = it.editorTextScale,
                previewLength = it.previewLength,
                compactTags = it.compactTags,
                tagLimit = it.tagLimit,
            )
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, EntryDisplay())

    /** Settings → Feel: haptics. */
    val haptics: StateFlow<Boolean> = settingsRepository.settings
        .map { it.haptics }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    /** Settings → Feel: rolling numbers, decorative motion and the progress bar style. */
    val motion: StateFlow<MotionPreferences> = settingsRepository.settings
        .map {
            MotionPreferences(
                animatedNumbers = it.animatedNumbers,
                decorative = it.decorativeAnimations,
                wavyProgress = it.progressStyle == ProgressStyle.Wavy,
            )
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, MotionPreferences())

    /** The first day of the week, for rows of weekdays and week views across the UI. */
    val firstDayOfWeek: StateFlow<DayOfWeek> = settingsRepository.firstDayOfWeek
        .stateIn(viewModelScope, SharingStarted.Eagerly, settingsRepository.regionFirstDayOfWeek())

    /** Whether the first-run intro is on screen; `null` until known. Decided once per launch. */
    private val _showIntro = MutableStateFlow<Boolean?>(null)
    val showIntro: StateFlow<Boolean?> = _showIntro.asStateFlow()

    init {
        viewModelScope.launch {
            val show = onboarding.shouldShowIntro()
            if (show) onboarding.markIntroStarted()
            _showIntro.value = show
        }
    }

    fun finishIntro() {
        if (_showIntro.value != true) return
        _showIntro.value = false
        viewModelScope.launch { onboarding.finishIntro() }
    }
}
