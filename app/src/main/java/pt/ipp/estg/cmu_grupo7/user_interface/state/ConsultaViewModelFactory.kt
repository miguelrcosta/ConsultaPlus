package pt.ipp.estg.cmu_grupo7.user_interface.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pt.ipp.estg.cmu_grupo7.data.repository.ConsultasRepositoryFirebase

class ConsultasViewModelFactory(
    private val repository: ConsultasRepositoryFirebase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ConsultasViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ConsultasViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
