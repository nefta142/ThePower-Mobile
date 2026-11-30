package com.thepower.app.data

import com.thepower.app.BuildConfig
import okhttp3.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object SessionCookies : CookieJar {
    private val cookies = mutableListOf<Cookie>()
    @Synchronized
    override fun saveFromResponse(url: HttpUrl, incoming: List<Cookie>) {
        incoming.forEach { c ->
            cookies.removeAll { it.name == c.name && it.domain == c.domain && it.path == c.path }; if (c.expiresAt > System.currentTimeMillis()) cookies.add(
            c
        )
        }
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        cookies.removeAll { it.expiresAt <= System.currentTimeMillis() }; return cookies.filter {
            it.matches(
                url
            )
        }
    }

    @Synchronized
    fun clear() {
        cookies.clear()
    }
}

object Network {
    val api: ApiService = Retrofit.Builder().baseUrl(BuildConfig.BASE_URL).client(
        OkHttpClient.Builder().cookieJar(SessionCookies).connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS).writeTimeout(120, TimeUnit.SECONDS).build()
    ).addConverterFactory(GsonConverterFactory.create()).build().create(ApiService::class.java)

    fun url(path: String?) =
        if (path.isNullOrBlank()) null else BuildConfig.BASE_URL.trimEnd('/') + "/" + path.trimStart(
            '/'
        )
}
