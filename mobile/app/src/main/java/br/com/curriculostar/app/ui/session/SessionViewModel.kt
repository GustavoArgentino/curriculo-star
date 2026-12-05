package br.com.curriculostar.app.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.curriculostar.app.data.session.SessionState
import br.com.curriculostar.app.data.session.SessionStore
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SessionViewModel(private val sessionStore: SessionStore) : ViewModel() {

	val state: StateFlow<SessionState> = sessionStore.state

	fun signOut() {
		viewModelScope.launch { sessionStore.signOut() }
	}
}
