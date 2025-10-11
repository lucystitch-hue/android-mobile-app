package com.imt.test.data.network.repository

import com.imt.test.common.Constants
import com.imt.test.domain.BaseNewsRepository
import com.imt.test.domain.models.NewsDomainModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import okio.use
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

class NewsRepository @Inject constructor(
    private val externalScope: CoroutineScope,
    private val xmlParser: NewsXmlParser
) : BaseNewsRepository {

    override suspend fun fetchNews(maxValue: Int): List<NewsDomainModel>? {
        val url = URL(Constants.NEWS_RSS)
        val result = externalScope.async(Dispatchers.IO) {
            try {
                val inputStream = (url.openConnection() as? HttpURLConnection)?.run {
                    readTimeout = 10000
                    connectTimeout = 15000
                    requestMethod = "GET"
                    doInput = true
                    // Starts the query.
                    connect()
                    inputStream
                }
                if (inputStream == null) null
                else {
                    val result = inputStream.use { stream ->
                        xmlParser.parse(stream, maxValue)
                    }
                    result.map { news ->
                        NewsDomainModel(
                            date = news.date,
                            title = news.title,
                            description = news.description,
                            link = news.link
                        )
                    }
                }
            } catch (_: Exception) {
                null
            }
        }
        return result.await()
    }
}