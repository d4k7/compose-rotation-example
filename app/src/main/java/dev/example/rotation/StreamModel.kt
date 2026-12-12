package dev.example.rotation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Reading(val id: Int) {
    val value = 20 + (id * 7 % 11)
}

fun List<Reading>.append(reading: Reading) = (this + reading).takeLast(60)

class StreamModel : ViewModel() {
    private val events = MutableSharedFlow<Reading>(replay = 0)
    val ticks = events.asSharedFlow()
    private val history = MutableStateFlow<List<Reading>>(emptyList())
    val readings = history.asStateFlow()
    private val playing = MutableStateFlow(true)
    val running = playing.asStateFlow()

    init {
        viewModelScope.launch {
            var id = 0
            while (true) {
                delay(1000)
                if (playing.value) {
                    val next = Reading(++id)
                    history.update { it.append(next) }
                    events.emit(next)
                }
            }
        }
    }

    fun toggle() {
        playing.update { !it }
    }
}
