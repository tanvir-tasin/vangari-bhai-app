package com.vangaribhai.app.data.repository

import com.vangaribhai.app.ui.viewmodel.LocalMockScrapRepository
import com.vangaribhai.app.ui.viewmodel.PostState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Path
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ApiScrapPost(
    val id: String,
    val seller_id: String,
    val description: String,
    val categories: List<String>,
    val weight_range: String,
    val fuzzy_location: String,
    val status: String,
    val campaign_id: String?,
    val accepted_collector_id: String?,
    val reserved_until: String?,
    val created_at: String,
)

data class CreatePostRequest(
    val seller_id: String,
    val description: String,
    val categories: List<String>,
    val weight_range: String,
    val fuzzy_location: String,
    val exact_address_encrypted: String?,
    val campaign_id: String?,
)

data class CreateOfferRequest(
    val collector_id: String,
    val proposed_time: String,
    val offered_rate_note: String,
    val voice_note_url: String? = null,
)

data class AcceptOfferRequest(val seller_id: String)
data class VerifyPinRequest(val pin: String)
data class KycApprovalRequest(val kyc_verified: Boolean)

interface VangariApi {
    @GET("posts")
    suspend fun getPosts(): List<ApiScrapPost>

    @POST("posts")
    suspend fun createPost(@Body request: CreatePostRequest): ApiScrapPost

    @POST("posts/{postId}/offers")
    suspend fun createOffer(@Path("postId") postId: String, @Body request: CreateOfferRequest)

    @POST("posts/{postId}/accept-offer/{offerId}")
    suspend fun acceptOffer(
        @Path("postId") postId: String,
        @Path("offerId") offerId: String,
        @Body request: AcceptOfferRequest,
    ): ApiScrapPost

    @POST("posts/{postId}/verify-pin")
    suspend fun verifyPin(@Path("postId") postId: String, @Body request: VerifyPinRequest): ApiScrapPost

    @PATCH("admin/collectors/{collectorId}/verify-kyc")
    suspend fun verifyKyc(@Path("collectorId") collectorId: String, @Body request: KycApprovalRequest)
}

object FastApiClient {
    fun create(baseUrl: String = "http://10.0.2.2:8000/"): VangariApi = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(VangariApi::class.java)
}

/**
 * Network-backed repository for production. It starts with the same local mock data as
 * MainViewModel and uses it again whenever the FastAPI service is offline during a demo.
 */
class ScrapRepository(
    private val api: VangariApi = FastApiClient.create(),
    private val fallback: LocalMockScrapRepository = LocalMockScrapRepository(),
) {
    private val _posts = MutableStateFlow(fallback.data.value.posts.map(::toApiPost))
    val posts: StateFlow<List<ApiScrapPost>> = _posts.asStateFlow()

    suspend fun refreshPosts() = withContext(Dispatchers.IO) {
        _posts.value = try {
            api.getPosts()
        } catch (_: IOException) {
            fallback.data.value.posts.map(::toApiPost)
        }
    }

    private fun toApiPost(post: com.vangaribhai.app.ui.viewmodel.ScrapPost) = ApiScrapPost(
        id = post.id,
        seller_id = post.sellerName,
        description = post.title,
        categories = listOf(post.material),
        weight_range = "${post.estimatedWeightKg} kg",
        fuzzy_location = post.fuzzyLocation,
        status = post.state.name,
        campaign_id = post.campaignHashtags.firstOrNull(),
        accepted_collector_id = post.pickupOffers.firstOrNull { it.isAccepted }?.collectorId,
        reserved_until = if (post.state == PostState.RESERVED) isoTimestamp(10_800_000) else null,
        created_at = isoTimestamp(),
    )

    private fun isoTimestamp(offsetMillis: Long = 0): String = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        Locale.US,
    ).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(System.currentTimeMillis() + offsetMillis))
}
