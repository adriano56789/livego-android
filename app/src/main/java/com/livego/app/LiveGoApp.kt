package com.livego.app

import android.app.Application
import com.livego.app.data.AuthStore
import com.livego.app.data.TokenStore
import com.livego.app.data.SocketManager
import com.livego.app.services.LiveGoDebug

class LiveGoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TokenStore.init(this)
        LiveGoDebug.init(this)
        LiveGoDebug.log("APP", "start")
        AuthStore.restore(this)
        SocketManager.connect(TokenStore.token, AuthStore.user.value?.id)
    }
}
