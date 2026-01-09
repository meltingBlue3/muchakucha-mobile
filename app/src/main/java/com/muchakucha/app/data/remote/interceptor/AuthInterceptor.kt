package com.muchakucha.app.data.remote.interceptor

import com.muchakucha.app.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // 对于登录和注册请求，不需要添加 Token
        val url = originalRequest.url.toString()
        if (url.contains("/api/auth/login") || url.contains("/api/auth/register")) {
            return chain.proceed(originalRequest)
        }
        
        // 获取 Token 并添加到请求头
        val token = tokenManager.getToken()
        return if (!token.isNullOrEmpty()) {
            val newRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
            chain.proceed(newRequest)
        } else {
            chain.proceed(originalRequest)
        }
    }
}

