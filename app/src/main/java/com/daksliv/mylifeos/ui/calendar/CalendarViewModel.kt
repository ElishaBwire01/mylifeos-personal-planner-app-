package com.daksliv.mylifeos.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daksliv.mylifeos.data.entities.CalendarEvent
import com.daksliv.mylifeos.data.entities.ScheduledActivity
import com.daksliv.mylifeos.data.repository.CalendarRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CalendarItem(
    val id: Long,
    val date: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val title: String,
    val location: String,
    val isActivity: Boolean,
    val status: String = "",
    val event: CalendarEvent? = null,
    val activity: ScheduledActivity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(private val repo: CalendarRepository) : ViewModel() {

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _visibleMonth = MutableStateFlow(firstOfMonth(Date()))
    val visibleMonth: StateFlow<Date> = _visibleMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(iso.format(Date()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    val monthEvents: StateFlow<List<CalendarItem>> = _visibleMonth
        .flatMapLatest { month ->
            val (from, to) = monthWindow(month)
            val eventsFlow = repo.observeRange(from, to)
                .map { list -> list.map {
                    CalendarItem(it.id, it.date, it.startMinutes, it.endMinutes, it.title, it.location, false, event = it)
                } }
            val activitiesFlow = repo.observeScheduledRange(from, to)
                .map { list -> list.map {
                    CalendarItem(it.id, it.date, it.startMinutes, it.endMinutes, it.title, "", true, it.status, activity = it)
                } }
            combine(eventsFlow, activitiesFlow) { e, a ->
                (e + a).sortedWith(compareBy({ it.date }, { it.startMinutes }))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedDayEvents: StateFlow<List<CalendarItem>> = combine(
        _selectedDate, monthEvents
    ) { day, all -> all.filter { it.date == day } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setVisibleMonth(month: Date) {
        _visibleMonth.value = firstOfMonth(month)
        materializeCurrentWindow()
    }

    fun goToPreviousMonth() { setVisibleMonth(addMonths(_visibleMonth.value, -1)) }
    fun goToNextMonth() { setVisibleMonth(addMonths(_visibleMonth.value, 1)) }

    fun selectDate(dateIso: String) { _selectedDate.value = dateIso }

    fun ensureMaterialized() { materializeCurrentWindow() }

    private fun materializeCurrentWindow() {
        viewModelScope.launch {
            try {
                val (from, to) = monthWindow(_visibleMonth.value)
                val masters = repo.getSeriesMasters()
                for (m in masters) { repo.materializeSeries(m, from, to) }
            } catch (e: Exception) { }
        }
    }

    fun save(event: CalendarEvent) {
        viewModelScope.launch {
            if (event.id == 0L) repo.add(event) else repo.update(event)
        }
    }

    fun cancel(event: CalendarEvent) { viewModelScope.launch { repo.cancel(event) } }
    fun delete(event: CalendarEvent) { viewModelScope.launch { repo.delete(event) } }

    private fun firstOfMonth(d: Date): Date {
        val c = Calendar.getInstance().apply {
            time = d
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return c.time
    }

    private fun addMonths(d: Date, months: Int): Date {
        val c = Calendar.getInstance().apply { time = d; add(Calendar.MONTH, months) }
        return firstOfMonth(c.time)
    }

    private fun monthWindow(month: Date): Pair<String, String> {
        val c = Calendar.getInstance().apply {
            time = month
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val dow = c.get(Calendar.DAY_OF_WEEK)
        c.add(Calendar.DAY_OF_YEAR, -(dow - 1))
        val from = c.time
        c.add(Calendar.DAY_OF_YEAR, 41)
        val to = c.time
        return iso.format(from) to iso.format(to)
    }
}