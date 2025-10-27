package com.example.base_ads.ui.language

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import com.example.base_ads.R
import com.example.base_ads.base.BaseActivity
import com.example.base_ads.databinding.ActivityLanguageBinding
import com.example.base_ads.extensions.hasNetworkConnection
import com.example.base_ads.extensions.show
import com.example.base_ads.ui.intro.IntroActivity
import com.example.base_ads.ui.main.MainActivity
import com.example.base_ads.util.AdsConfig
import com.example.base_ads.util.MyApp
import com.example.base_ads.util.MyKey
import com.example.base_ads.util.SystemUtil
import com.example.base_ads.util.SystemUtil.getLocalizedContext
import com.example.base_ads.util.getAdIDFromConfig
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import com.nlbn.ads.util.NativeFullscreenDialog
import dagger.hilt.android.AndroidEntryPoint
import java.util.Arrays
import java.util.Locale
import kotlin.collections.indices
import kotlin.jvm.java
import kotlin.text.isNotEmpty
import kotlin.toString

@AndroidEntryPoint
class LanguageActivity : BaseActivity<ActivityLanguageBinding>(), IClickLanguage {
    private var adapter: LanguageAdapter? = null
    private var model: LanguageModel = LanguageModel()
    private var sharedPreferences: SharedPreferences? = null
    private var fromSplash = false
    private var showAds = true
    private var langDefault =
        arrayOf(
            "hi",
            "pt",
            "es",
            "ro",
            "fr",
            "de",
            "nl",
            "it",
            "zh",
            "ar",
            "phi",
            "tr",
            "pt-BR",
            "zh-CN",
            "zh-TW",
            "bn",
            "ru",
            "ja",
            "ko",
            "in"
        )
    var list1 = mutableListOf<LanguageModel>()
    var codeLang: String = ""
    var codeChoose: String = ""

    override fun setBinding(layoutInflater: LayoutInflater): ActivityLanguageBinding {
        return ActivityLanguageBinding.inflate(layoutInflater)
    }

    override fun initView() {
        sharedPreferences = getSharedPreferences("MY_PRE", MODE_PRIVATE)
        initData()
    }

    override fun viewListener() {

    }

    override fun dataObservable() {
    }

    private fun initData() {
        fromSplash = intent.getBooleanExtra(FROM_SPLASH, false)

        if (intent.getBooleanExtra(FROM_SPLASH, false)) {
            getDeviceLang()
            binding.ivBack.visibility = View.INVISIBLE
            binding.ivDone.isEnabled = false
            binding.ivDone.alpha = 0.1F
//            loadNativeLanguageStart()
            if (ConsentHelper.getInstance(this).canRequestAds()) {
                if (!intent.getBooleanExtra("isLoadNativeFullSplash", false)) {
                    loadNativeFullSplash()
                }

                loadAdsNativeLanguageSelectFirst()

                Handler(Looper.getMainLooper()).postDelayed({
                    pushAdsToViewLangFirst()
                }, 2000)

            }
            list1 = setLanguageDefault1(this)
            if (MyApp.isFirstTime(this@LanguageActivity)) {
//                MyApp.forceFirstTime(this@LanguageActivity)
                val deviceSystemCodeLang =
                    Resources.getSystem().configuration.locales.get(0);

                val adjustedLanguageCode = when (deviceSystemCodeLang.language) {
                    "zh" -> "zh-CN"
                    "pt" -> "pt-BR"
                    else -> deviceSystemCodeLang.language
                }
                codeLang = adjustedLanguageCode

//                selectOnClickFist()
                SystemUtil.setLocale(this)
            } else {
                codeLang = SystemUtil.getPreLanguage(this).toString()
            }

            arrangeLanguages()
        } else {
            codeLang = SystemUtil.getPreLanguage(this).toString()
            binding.ivBack.visibility = View.VISIBLE
            loadNativeLanguageSetting()
            list1 = setLanguageDefault(this, sharedPreferences!!)
        }
        binding.ivBack.setOnClickListener {
            finish()
        }

        adapter = LanguageAdapter(this, list1, this)
        if (!fromSplash) {
            adapter?.setSelectLanguage1()
        }
        binding.rclLanguage.adapter = adapter

    }

