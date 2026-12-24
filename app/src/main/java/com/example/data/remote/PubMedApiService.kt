package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class ESearchResponse(
    @Json(name = "esearchresult") val result: ESearchResult? = null,
)

@JsonClass(generateAdapter = true)
data class ESearchResult(
    @Json(name = "count") val count: String? = null,
    @Json(name = "idlist") val idList: List<String> = emptyList(),
    @Json(name = "querytranslation") val queryTranslation: String? = null,
)

interface PubMedApiService {
    @GET("esearch.fcgi")
    suspend fun searchArticles(
        @Query("db") db: String = "pubmed",
        @Query("retmode") retMode: String = "json",
        @Query("sort") sort: String = "pub_date",
        @Query("datetype") dateType: String = "edat",
        @Query("reldate") relDate: Int? = null,
        @Query("retmax") retMax: Int = 50,
        @Query("retstart") retStart: Int = 0,
        @Query("term") term: String,
        @Query("tool") tool: String = "OncoDigestAndroid",
    ): ESearchResponse

    @GET("efetch.fcgi")
    suspend fun fetchArticlesXml(
        @Query("db") db: String = "pubmed",
        @Query("rettype") retType: String = "abstract",
        @Query("retmode") retMode: String = "xml",
        @Query("id") ids: String,
        @Query("tool") tool: String = "OncoDigestAndroid",
    ): ResponseBody

    companion object {
        private const val BASE_URL = "https://eutils.ncbi.nlm.nih.gov/entrez/eutils/"

        fun create(): PubMedApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "OncoDigestAndroid/1.0")
                        .build()
                    chain.proceed(request)
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(PubMedApiService::class.java)
        }
    }
}
