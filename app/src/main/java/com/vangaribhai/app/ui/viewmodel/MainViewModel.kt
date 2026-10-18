package com.vangaribhai.app.ui.viewmodel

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

enum class AppLanguage { EN, BN }

enum class PostState { AVAILABLE, RESERVED, COLLECTED }

enum class KycStatus { PENDING, VERIFIED }

data class Comment(
    val author: String,
    val body: String,
    val isVoiceNote: Boolean = false,
)

data class PickupOffer(
    val id: String,
    val collectorId: String,
    val offeredAmount: Int,
    val note: String,
    val pickupWindow: String,
    val isAccepted: Boolean = false,
)

data class CollectorProfile(
    val id: String,
    val name: String,
    val nidKycStatus: KycStatus,
    val rating: Double,
    val completedPickups: Int,
    val dhakaZone: String,
    val phoneNumber: String,
    val securityPin: String,
)

data class CommunityCampaign(
    val id: String,
    val hashtag: String,
    val title: String,
    val participantCount: Int,
    val countdownLabel: String,
    val description: String,
)

data class ScrapPost(
    val id: String,
    val sellerName: String,
    val title: String,
    val material: String,
    val estimatedWeightKg: Double,
    val fuzzyLocation: String,
    val distanceKm: Double,
    val state: PostState,
    val campaignHashtags: List<String>,
    val postedAgo: String,
    val comments: List<Comment>,
    val pickupOffers: List<PickupOffer>,
)

data class MarketRate(val material: String, val displayRate: String)

data class MockAppData(
    val posts: List<ScrapPost>,
    val campaigns: List<CommunityCampaign>,
    val collectors: List<CollectorProfile>,
    val marketRates: List<MarketRate>,
)

data class MainUiState(
    val role: UserRole = UserRole.SELLER,
    val language: AppLanguage = AppLanguage.EN,
    val posts: List<ScrapPost> = emptyList(),
    val campaigns: List<CommunityCampaign> = emptyList(),
    val collectors: List<CollectorProfile> = emptyList(),
    val marketRates: List<MarketRate> = emptyList(),
) {
    val usesBangla: Boolean get() = language == AppLanguage.BN
}

interface ScrapRepository {
    val data: StateFlow<MockAppData>
    fun completeHandover(postId: String, collectorId: String)
    fun acceptOffer(postId: String, offerId: String)
    fun cancelDeal(postId: String)
    fun setCollectorKycStatus(collectorId: String, status: KycStatus)
}

/** Local source for the first app slice; network and Room sources can implement [ScrapRepository]. */
class LocalMockScrapRepository : ScrapRepository {
    override val data = MutableStateFlow(
        MockAppData(
            collectors = listOf(
                CollectorProfile("kamal", "Kamal Hossain", KycStatus.VERIFIED, 4.9, 112, "Dhaka North • Badda and Mirpur", "+880 1712-345678", "4827"),
                CollectorProfile("sadia", "Sadia Recycling Co.", KycStatus.VERIFIED, 4.8, 167, "Dhaka North • Uttara corridor", "+880 1818-987654", "7361"),
            ),
            campaigns = listOf(
                CommunityCampaign(
                    id = "ewaste-drive",
                    hashtag = "#Dhaka_EWaste_Drive",
                    title = "Dhaka E-Waste Drive",
                    participantCount = 185,
                    countdownLabel = "6d 14h remaining",
                    description = "Keep batteries, cables, and old devices out of landfills.",
                ),
                CommunityCampaign(
                    id = "monsoon-cleanup",
                    hashtag = "#Monsoon_CleanUp",
                    title = "Monsoon Clean Up",
                    participantCount = 96,
                    countdownLabel = "3d 08h remaining",
                    description = "Clear recyclable packaging before the rain arrives.",
                ),
            ),
            marketRates = listOf(
                MarketRate("Newspaper", "৳30/kg"),
                MarketRate("Iron", "৳48/kg"),
                MarketRate("Plastic", "৳22/kg"),
                MarketRate("Carton", "৳18/kg"),
                MarketRate("E-Waste", "Negotiable"),
            ),
            posts = listOf(
                ScrapPost(
                    id = "dhanmondi-paper",
                    sellerName = "Nusrat Jahan",
                    title = "Newspapers and old books",
                    material = "Paper & Carton",
                    estimatedWeightKg = 28.5,
                    fuzzyLocation = "Dhanmondi • ~800m",
                    distanceKm = 0.8,
                    state = PostState.AVAILABLE,
                    campaignHashtags = listOf("#Monsoon_CleanUp", "#PaperToPurpose"),
                    postedAgo = "18 min ago",
                    comments = listOf(Comment("Nusrat", "Paper and carton are bundled separately.")),
                    pickupOffers = listOf(
                        PickupOffer("offer-1", "kamal", 720, "Can collect today after 5 PM with a digital scale.", "Today, 5:00–6:00 PM"),
                        PickupOffer("offer-1b", "sadia", 695, "I can bring reusable sacks for the carton.", "Tomorrow, 9:00–11:00 AM"),
                    ),
                ),
                ScrapPost(
                    id = "badda-plastic",
                    sellerName = "Rafi Ahmed",
                    title = "Sorted PET bottles and cans",
                    material = "Plastics",
                    estimatedWeightKg = 14.2,
                    fuzzyLocation = "Badda • ~800m",
                    distanceKm = 2.4,
                    state = PostState.AVAILABLE,
                    campaignHashtags = listOf("#Monsoon_CleanUp", "#PlasticFreeBadda"),
                    postedAgo = "42 min ago",
                    comments = listOf(Comment("Rafi", "The bottles are rinsed and bagged."), Comment("Sadia Recycling Co.", "I can take the bottles tomorrow morning.", true)),
                    pickupOffers = listOf(PickupOffer("offer-2", "sadia", 312, "Morning pickup with bKash settlement.", "Tomorrow, 8:30–10:00 AM")),
                ),
                ScrapPost(
                    id = "mirpur-iron",
                    sellerName = "Shafiq Rahman",
                    title = "Iron grill cut-offs and metal frames",
                    material = "Metals",
                    estimatedWeightKg = 46.0,
                    fuzzyLocation = "Mirpur • ~1 km",
                    distanceKm = 3.1,
                    state = PostState.RESERVED,
                    campaignHashtags = listOf("#Monsoon_CleanUp", "#ReuseMetal"),
                    postedAgo = "1 hr ago",
                    comments = listOf(Comment("Kamal Hossain", "I am on the way with a calibrated digital scale.", true)),
                    pickupOffers = listOf(PickupOffer("offer-3", "kamal", 2_208, "Pickup reserved for today at 5 PM.", "Today, 5:00–6:00 PM", isAccepted = true)),
                ),
                ScrapPost(
                    id = "uttara-ewaste",
                    sellerName = "Tania Sultana",
                    title = "Old router, keyboard, and charging cables",
                    material = "E-Waste",
                    estimatedWeightKg = 7.4,
                    fuzzyLocation = "Uttara • ~1.5 km",
                    distanceKm = 4.6,
                    state = PostState.COLLECTED,
                    campaignHashtags = listOf("#Dhaka_EWaste_Drive", "#RepairOrRecycle"),
                    postedAgo = "Yesterday",
                    comments = listOf(Comment("Sadia Recycling Co.", "Collected and weighed at the gate.")),
                    pickupOffers = listOf(PickupOffer("offer-4", "sadia", 0, "Collected after device sorting.", "Completed", isAccepted = true)),
                ),
            ),
        ),
    )