    private fun loadNativeFullSplash() {
        if (hasNetworkConnection() && ConsentHelper.getInstance(this)
                .canRequestAds() && Admob.getInstance().isLoadFullAds &&
            AdsConfig.isLoadNativeFullSplash && MyApp.getConfigBooleanWithKey(
                this@LanguageActivity,
                MyApp.key_is_load_inter_splash,
                true
            )
        ) {
            Admob.getInstance()
                .loadNativeAdFromConfig(
                    this@LanguageActivity,
                    "native_full_splash",
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd?) {
                            if (isDestroyed || isFinishing) return
                            runOnUiThread {
                                val nativeFullSplashDialog =
                                    NativeFullscreenDialog(this@LanguageActivity, nativeAd) {
                                        AdsConfig.loadNativeLanguageSelect(this@LanguageActivity)
                                    }
                                nativeFullSplashDialog.show()
                            }
                        }
                    })
        }
    }

    private fun loadAdsNativeLanguageSelectFirst() {
        if (hasNetworkConnection() && ConsentHelper.getInstance(this).canRequestAds() &&
            MyApp.getConfigBooleanWithKey(this, MyApp.key_is_load_native_lang_selected, false)
        ) {
            Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
                this,
                getAdIDFromConfig("native_language_select")  ,
                object : NativeCallback() {
                    override fun onNativeAdLoaded(nativeAd: NativeAd) {
                        try {
                            val adView = if (Admob.getInstance().isLoadFullAds) {
                                LayoutInflater.from(this@LanguageActivity)
                                    .inflate(
                                        R.layout.ads_native_language_new_full,
                                        null
                                    ) as NativeAdView
                            } else {
                                LayoutInflater.from(this@LanguageActivity)
                                    .inflate(
                                        R.layout.ads_native_language_new,
                                        null
                                    ) as NativeAdView
                            }
                            binding.frAds.removeAllViews()
                            binding.frAds.addView(adView)
                            Admob.getInstance()
                                .pushAdsToViewCustom(nativeAd, adView)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    override fun onAdFailedToLoad() {
                        super.onAdFailedToLoad()
                        binding.frAds.removeAllViews()
                    }
                }
            )
        } else {
            binding.frAds.removeAllViews()
        }
    }

    private fun pushAdsToViewLangFirst() {
        if (hasNetworkConnection() && ConsentHelper.getInstance(this)
                .canRequestAds() && MyApp.getConfigBooleanWithKey(
                this@LanguageActivity,
                MyApp.key_is_load_native_language,
                true
            )
        ) {
            binding.frAds.visibility = View.VISIBLE
            if (AdsConfig.nativeAdsLanguage != null) {
                val adView = if (Admob.getInstance().isLoadFullAds) {
                    LayoutInflater.from(this@LanguageActivity)
                        .inflate(
                            R.layout.ads_native_language_new_full,
                            null
                        ) as NativeAdView
                } else {
                    LayoutInflater.from(this@LanguageActivity)
                        .inflate(
                            R.layout.ads_native_language_new,
                            null
                        ) as NativeAdView
                }
                binding.frAds.removeAllViews()
                binding.frAds.addView(adView)
                Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeAdsLanguage, adView)
            } else {
                loadAdsNativeLanguageFirst()
            }
        } else {
            binding.frAds.visibility = View.GONE
            binding.frAds.removeAllViews()
        }
    }

    private fun loadAdsNativeLanguageFirst() {
        if (MyApp.getConfigBooleanWithKey(
                this@LanguageActivity,
                MyApp.key_is_load_native_language,
                true
            )
        ) {
            if (AdsConfig.nativeAdsLanguage != null) {
                try {
                    val adView = if (Admob.getInstance().isLoadFullAds) {
                        LayoutInflater.from(this@LanguageActivity)
                            .inflate(
                                R.layout.ads_native_language_new_full,
                                null
                            ) as NativeAdView
                    } else {
                        LayoutInflater.from(this@LanguageActivity)
                            .inflate(
                                R.layout.ads_native_language_new,
                                null
                            ) as NativeAdView
                    }
                    binding.frAds.removeAllViews()
                    binding.frAds.addView(adView)
                    Admob.getInstance().pushAdsToViewCustom(AdsConfig.nativeAdsLanguage, adView)
                } catch (e: Exception) {
                    e.printStackTrace()
                    binding.frAds.removeAllViews()

                }
            } else {
                Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
                    this,
                    Admob.getInstance().getAdItem("native_language").ids[0],
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd) {
                            try {
                                val adView = if (Admob.getInstance().isLoadFullAds) {
                                    LayoutInflater.from(this@LanguageActivity)
                                        .inflate(
                                            R.layout.ads_native_language_new_full,
                                            null
                                        ) as NativeAdView
                                } else {
                                    LayoutInflater.from(this@LanguageActivity)
                                        .inflate(
                                            R.layout.ads_native_language_new,
                                            null
                                        ) as NativeAdView
                                }
                                binding.frAds.removeAllViews()
                                binding.frAds.addView(adView)
                                Admob.getInstance()
                                    .pushAdsToViewCustom(nativeAd, adView)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }

                        override fun onAdFailedToLoad() {
                            super.onAdFailedToLoad()
                            binding.frAds.removeAllViews()
                        }
                    }
                )
            }


        } else {
            binding.frAds.removeAllViews()
            binding.frAds.visibility = View.GONE
        }
    }


    fun getDeviceLang() {

        val deviceSystemCodeLang = Resources.getSystem().configuration.locales[0]
        val adjustedLanguageCode = when (deviceSystemCodeLang.language) {
            "zh" -> "zh-CN"
            "pt" -> "pt-BR"
            else -> deviceSystemCodeLang.language
        }
        codeLang = if (MyApp.isFirstTime(this@LanguageActivity)) {
            adjustedLanguageCode
        } else {
            SystemUtil.getPreLanguage(baseContext).toString()
        }

        val localizedContext = getLocalizedContext(this@LanguageActivity, codeLang)
        binding.tvLang.text = localizedContext.getString(R.string.language)
        binding.tvLangSub.text =
            localizedContext.getString(R.string.please_select_language_to_continue)

    }

    private fun selectOnClick() {
        if (codeLang.isNotEmpty()) {
            getSharedPreferences("MY_PRE", MODE_PRIVATE)
                .edit()
                .putBoolean("openLanguage", true)
                .apply()

            if (codeLang == "en") {
                codeLang = "en"
                SystemUtil.saveLocale(baseContext, codeLang)
            } else if (!Arrays.asList<String>(*langDefault).contains(codeLang)) {
                codeChoose = SystemUtil.getPreLanguage(baseContext).toString()
                codeLang = codeChoose
                SystemUtil.saveLocale(baseContext, codeLang)
            } else {
                SystemUtil.saveLocale(baseContext, codeLang)
            }

            val editor = getSharedPreferences("MY_PRE", MODE_PRIVATE).edit()
            editor.putBoolean("nativeLanguage", true)
            editor.apply()
            startMainOrTur()
            MyKey.setKeyFirst(this@LanguageActivity, MyKey.Key_first_language, true)

        }
    }

    fun arrangeLanguages() {
        val deviceSystemCodeLang = Resources.getSystem().configuration.locales[0]


        val adjustedLanguageCode = when (deviceSystemCodeLang.language) {
            "zh" -> "zh-CN"
            "pt" -> "pt-BR"
            else -> deviceSystemCodeLang.language
        }

        var codeLang = if (MyApp.isFirstTime(this@LanguageActivity)) {
            adjustedLanguageCode
        } else {
            SystemUtil.getPreLanguage(baseContext).toString()
        }

        var englishModel: LanguageModel? = null
        for (lang in list1) {
            if (lang.isoLanguage == "en") {
                englishModel = lang
                break
            }
        }

        var systemLangModel: LanguageModel? = null
        for (lang in list1) {
            if (lang.isoLanguage == codeLang) {
                systemLangModel = lang
                break
            }
        }

        if (systemLangModel != null) {
            list1.remove(systemLangModel)
            list1.add(3, systemLangModel)
        } else if (englishModel != null) {
            list1.remove(englishModel)
            list1.add(3, englishModel)
        }

        if (adapter != null) {
            adapter?.notifyDataSetChanged()
        }
    }


    fun ivDone(v: View) {
        if (MyApp.isFirstTime(this@LanguageActivity)) {
            MyApp.forceFirstTime(this@LanguageActivity)
        }
        selectOnClick()
        SystemUtil.setLocale(this)

    }

    private fun startMainOrTur() {
        try {
            if (intent.getBooleanExtra(FROM_SPLASH, false)) {
                startActivity(IntroActivity::class.java)
                finish()
            } else {
                if (Admob.getInstance().isLoadFullAds) {
                    startActivity(MainActivity::class.java)
                    finishAffinity()
                } else {
                    startActivity(MainActivity::class.java)
                    finishAffinity()
                }

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startActivity(activity: Class<*>, bundle: Bundle? = null) {
        val intent = Intent(this, activity)
        intent.putExtras(bundle ?: Bundle())
        startActivity(intent)
    }


    companion object {
        const val FROM_SPLASH = "from_splash"
        fun newIntent(context: Context, fromSplash: Boolean = false): Intent {
            val intent = Intent(context, LanguageActivity::class.java)
            intent.putExtra(FROM_SPLASH, fromSplash)
            if (fromSplash) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            return intent
        }

    }

    private fun loadNativeLanguageStart() {
        var adsID = Admob.getInstance().getAdItem("native_language").ids[0]

        if (!MyApp.getConfigBooleanWithKey(
                this@LanguageActivity,
                MyApp.key_is_load_native_language,
                true
            )
        ) {
            binding.frAds.removeAllViews()
            return
        }
        if (Admob.getInstance().isLoadFullAds) {
            AdsConfig.loadNative(
                this@LanguageActivity,
                adsID,
                R.layout.ads_native_language_new_full,
                binding.frAds
            )
        } else {
            AdsConfig.loadNative(
                this@LanguageActivity,
                adsID,
                R.layout.ads_native_language_new,
                binding.frAds
            )
        }


    }

    private fun loadNativeLanguageSetting() {
        if (!MyApp.getConfigBooleanWithKey(
                this@LanguageActivity,
                MyApp.key_is_load_native_language3,
                true
            )
        ) {
            binding.frAds.removeAllViews()
            return
        }
        AdsConfig.loadNative(
            this@LanguageActivity,
            "native_language3",
            R.layout.ads_native_lang,
            binding.frAds
        )
    }

    private fun loadAdsNativeLanguageSelect() {

        if (hasNetworkConnection() && ConsentHelper.getInstance(this).canRequestAds() &&
            MyApp.getConfigBooleanWithKey(this, MyApp.key_is_load_native_lang_selected, true)
        ) {
            Log.d("LOAD_NATIVE", "Conditions passed, calling loadNativeAdWithAutoReloadWhenClick")
            if (AdsConfig.nativeAdsLanguageSelect != null) {
                binding.frAds.show()
                Log.d(
                    "ntt",
                    "Before loadAdsNativeLangInSplash: ${AdsConfig.nativeAdsLanguageSelect}"
                )
                val adView = if (Admob.getInstance().isLoadFullAds) {
                    LayoutInflater.from(this@LanguageActivity)
                        .inflate(R.layout.ads_native_language_new_full, null)
                } else {
                    LayoutInflater.from(this@LanguageActivity)
                        .inflate(R.layout.ads_native_language_new, null)
                }

                val nativeAdView = adView as NativeAdView
                binding.frAds.removeAllViews()
                binding.frAds.addView(adView)

                Admob.getInstance()
                    .pushAdsToViewCustom(AdsConfig.nativeAdsLanguageSelect, nativeAdView)

                Log.d("ntt", "After loadAdsNativeLangInSplash: ")

            } else {
                binding.frAds.show()
                Admob.getInstance().loadNativeAdWithAutoReloadWhenClick(
                    this,
                    Admob.getInstance().getAdItem("native_language_select").ids[0],
                    object : NativeCallback() {
                        override fun onNativeAdLoaded(nativeAd: NativeAd) {
                            val adView = if (Admob.getInstance().isLoadFullAds) {
                                LayoutInflater.from(this@LanguageActivity)
                                    .inflate(R.layout.ads_native_language_new_full, null)
                            } else {
                                LayoutInflater.from(this@LanguageActivity)
                                    .inflate(R.layout.ads_native_language_new, null)
                            }
                            val nativeAdView = adView as NativeAdView
                            binding.frAds.removeAllViews()
                            binding.frAds.addView(adView)

                            Admob.getInstance().pushAdsToViewCustom(nativeAd, nativeAdView)

                        }

                        override fun onAdFailedToLoad() {
                            binding.frAds.removeAllViews()
                        }
                    }
                )
            }

        } else {
            Log.d("LOAD_NATIVE", "Conditions failed, hiding or skipping")
            binding.frAds.removeAllViews()
            binding.frAds.visibility = View.GONE
        }
    }

    override fun onClick(data: LanguageModel) {
        adapter?.setSelectLanguage(data)
//        model = data
        codeLang = data.isoLanguage

        if (fromSplash) {
            val localizedContext = getLocalizedContext(this@LanguageActivity, data.isoLanguage)
            binding.tvLang.text = localizedContext.getString(R.string.language)
            binding.tvLangSub.text =
                localizedContext.getString(R.string.please_select_language_to_continue)

            binding.ivDone.isEnabled = true
            binding.ivDone.alpha = 1F
            if (showAds) {
                showAds = false
                loadAdsNativeLanguageSelect()
                AdsConfig.onClickNativeLanguageSelect = {
                    loadAdsNativeLanguageSelect()
                }
            }
        }
    }
}