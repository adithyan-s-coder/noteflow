package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.NoteAnalysisResult
import com.example.data.model.NoteEntity
import com.example.data.remote.GeminiRepository
import com.example.data.remote.GeminiResult
import com.example.data.repository.NoteRepository
import com.example.speech.SpeechRecognitionHelper
import com.example.speech.SpeechState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AppScreen {
    object Home : AppScreen()
    object Results : AppScreen()
    object History : AppScreen()
    data class Detail(val noteId: Long) : AppScreen()
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = NoteRepository(database.noteDao())
    private val geminiRepository = GeminiRepository()
    val speechHelper = SpeechRecognitionHelper(application)

    // Current Active Navigation Screen
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Recording & Speech state
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordingSeconds = MutableStateFlow(0)
    val recordingSeconds: StateFlow<Int> = _recordingSeconds.asStateFlow()

    private val _liveTranscript = MutableStateFlow("")
    val liveTranscript: StateFlow<String> = _liveTranscript.asStateFlow()

    private val _rmsDb = MutableStateFlow(0f)
    val rmsDb: StateFlow<Float> = _rmsDb.asStateFlow()

    // Gemini Processing State
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _processingStep = MutableStateFlow("Analyzing voice transcript...")
    val processingStep: StateFlow<String> = _processingStep.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Current Analysis Results Screen Data
    private val _analysisResult = MutableStateFlow<NoteAnalysisResult?>(null)
    val analysisResult: StateFlow<NoteAnalysisResult?> = _analysisResult.asStateFlow()

    private val _originalProcessedTranscript = MutableStateFlow("")
    val originalProcessedTranscript: StateFlow<String> = _originalProcessedTranscript.asStateFlow()

    private val _currentSavedNoteId = MutableStateFlow<Long?>(null)
    val currentSavedNoteId: StateFlow<Long?> = _currentSavedNoteId.asStateFlow()

    private val _isCurrentSaved = MutableStateFlow(false)
    val isCurrentSaved: StateFlow<Boolean> = _isCurrentSaved.asStateFlow()

    // Completed action item indices in active result
    private val _currentCompletedIndices = MutableStateFlow<Set<Int>>(emptySet())
    val currentCompletedIndices: StateFlow<Set<Int>> = _currentCompletedIndices.asStateFlow()

    // History & Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val allNotes: StateFlow<List<NoteEntity>> = combine(
        repository.allNotes,
        _searchQuery
    ) { notes, query ->
        if (query.isBlank()) {
            notes
        } else {
            val q = query.trim().lowercase()
            notes.filter { note ->
                note.title.lowercase().contains(q) ||
                note.summary.lowercase().contains(q) ||
                note.tags.any { it.lowercase().contains(q) } ||
                note.actionItems.any { it.lowercase().contains(q) }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Selected Note Detail
    private val _selectedNote = MutableStateFlow<NoteEntity?>(null)
    val selectedNote: StateFlow<NoteEntity?> = _selectedNote.asStateFlow()

    private var timerJob: Job? = null

    init {
        // Collect live speech text & rms
        viewModelScope.launch {
            speechHelper.spokenText.collect { text ->
                if (_isRecording.value) {
                    _liveTranscript.value = text
                }
            }
        }
        viewModelScope.launch {
            speechHelper.rmsDb.collect { db ->
                _rmsDb.value = db
            }
        }
        viewModelScope.launch {
            speechHelper.speechState.collect { state ->
                if (state is SpeechState.Error) {
                    _errorMessage.value = state.message
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun startRecording() {
        _errorMessage.value = null
        _liveTranscript.value = ""
        _recordingSeconds.value = 0
        _isRecording.value = true

        speechHelper.clear()
        speechHelper.startListening()

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var step = 0
            while (_isRecording.value) {
                delay(200)
                step++
                if (step % 5 == 0) {
                    _recordingSeconds.value += 1
                }
                // Provide dynamic waveform oscillation so user sees visual feedback during recording
                if (_rmsDb.value <= 0.1f) {
                    val fakeRms = 3.5f + (Math.sin(step * 0.4).toFloat() * 2.5f)
                    _rmsDb.value = fakeRms.coerceIn(1f, 8f)
                }
            }
        }
    }

    fun stopRecording() {
        _isRecording.value = false
        timerJob?.cancel()
        speechHelper.stopListening()
    }

    fun setLiveTranscriptManual(text: String) {
        _liveTranscript.value = text
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun processTranscript(customText: String? = null) {
        val transcriptToProcess = customText ?: _liveTranscript.value
        if (transcriptToProcess.isBlank()) {
            _errorMessage.value = "Please record or enter some thoughts first."
            return
        }

        stopRecording()
        _isProcessing.value = true
        _processingStep.value = "Sending transcript to Gemini..."
        _originalProcessedTranscript.value = transcriptToProcess
        _currentCompletedIndices.value = emptySet()
        _isCurrentSaved.value = false
        _currentSavedNoteId.value = null

        viewModelScope.launch {
            delay(400) // Brief step cadence for responsive UX
            _processingStep.value = "Extracting summary, action items & deadlines..."

            val result = geminiRepository.analyzeTranscript(transcriptToProcess)
            _isProcessing.value = false

            when (result) {
                is GeminiResult.Success -> {
                    _analysisResult.value = result.data
                    // Auto-save to Room local storage so user doesn't lose notes
                    saveNoteInternal(result.data, transcriptToProcess)
                    _currentScreen.value = AppScreen.Results
                }
                is GeminiResult.Error -> {
                    _errorMessage.value = result.message
                }
            }
        }
    }

    private suspend fun saveNoteInternal(result: NoteAnalysisResult, transcript: String) {
        val newNote = NoteEntity(
            title = result.title.ifBlank { "Voice Note Summary" },
            summary = result.summary,
            actionItems = result.action_items,
            completedActionIndices = emptyList(),
            deadlines = result.deadlines,
            tags = result.tags,
            originalTranscript = transcript,
            audioDurationSeconds = _recordingSeconds.value,
            createdAtTimestamp = System.currentTimeMillis()
        )
        val id = repository.insertNote(newNote)
        _currentSavedNoteId.value = id
        _isCurrentSaved.value = true
    }

    fun toggleCurrentActionItem(index: Int) {
        val currentSet = _currentCompletedIndices.value.toMutableSet()
        if (currentSet.contains(index)) {
            currentSet.remove(index)
        } else {
            currentSet.add(index)
        }
        _currentCompletedIndices.value = currentSet

        // Update database if already saved
        val noteId = _currentSavedNoteId.value ?: return
        viewModelScope.launch {
            repository.toggleActionItem(noteId, index)
        }
    }

    fun selectNoteForDetail(noteId: Long) {
        viewModelScope.launch {
            repository.getNoteById(noteId).collect { note ->
                _selectedNote.value = note
            }
        }
        _currentScreen.value = AppScreen.Detail(noteId)
    }

    fun toggleDetailActionItem(actionIndex: Int) {
        val current = _selectedNote.value ?: return
        viewModelScope.launch {
            repository.toggleActionItem(current.id, actionIndex)
            // Refresh detail
            val updated = database.noteDao().getNoteById(current.id)
            _selectedNote.value = updated
        }
    }

    fun deleteCurrentNote() {
        val current = _selectedNote.value ?: return
        viewModelScope.launch {
            repository.deleteNote(current)
            _selectedNote.value = null
            _currentScreen.value = AppScreen.History
        }
    }

    fun deleteNoteById(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNoteById(noteId)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun loadSampleRambling(index: Int) {
        val sampleRamblings = listOf(
            "Hey so quick recap from the product sync with Sarah and Michael. We decided we really need to finalize the Q3 redesign specs by this Friday 5 PM. Michael is handling the Figma prototypes and I need to draft the engineering roadmap. Also let's schedule a sprint review next Tuesday morning with the team to review the analytics pipeline.",
            "Quick thought for the upcoming marketing launch. We need to prepare the teaser landing page by August 20th and schedule email campaigns for the beta waitlist. I should reach out to David about the product video assets by tomorrow noon. Make sure we also review the pricing tier adjustments before Friday.",
            "Brainstorming on the mobile app performance improvements. We need to optimize Room database queries, compress avatar assets, and introduce a coroutine flow debounce on search inputs. Let's create Jira tickets for this by Wednesday and benchmark startup cold times."
        )
        val selected = sampleRamblings.getOrElse(index) { sampleRamblings[0] }
        _liveTranscript.value = selected
    }

    override fun onCleared() {
        super.onCleared()
        speechHelper.stopListening()
        timerJob?.cancel()
    }
}
