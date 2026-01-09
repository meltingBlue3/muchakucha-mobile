package com.muchakucha.app.data.remote.interceptor

import com.muchakucha.app.data.local.TokenManager
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        // 如果收到 401 响应，清除 Token
        if (response.code == 401) {
            tokenManager.clearToken()
            // 不重试请求，让应用导航到登录页面
            return null
        }
        return null
    }
}

