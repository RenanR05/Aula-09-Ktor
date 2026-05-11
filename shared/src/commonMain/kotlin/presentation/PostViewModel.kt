package presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import data.model.Post
import data.network.PostApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostViewModel : ViewModel() {
    private val apiService = PostApiService()

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _userIdFilter = MutableStateFlow("")
    val userIdFilter: StateFlow<String> = _userIdFilter.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var currentPage = 1
    private val pageLimit = 10
    private var hasMore = true

    init {
        loadPosts(reset = true)
    }

    fun onUserIdFilterChange(value: String) {
        _userIdFilter.value = value
        loadPosts(reset = true)
    }

    fun loadNextPage() {
        if (!isLoading.value && hasMore && _errorMessage.value == null) {
            loadPosts(reset = false)
        }
    }

    fun retry() {
        _errorMessage.value = null
        loadPosts(reset = false)
    }

    private fun loadPosts(reset: Boolean) {
        if (reset) {
            currentPage = 1
            hasMore = true
            _posts.value = emptyList()
            _errorMessage.value = null
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = _userIdFilter.value.toIntOrNull()
                val result = apiService.getPosts(currentPage, pageLimit, userId)
                
                result.onSuccess { data ->
                    if (reset) {
                        _posts.value = data
                    } else {
                        _posts.value = _posts.value + data
                    }

                    hasMore = data.size == pageLimit
                    if (hasMore) {
                        currentPage++
                    }
                    _errorMessage.value = null
                }.onFailure { exception ->
                    _errorMessage.value = exception.message
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao processar dados: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
