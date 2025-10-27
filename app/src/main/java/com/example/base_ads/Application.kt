package com.example.base_ads

import android.content.Intent
import android.util.Log
import com.example.base_ads.ui.splash.SplashActivity
import com.example.base_ads.util.AdsConfig
import com.example.base_ads.util.MyApp
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.AdsApplication
import com.nlbn.ads.util.AppOpenManager
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class Application : AdsApplication() {

    override fun onCreate() {
        super.onCreate()
        AppOpenManager.getInstance().disableAppResumeWithActivity(SplashActivity::class.java)
        FirebaseApp.initializeApp(this)
        AppOpenManager.getInstance().setResumeCallback(object : AdCallback() {
            override fun onAdClosed() {
                super.onAdClosed()
                AdsConfig.lastTimeResumeAdShowed = System.currentTimeMillis()
            }
        })
    }

    override fun enableAdsResume(): Boolean = true
    override fun getKeyRemoteIntervalShowInterstitial(): String? = "interval_show_interstitial"

    override fun getListTestDeviceId(): List<String?>? = null

    override fun getVersionCode(): Int {
        return BuildConfig.VERSION_CODE
    }

    override fun getIntentOpenNotification(): Intent? {
        return Intent(applicationContext, SplashActivity::class.java)
    }

    override fun buildDebug(): Boolean = BuildConfig.DEBUG

    override fun getResumeAdId(): String {
        try {
            val resumeAd = Admob.getInstance().getAdItem("open_ads")
            return if (resumeAd != null) resumeAd.ids[0] else ""
        }catch (e:Exception){
            return ""
        }
    }


}