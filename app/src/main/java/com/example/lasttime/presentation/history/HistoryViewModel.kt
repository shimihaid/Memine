package com.example.lasttime.presentation.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasttime.data.repository.ActivityRepository
import com.example.lasttime.domain.model.Activity
import com.example.lasttime.domain.model.KanbanTask
import com.example.lasttime.presentation.navigation.Routes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * 🐥 O que são os Estados da Tela de Histórico?
 * Diz para a tela se ela deve mostrar a roda girando (Loading),
 * uma mensagem de erro (Error) ou as tarefas e post-its prontos (Success)!
 */
sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data class Success(
        val activities: List<Activity>,
        val selected: Activity?,
        val dates: List<LocalDate>,
        val kanbanTasks: List<KanbanTask> = emptyList()
    ) : HistoryUiState
    data class Error(val message: String) : HistoryUiState
}

/**
 * 🐥 O Cérebro do Histórico & Kanban!
 * Este cérebro escuta o "riozinho" (Flow) de tarefas salvas e entrega para a tela
 * exatamente os carimbos de datas e os post-its do Kanban da tarefa que você selecionou!
 */
class HistoryViewModel(
    private val repository: ActivityRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Guarda qual tarefinha você clicou na tela (vem pelo link da rota ou seleciona a primeira)
    private val selectedId = MutableStateFlow(savedStateHandle.get<Long>(Routes.ARG_ACTIVITY_ID))

    // 🌊 O Riozinho Principal (Flow) que combina as tarefas e a seleção do usuário em tempo real!
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HistoryUiState> =
        combine(repository.observeActivities(), selectedId) { activities, id -> activities to id }
            .flatMapLatest { (activities, id) -> historyFor(activities, id) }
            .catch { emit(HistoryUiState.Error("Não foi possível carregar o histórico.")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState.Loading)

    /** Quando o usuário clica em outra tarefinha no carrossel de cima */
    fun onSelectActivity(id: Long) {
        selectedId.value = id
    }

    /** Quando o usuário adiciona um novo post-it no Kanban */
    fun addKanbanTask(activityId: Long, title: String) {
        viewModelScope.launch {
            try {
                repository.addKanbanTask(activityId, title)
            } catch (e: Exception) {
                // Erro tratado
            }
        }
    }

    /** Quando o usuário move o post-it (Pendente -> Em andamento -> Concluído) */
    fun updateKanbanTaskStatus(taskId: Long, activityId: Long, newStatus: String) {
        viewModelScope.launch {
            try {
                repository.updateKanbanTaskStatus(taskId, activityId, newStatus)
            } catch (e: Exception) {
                // Erro tratado
            }
        }
    }

    /** Quando o usuário joga o post-it no lixo */
    fun deleteKanbanTask(taskId: Long) {
        viewModelScope.launch {
            try {
                repository.deleteKanbanTask(taskId)
            } catch (e: Exception) {
                // Erro tratado
            }
        }
    }

    // 🌊 Junta o riozinho de datas de carimbo com o riozinho de post-its do Kanban!
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun historyFor(activities: List<Activity>, id: Long?): Flow<HistoryUiState> {
        if (activities.isEmpty()) {
            return flowOf(HistoryUiState.Success(emptyList(), null, emptyList(), emptyList()))
        }
        val selected = if (id == null) activities.first() else activities.firstOrNull { it.id == id }
        if (selected == null) {
            return flowOf(HistoryUiState.Error("Atividade não encontrada."))
        }
        return combine(
            repository.observeHistory(selected.id),
            repository.observeKanbanTasks(selected.id)
        ) { dates, kanbanTasks ->
            HistoryUiState.Success(activities, selected, dates, kanbanTasks)
        }
    }
}
