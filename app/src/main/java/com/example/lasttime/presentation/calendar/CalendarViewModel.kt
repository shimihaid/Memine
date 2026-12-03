package com.example.lasttime.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasttime.data.repository.CalendarRepository
import com.example.lasttime.domain.model.Holiday
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🐥 O Cérebro do Calendário!
 * Este cérebro busca os feriados nacionais na internet (ou na lista de emergência)
 * e entrega a lista prontinha para o calendário desenhar na tela!
 */
class CalendarViewModel(
    private val calendarRepository: CalendarRepository
) : ViewModel() {

    // 🌊 O riozinho de feriados do ano escolhido
    private val _holidays = MutableStateFlow<List<Holiday>>(emptyList())
    val holidays: StateFlow<List<Holiday>> = _holidays.asStateFlow()

    // Indica se está buscando na internet no momento
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** Pede ao entregador (Repositório) para buscar os feriados de um ano específico */
    fun loadHolidaysForYear(year: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _holidays.value = calendarRepository.getHolidaysForYear(year)
            _isLoading.value = false
        }
    }
}
