package com.daksliv.mylifeos.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.entities.CalendarEvent
import com.daksliv.mylifeos.data.repository.CalendarRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(private val repo: CalendarRepository) : ViewModel() {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // First day of the currently visible month
    private val _visibleMonth = MutableStateFlow(firstOfMonth(Date()))
    val visibleMonth: StateFlow<Date> = _visibleMonth.asStateFlow()

    // Currently selected day (ISO string)
    private val _selectedDate = MutableStateFlow(iso.format(Date()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Events for the visible 6-week window (for grid indicators + day list)
    val monthEvents: StateFlow<List<CalendarEvent>> = _visibleMonth
        .flatMapLatest { month ->
            val (from, to) = monthWindow(month)
            repo.observeRange(from, to)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Events for the selected day only (for the day-detail list)
    val selectedDayEvents: StateFlow<List<CalendarEvent>> = combine(
        _selectedDate, monthEvents
    ) { day, all -> all.filter { it.date == day && !it.cancelled } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // NOTE: materialization is triggered by the screen via ensureMaterialized()
    // after first frame, so it does not block first composition.

    fun ensureMaterialized() {
        materializeCurrentWindow()
    }

    fun setVisibleMonth(month: Date) {
        _visibleMonth.value = firstOfMonth(month)
        materializeCurrentWindow()
    }

    fun goToPreviousMonth() {
        setVisibleMonth(addMonths(_visibleMonth.value, -1))
    }

    fun goToNextMonth() {
        setVisibleMonth(addMonths(_visibleMonth.value, 1))
    }

    fun selectDate(dateIso: String) {
        _selectedDate.value = dateIso
    }

    /**
     * Materialize all series occurrences whose mask matches a day in the
     * currently visible 6-week window. Idempotent: repository checks for
     * existing occurrences before inserting.
     */
    private fun materializeCurrentWindow() {
        viewModelScope.launch {
            val (from, to) = monthWindow(_visibleMonth.value)
            val masters = repo.getSeriesMasters()
            for (m in masters) {
                repo.materializeSeries(m, from, to)
            }
        }
    }

    fun save(event: CalendarEvent) {
        viewModelScope.launch {
            if (event.id == 0L) repo.add(event) else repo.update(event)
        }
    }

    fun cancel(event: CalendarEvent) {
        viewModelScope.launch { repo.cancel(event) }
    }

    fun delete(event: CalendarEvent) {
        viewModelScope.launch { repo.delete(event) }
    }

    // -------- helpers --------

    private fun firstOfMonth(d: Date): Date {
        val c = Calendar.getInstance().apply {
            time = d
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return c.time
    }

    private fun addMonths(d: Date, months: Int): Date {
        val c = Calendar.getInstance().apply { time = d; add(Calendar.MONTH, months) }
        return firstOfMonth(c.time)
    }

    /** Returns [from, to] covering the 6-week grid: Sunday before the 1st through Saturday after the last day. */
    private fun monthWindow(month: Date): Pair<String, String> {
        val c = Calendar.getInstance().apply {
            time = month
            set(Calendar.DAY_OF_MONTH, 1)
        }
        // Move back to Sunday of that week
        val dow = c.get(Calendar.DAY_OF_WEEK) // Sun=1 .. Sat=7
        c.add(Calendar.DAY_OF_YEAR, -(dow - 1))
        val from = c.time
        c.add(Calendar.DAY_OF_YEAR, 41) // 6 weeks * 7 - 1
        val to = c.time
        return iso.format(from) to iso.format(to)
    }
}