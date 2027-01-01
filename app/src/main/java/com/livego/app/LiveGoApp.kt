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
        com.livego.app.ui.screens.i18n.WebI18n.init(this)
        com.livego.app.services.LiveKitLiveService.INSTANCE.init(this)
        SocketManager.connect(TokenStore.token, AuthStore.user.value?.id)
    }
}
