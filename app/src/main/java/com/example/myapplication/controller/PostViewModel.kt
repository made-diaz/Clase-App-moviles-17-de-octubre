package com.example.myapplication.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.api.ApiService
import com.example.myapplication.model.Post
import com.example.myapplication.network.RetrofitProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class PostUiState (
    // creación
    val title: String = "",
    val body: String = "",
    val isCreating: Boolean = false,
    val created: Post? = null,
    val createError: String? = null,
    // listado
    val list: List<Post> = emptyList(),
    val isListLoading: Boolean = false,
    val listError: String? = null
)


class PostViewModel(): ViewModel() {
    private val api: ApiService by lazy { RetrofitProvider.create<ApiService>() }
    private val _state = MutableStateFlow(PostUiState())
    val state: StateFlow<PostUiState> = _state.asStateFlow()


    init {
        //cargarPosts()
    }

    fun onTitleChange(value: String) {
        _state.update { it.copy(title = value) }
    }

    fun onBodyChange(valor: String) {
        _state.update { it.copy(body = valor ) }
    }

    fun cargarPosts() {
        viewModelScope.launch {
            _state.update { it.copy(isListLoading = true, listError = null) }
            flow { emit(api.obtenerPost()) }
                .onEach { posts -> _state.update { it.copy(list = posts, isListLoading = false) } }
                .catch { e -> _state.update { it.copy(isListLoading = false, listError = e.message) } }
                .collect()
        }
    }


    fun crearPost() {
        val p = _state.value
        if(p.title.isBlank() || p.body.isBlank()) {
            _state.update { it.copy(createError = "Ingrese los datos") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isCreating = false) }

            try {
                val nuevoPost = Post(userId = 1, title = p.title, body = p.body)
                val creado = api.crearPost(nuevoPost)

                _state.update { it.copy(created = creado) }
            } catch (ex: Exception) {
                _state.update { it.copy(isCreating =  false, createError = ex.message) }
            }
        }
    }

}