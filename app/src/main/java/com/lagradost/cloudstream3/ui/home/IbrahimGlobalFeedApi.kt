package com.lagradost.cloudstream3.ui.home

import com.lagradost.cloudstream3.APIHolder
import com.lagradost.cloudstream3.HomePageResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.MainPageData
import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.newHomePageResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/**
 * A lightweight adapter that combines the first browse row from each adult provider
 * into one CloudStream homepage. Source extraction and video playback remain in the
 * upstream providers and CloudStream player.
 */
class IbrahimGlobalFeedApi : MainAPI() {
    companion object {
        const val NAME = "Ibrahim Global"
    }

    private data class SourcePage(
        val provider: MainAPI,
        val page: MainPageData
    )

    private val requestSlots = Semaphore(8)

    private val sourcePages: List<SourcePage> = APIHolder.apis.withLock {
        APIHolder.apis
            .filter { provider ->
                provider.hasMainPage && (
                    provider.sourcePlugin?.contains("AIO-Hentai", ignoreCase = true) == true ||
                    provider.supportedTypes.contains(TvType.NSFW)
                )
            }
            .mapNotNull { provider ->
                provider.mainPage.firstOrNull { it.name.isNotBlank() || it.data.isNotBlank() }
                    ?.let { SourcePage(provider, it) }
            }
    }

    override var name: String = NAME
    override var mainUrl: String = "https://github.com/AminSiddika/AIO-Hentai"
    override val lang: String = "en"
    override val supportedTypes: Set<TvType> = setOf(
        TvType.NSFW,
        TvType.Movie,
        TvType.TvSeries,
        TvType.Anime,
        TvType.AsianDrama
    )
    override val hasMainPage: Boolean
        get() = sourcePages.isNotEmpty()

    override val mainPage: List<MainPageData> = sourcePages.mapIndexed { index, source ->
        val sourceName = source.provider.name.ifBlank { "Source ${index + 1}" }
        val rowName = if (source.page.name.isBlank()) {
            sourceName
        } else {
            "$sourceName · ${source.page.name}"
        }
        MainPageData(
            name = rowName,
            data = index.toString(),
            horizontalImages = source.page.horizontalImages
        )
    }

    override val getMainPageTimeoutMs: Long?
        get() = 120_000L

    override suspend fun getMainPage(
        page: Int,
        request: MainPageRequest
    ): HomePageResponse? {
        val index = request.data.toIntOrNull() ?: return null
        val source = sourcePages.getOrNull(index) ?: return null

        return requestSlots.withPermit {
            try {
                val response = source.provider.getMainPage(
                    page,
                    MainPageRequest(
                        source.page.name,
                        source.page.data,
                        source.page.horizontalImages
                    )
                ) ?: return@withPermit null
                val items: List<SearchResponse> = response.items
                    .flatMap { it.list }
                    .distinctBy { it.url }

                if (items.isEmpty()) null
                else newHomePageResponse(request.name, items, response.hasNext)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                null
            }
        }
    }
}
