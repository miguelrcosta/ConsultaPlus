package pt.ipp.estg.cmu_grupo7.user_interface.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pt.ipp.estg.cmu_grupo7.data.repository.ConsultasRepositoryFirebase
import pt.ipp.estg.cmu_grupo7.data.local.toDomain
import pt.ipp.estg.cmu_grupo7.domain.Consulta

class ConsultasViewModel(
    private val repository: ConsultasRepositoryFirebase
) : ViewModel() {

    private var syncStarted = false

    val consultas: StateFlow<List<Consulta>> =
        repository.getAll()
            .map { list -> list.map { it.toDomain() } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun ensureSyncStarted() {
        if (!syncStarted) {
            repository.startSync(viewModelScope)
            syncStarted = true
        }
    }

    fun adicionarConsulta(consulta: Consulta) {
        viewModelScope.launch {
            repository.addOrUpdate(consulta)
        }
    }

    fun cancelarConsulta(id: String) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun remarcarConsulta(id: String, novaData: String, novaHora: String) {
        val atual = consultas.value.firstOrNull { it.id == id } ?: return
        val alterada = atual.copy(data = novaData, hora = novaHora)

        viewModelScope.launch {
            repository.addOrUpdate(alterada)
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopSync()
    }
}
