package com.example.base_ads.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import com.example.base_ads.R
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.example.base_ads.extensions.hasNetworkConnection
import com.example.base_ads.extensions.hide
import com.example.base_ads.extensions.show
import com.example.base_ads.util.MyApp
import com.nlbn.ads.banner.BannerPlugin
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import kotlin.let
import kotlin.text.toInt


class AdsConfig {

    companion object {

        //native
        var nativeAdHome: NativeAd? = null
        var onClickNativeHome: (() -> Unit)? = null

        var nativeAdHome2: NativeAd? = null
        var onClickNativeHome2: (() -> Unit)? = null

        var nativeAll: NativeAd? = null
        var onClickNativeAll: (() -> Unit)? = null

        var nativeAdsLanguageSelect: NativeAd? = null
        var onClickNativeLanguageSelect: (() -> Unit)? = null

        var nativeAdsLanguage: NativeAd? = null

        var isFirstOpen = false
        var isLoadNativeFullSplash = true
        var isStopHome = false
        var timeLast = 0L


        fun checkInterReady(): Boolean {
            return true

        }


        fun loadNativeLanguageSelect(context: Context) {
            if (nativeAdsLanguageSelect == null) {
                Admob.getInstance().loadNativeAdFromConfig(
                    context,
                    "native_language_select",
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd?) {
                            nativeAdsLanguageSelect = nativeAd
                        }

                        override fun onAdImpression() {
                            super.onAdImpression()
                            nativeAdsLanguageSelect = null
                        }

                        override fun onAdClick() {
                            super.onAdClick()
                            onClickNativeLanguageSelect?.invoke()
                        }
                    })
            }
        }


        fun showInterAds(
            activity: Activity,
            context: Context,
            intent: Intent?,
            isFinish: Boolean,
            key: String,
            id: String?
        ) {

            if (!MyApp.getConfigBooleanWithKey(
                    context,
                    key,
                    true
                )
            ) {
                if (intent != null) {
                    activity.startActivity(intent)
                }
                if (isFinish) {
                    activity.finish()
                }
                return
            }
            if (activity.hasNetworkConnection() && ConsentHelper.getInstance(context)
                    .canRequestAds()
            ) {
                var callback = object : AdCallback() {
                    override fun onNextAction() {
                        super.onNextAction()
                        if (intent != null) {
                            activity.startActivity(intent)
                        }
                        if (isFinish) {
                            activity.finish()
                        }
                    }

                    override fun onAdFailedToLoad(p0: LoadAdError?) {
                        onNextAction()
                    }
                }

                if (Admob.getInstance().isLoadFullAds) {
                    Admob.getInstance()
                        .loadAndShowInterWithNativeFullScreenFromConfig(
                            activity,
                            id,
                            "native_full_all",
                            true,
                            callback
                        )
                } else {
                    Admob.getInstance()
                        .loadAndShowInterFromConfig(activity, id, true, callback)
                }
            } else {
                activity.startActivity(intent)
                if (isFinish) {
                    activity.finish()
                }
            }
        }


        //native
        fun loadNative(context: Context, id: String, layout: Int, view: ViewGroup) {
            if (context.hasNetworkConnection() && ConsentHelper.getInstance(context)
                    .canRequestAds()
            ) {
                try {
                    Admob.getInstance()
                        .loadNativeAdFromConfig(context, id, object : NativeCallback() {
                            override fun onNativeAdLoaded(nativeAd: NativeAd?) {
                                val adView =
                                    LayoutInflater.from(context)
                                        .inflate(layout, null) as NativeAdView
                                view.removeAllViews()
                                view.addView(adView)
                                view.show()
                                Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
                            }

                            override fun onAdFailedToLoad() {
                                view.removeAllViews()
                                view.hide()
                            }

                            override fun onAdClick() {
                                super.onAdClick()
                                loadNative(context, id, layout, view)
                            }
                        })
                } catch (e: Exception) {
                    view.removeAllViews()
                    view.hide()
                }
            } else {
                view.removeAllViews()
                view.hide()
            }
        }


        //banner
        fun loadBanner(context: Context, activity: Activity, view: ViewGroup, shimmer: ViewGroup) {
            if (!MyApp.getConfigBooleanWithKey(context, MyApp.key_is_load_banner, true)) {
                view.removeAllViews()
                return
            }
            if (context.hasNetworkConnection() && ConsentHelper.getInstance(context)
                    .canRequestAds()
            ) {
                val config = BannerPlugin.Config()
                config.defaultBannerType = BannerPlugin.BannerType.Adaptive
                val cbFetchInterval =
                    MyApp.getConfigLongWithKey(context, MyApp.key_timeReload, 999L).toInt()
                config.defaultRefreshRateSec = cbFetchInterval
                val key = Admob.getInstance().getAdItem("banner").ids[0]
                Log.d("DOAN_1", "loadBanner: $key")
                Admob.getInstance().loadBannerPluginFromConfig(
                    activity,
                    view,
                    shimmer,
                    "banner",
                    config
                )
            } else {
                view.removeAllViews()
            }

        }

        fun loadCollapsibleBannerBottom(
            context: Context,
            activity: Activity,
            view: ViewGroup? = null
        ) {
            if (!MyApp.getConfigBooleanWithKey(
                    context,
                    MyApp.key_is_load_collapsible_banner,
                    false
                )
            ) {
                view?.removeAllViews()
                return
            }
            if (context.hasNetworkConnection() && ConsentHelper.getInstance(context)
                    .canRequestAds()
            ) {
                if (view != null) {
                    Admob.getInstance().loadCollapsibleBanner(
                        activity,
                        getAdIDFromConfig("collap_banner"),
                        "bottom",
                        view,
                    )
                } else {
                    Admob.getInstance().loadCollapsibleBanner(
                        activity,
                        getAdIDFromConfig("collap_banner"),
                        "bottom"
                    )
                }

            } else {
                Log.d("DOAN_1", "loadCollapsibleBanner: false")
            }

        }

        fun loadCollapsibleBannerTop(
            context: Context,
            activity: Activity,
            view: ViewGroup? = null,
            shimmer: ViewGroup? = null
        ) {
            if (!MyApp.getConfigBooleanWithKey(
                    context,
                    MyApp.key_is_load_collapsible_banner,
                    false
                )
            ) {
                view?.removeAllViews()
                return
            }
            if (context.hasNetworkConnection() && ConsentHelper.getInstance(context)
                    .canRequestAds()
            ) {
                Admob.getInstance().loadCollapsibleBanner(
                    activity,
                    getAdIDFromConfig("collap_banner"),
                    "top", view
                )
                if (view != null) {
                    Admob.getInstance().loadCollapsibleBanner(
                        activity,
                        getAdIDFromConfig("collap_banner"),
                        "top",
                        view
                    )
                } else {
                    Admob.getInstance().loadCollapsibleBanner(
                        activity,
                        getAdIDFromConfig("collap_banner"),
                        "top"
                    )
                }
            } else {
                Log.d("DOAN_1", "loadCollapsibleBanner: false")
            }

        }

        var lastTimeResumeAdShowed = 0L
        var lastTimeInterTabAdShowed = 0L
        fun readyToShowInter(): Boolean {
            return System.currentTimeMillis() - lastTimeResumeAdShowed > 15000
        }

        fun readyToShowInterTab(): Boolean {
            return System.currentTimeMillis() - lastTimeInterTabAdShowed > 15000
        }
    }


}

fun getAdIDFromConfig(adKey: String): String {
    val adItem = Admob.getInstance().getAdItem(adKey)
    if (adItem == null) {
        return ""
    }
    return Admob.getInstance().getAdItem(adKey).ids.get(0) ?: ""
}