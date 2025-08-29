package com.example.xmen

import android.app.Application
import com.example.xmen.model.XMen
import io.realm.Realm
import io.realm.RealmConfiguration

class XMenApplication:Application() {
    override fun onCreate(){
        super.onCreate()
        Realm.init(this)
        val config=RealmConfiguration.Builder()
            .name("my-realm")
            .deleteRealmIfMigrationNeeded()
            .compactOnLaunch()
            .build()
        Realm.setDefaultConfiguration(config)
    }

}