    override fun completeHandover(postId: String, collectorId: String) {
        data.value = data.value.copy(
            posts = data.value.posts.map { post ->
                if (post.id == postId && post.state == PostState.RESERVED) post.copy(state = PostState.COLLECTED) else post
            },
            collectors = data.value.collectors.map { collector ->
                if (collector.id == collectorId) collector.copy(completedPickups = collector.completedPickups + 1) else collector
            },
        )
    }

    override fun acceptOffer(postId: String, offerId: String) {
        data.value = data.value.copy(
            posts = data.value.posts.map { post ->
                if (post.id == postId && post.state == PostState.AVAILABLE) {
                    post.copy(
                        state = PostState.RESERVED,
                        pickupOffers = post.pickupOffers.map { offer -> offer.copy(isAccepted = offer.id == offerId) },
                    )
                } else post
            },
        )
    }

    override fun cancelDeal(postId: String) {
        data.value = data.value.copy(
            posts = data.value.posts.map { post ->
                if (post.id == postId && post.state == PostState.RESERVED) {
                    post.copy(state = PostState.AVAILABLE, pickupOffers = post.pickupOffers.map { it.copy(isAccepted = false) })
                } else post
            },
        )
    }

    override fun setCollectorKycStatus(collectorId: String, status: KycStatus) {
        data.value = data.value.copy(
            collectors = data.value.collectors.map { collector ->
                if (collector.id == collectorId) collector.copy(nidKycStatus = status) else collector
            },
        )
    }
}

class MainViewModel(
    private val repository: ScrapRepository = LocalMockScrapRepository(),
) : ViewModel() {
    private val _activeRole = MutableStateFlow(UserRole.SELLER)
    val activeRole: StateFlow<UserRole> = _activeRole.asStateFlow()
    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    val uiState: StateFlow<MainUiState> = combine(_activeRole, _language, repository.data) { role, language, data ->
        MainUiState(role, language, data.posts, data.campaigns, data.collectors, data.marketRates)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    fun switchRole() {
        _activeRole.value = if (_activeRole.value == UserRole.SELLER) UserRole.COLLECTOR else UserRole.SELLER
    }

    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
    }

    fun verifyHandoverPin(postId: String, pin: String): Boolean {
        val post = repository.data.value.posts.firstOrNull { it.id == postId } ?: return false
        val acceptedOffer = post.pickupOffers.firstOrNull { it.isAccepted } ?: return false
        val collector = repository.data.value.collectors.firstOrNull { it.id == acceptedOffer.collectorId } ?: return false
        return (pin == collector.securityPin).also { isVerified -> if (isVerified) repository.completeHandover(postId, collector.id) }
    }

    fun acceptCollectorOffer(postId: String, offerId: String) {
        repository.acceptOffer(postId, offerId)
    }

    fun cancelDeal(postId: String) {
        repository.cancelDeal(postId)
    }

    fun toggleCollectorKyc(collectorId: String) {
        val collector = repository.data.value.collectors.firstOrNull { it.id == collectorId } ?: return
        val newStatus = if (collector.nidKycStatus == KycStatus.VERIFIED) KycStatus.PENDING else KycStatus.VERIFIED
        repository.setCollectorKycStatus(collectorId, newStatus)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel() as T
        }
    }
}
