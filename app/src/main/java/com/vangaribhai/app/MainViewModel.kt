package com.vangaribhai.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class UserRole { SELLER, COLLECTOR }

enum class PostState { AVAILABLE, RESERVED, COLLECTED }

data class ScrapPost(
    val id: String,
    val title: String,
    val material: String,
    val estimatedWeightKg: Double,
    val fuzzyLocation: String,
    val distanceKm: Double,
    val state: PostState,
    val campaignHashtags: List<String>,
    val postedAgo: String,
)

data class MarketRate(val material: String, val takaPerKg: Int)

data class MainUiState(
    val role: UserRole = UserRole.SELLER,
    val usesBangla: Boolean = false,
    val posts: List<ScrapPost> = emptyList(),
    val marketRates: List<MarketRate> = emptyList(),
)

interface ScrapRepository {
    val posts: StateFlow<List<ScrapPost>>
    val marketRates: StateFlow<List<MarketRate>>
    fun markCollected(postId: String)
}

/** Temporary local source; replace with a network and Room-backed implementation later. */
class LocalMockScrapRepository : ScrapRepository {
    override val posts = MutableStateFlow(
        listOf(
            ScrapPost(
                id = "dhanmondi-paper",
                title = "Newspapers and old books",
                material = "Paper & carton",
                estimatedWeightKg = 28.5,
                fuzzyLocation = "Near Dhanmondi Lake, Road 8",
                distanceKm = 0.8,
                state = PostState.AVAILABLE,
                campaignHashtags = listOf("#CleanDhanmondi", "#PaperToPurpose"),
                postedAgo = "18 min ago",
            ),
            ScrapPost(
                id = "badda-plastic",
                title = "Sorted PET bottles and cans",
                material = "Plastic",
                estimatedWeightKg = 14.2,
                fuzzyLocation = "Badda Ulinkhan, near the main road",
                distanceKm = 2.4,
                state = PostState.AVAILABLE,
                campaignHashtags = listOf("#PlasticFreeBadda"),
                postedAgo = "42 min ago",
            ),
            ScrapPost(
                id = "mirpur-iron",
                title = "Iron grill cut-offs and metal frames",
                material = "Iron & steel",
                estimatedWeightKg = 46.0,
                fuzzyLocation = "Mirpur DOHS, Block C gate area",
                distanceKm = 3.1,
                state = PostState.RESERVED,
                campaignHashtags = listOf("#MirpurRecycles", "#ReuseMetal"),
                postedAgo = "1 hr ago",
            ),
            ScrapPost(
                id = "dhanmondi-mixed",
                title = "Cardboard, magazines, and kitchen plastic",
                material = "Mixed household scrap",
                estimatedWeightKg = 19.8,
                fuzzyLocation = "Dhanmondi 27, close to Rabindra Sarobar",
                distanceKm = 1.6,
                state = PostState.COLLECTED,
                campaignHashtags = listOf("#LakeSideCleanUp"),
                postedAgo = "Yesterday",
            ),
            ScrapPost(
                id = "mirpur-ewaste",
                title = "Old router, keyboard, and charging cables",
                material = "E-Waste",
                estimatedWeightKg = 7.4,
                fuzzyLocation = "Mirpur 10, within walking distance of the circle",
                distanceKm = 4.6,
                state = PostState.AVAILABLE,
                campaignHashtags = listOf("#EWasteDropDhaka", "#RepairOrRecycle"),
                postedAgo = "2 hr ago",
            ),
        ),
    )

    override val marketRates = MutableStateFlow(
        listOf(
            MarketRate("Newspaper", 30),
            MarketRate("Iron", 48),
            MarketRate("Plastic", 22),
        ),
    )

    override fun markCollected(postId: String) {
        posts.value = posts.value.map { post ->
            if (post.id == postId && post.state == PostState.RESERVED) post.copy(state = PostState.COLLECTED) else post
        }
    }
}

class MainViewModel(
    private val repository: ScrapRepository = LocalMockScrapRepository(),
) : ViewModel() {
    private val role = MutableStateFlow(UserRole.SELLER)
    private val usesBangla = MutableStateFlow(false)

    val uiState: StateFlow<MainUiState> = combine(
        role,
        usesBangla,
        repository.posts,
        repository.marketRates,
    ) { role, usesBangla, posts, marketRates ->
        MainUiState(role, usesBangla, posts, marketRates)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    fun switchRole() {
        role.value = if (role.value == UserRole.SELLER) UserRole.COLLECTOR else UserRole.SELLER
    }

    fun toggleLanguage() {
        usesBangla.value = !usesBangla.value
    }

    fun verifyHandoverPin(postId: String, pin: String): Boolean {
        if (pin != "4827") return false
        repository.markCollected(postId)
        return true
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel() as T
        }
    }
}

