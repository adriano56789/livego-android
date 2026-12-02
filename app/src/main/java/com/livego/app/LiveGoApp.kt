package com.livego.app

import android.app.Application
import com.livego.app.data.AuthStore
import com.livego.app.data.TokenStore
import com.livego.app.data.SocketManager

class LiveGoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TokenStore.init(this)
        AuthStore.restore(this)
        SocketManager.connect(TokenStore.token, AuthStore.user.value?.id)
    }
}
