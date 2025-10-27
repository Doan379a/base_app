package com.example.base_ads.ui.splash

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import com.example.base_ads.base.BaseActivity
import com.example.base_ads.databinding.ActivitySplashBinding
import com.example.base_ads.util.InAppUpdate
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.nlbn.ads.callback.AdCallback
import com.example.base_ads.BuildConfig
import com.example.base_ads.R
import com.example.base_ads.ui.language.LanguageActivity
import com.example.base_ads.ui.main.MainActivity
import com.example.base_ads.util.AdsConfig
import com.example.base_ads.util.InstallUpdatedListener
import com.example.base_ads.util.MyApp
import com.example.base_ads.util.SystemUtil.getLocalizedContext
import com.example.base_ads.util.widget.ICallBackProgress
import com.google.android.gms.ads.LoadAdError
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.CommonFirebase.getRemoteConfigBoolean
import com.nlbn.ads.util.CommonFirebase.getRemoteConfigLong
import com.nlbn.ads.util.ConsentHelper
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : BaseActivity<ActivitySplashBinding>() {
    private lateinit var inAppUpdate: InAppUpdate
    private var mInterCallback: AdCallback? = null
    lateinit var remoteConfig: FirebaseRemoteConfig
    private lateinit var firebaseAnalytics: FirebaseAnalytics
    var isShowNativeFullSplash = false

    override fun setBinding(layoutInflater: LayoutInflater): ActivitySplashBinding {
        return ActivitySplashBinding.inflate(layoutInflater)
    }

    fun getDeviceLang() {
        val deviceSystemCodeLang = Resources.getSystem().configuration.locales[0]
        val adjustedLanguageCode = when (deviceSystemCodeLang.language) {
            "zh" -> "zh-CN"
            "pt" -> "pt-BR"
            else -> deviceSystemCodeLang.language
        }
        val localizedContext: Context =
            getLocalizedContext(this@SplashActivity, adjustedLanguageCode)
        binding.tvLoadAds.text = localizedContext.getString(R.string.txt_ads)
    }

    override fun initView() {
        binding.loadFile.onProgress = object : ICallBackProgress {
            override fun onProgress(progress: Int) {
                binding.tvLoading.text = "Loading ($progress%)..."
            }
        }
        if (MyApp.isFirstTime(this@SplashActivity)) {
            getDeviceLang()
        }
        firebaseAnalytics = FirebaseAnalytics.getInstance(this)
        remoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 5 else 3600
        }
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {

                Admob.getInstance()
                    .fetchAdUnits(FirebaseRemoteConfig.getInstance().getString("ads_unit_id"))

//                AppOpenManager.getInstance()
//                    .setAppResumeAdId(Admob.getInstance().getAdItem("app_open_on_resume").ids[0])
                getRemoteConfig()
                initAdsSplash()
//                getAppSetting()

            }
        }
    }

    override fun viewListener() {

    }

    override fun dataObservable() {
    }

    fun getRemoteConfig() {
        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_lang_selected,
            getRemoteConfigBoolean(MyApp.key_is_load_native_lang_selected)
        )
        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_full_splash,
            getRemoteConfigBoolean(MyApp.key_is_load_native_full_splash)
        )

        MyApp.setConfigLongWithKey(
            this@SplashActivity,
            MyApp.key_timeReload,
            getRemoteConfigLong(MyApp.key_timeReload)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_intro,
            getRemoteConfigBoolean(MyApp.key_is_load_native_intro)
        )
        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_intro_1,
            getRemoteConfigBoolean(MyApp.key_is_load_native_intro_1)
        )
        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_intro_2,
            getRemoteConfigBoolean(MyApp.key_is_load_native_intro_2)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_intro_3,
            getRemoteConfigBoolean(MyApp.key_is_load_native_intro_3)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_full_intro_2,
            getRemoteConfigBoolean(MyApp.key_is_load_native_full_intro_2)
        )
        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_full_intro_3,
            getRemoteConfigBoolean(MyApp.key_is_load_native_full_intro_3)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_inter_splash,
            getRemoteConfigBoolean(MyApp.key_is_load_inter_splash)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_full_splash,
            getRemoteConfigBoolean(MyApp.key_is_load_native_full_splash)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_full_all,
            getRemoteConfigBoolean(MyApp.key_is_load_native_full_all)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_language,
            getRemoteConfigBoolean(MyApp.key_is_load_native_language)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_native_language3,
            getRemoteConfigBoolean(MyApp.key_is_load_native_language3)
        )

        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_inter_intro,
            getRemoteConfigBoolean(MyApp.key_is_load_inter_intro)
        )
        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_inter_intro,
            getRemoteConfigBoolean(MyApp.key_is_load_banner)
        )
        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_banner_home,
            getRemoteConfigBoolean(MyApp.key_banner_home)
        )
        MyApp.setConfigBooleanWithKey(
            this@SplashActivity,
            MyApp.key_is_load_collapsible_banner,
            getRemoteConfigBoolean(MyApp.key_is_load_collapsible_banner)
        )
    }

    private fun loadInterSplash() {
        AdsConfig.isFirstOpen = false
        AdsConfig.isStopHome = false
        if (MyApp.getConfigBooleanWithKey(
                this@SplashActivity,
                MyApp.key_is_load_inter_splash,
                true
            )
        ) {

//            val percentageUsageOpenAd =
//                Firebase.remoteConfig.getLong("open_ad_usage_percentage")
//            val percentage = Random.nextInt(100)
//            if (percentage < percentageUsageOpenAd) {
//                isShowNativeFullSplash = true
//                Admob.getInstance().loadAndShowOpenSplashWithNativeFullScreen(
//                    this@SplashActivity,
//                    Admob.getInstance().getAdItem("open_splash").ids[0],
//                    Admob.getInstance().getAdItem("native_full_splash").ids[0],
//                    -1,
//                    mInterCallback
//                )
//            } else {
//            isShowNativeFullSplash = false
            isShowNativeFullSplash = false
            Log.d("DEBUG", "Gọi load inter splash...")
            Admob.getInstance()
                .loadInterSplashFromConfig(this@SplashActivity, "inter_splash", mInterCallback)
//            }

        } else {
            Log.d("DEBUG", "Gọi load inter splash...")
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(
                    LanguageActivity.newIntent(this, true).apply {
                        putExtra("isLoadNativeFullSplash", isShowNativeFullSplash)
                    }
                )
            }, 2000)
        }

//        AdsConfig.loadNativeLanguageSelect(this@SplashActivity)
    }

    private fun initAdsSplash() {
        mInterCallback = object : AdCallback() {
            override fun onNextAction() {
                super.onNextAction()
                Log.e("D2", "ok")
                startActivity(
                    LanguageActivity.newIntent(this@SplashActivity, true).apply {
                        putExtra("isLoadNativeFullSplash", isShowNativeFullSplash)
                    }
                )
            }

            override fun onAdFailedToLoad(p0: LoadAdError?) {
                super.onAdFailedToLoad(p0)
                Log.e("D2", "false")
                startActivity(
                    LanguageActivity.newIntent(this@SplashActivity, true).apply {
                        putExtra("isLoadNativeFullSplash", isShowNativeFullSplash)
                    }
                )

            }
        }


        val remoteConfig = FirebaseRemoteConfig.getInstance()

        inAppUpdate = InAppUpdate(this, remoteConfig.getBoolean("force_update"), object :
            InstallUpdatedListener {
            override fun onUpdateNextAction() {
                //Load inter splash
                val consentHelper = ConsentHelper.getInstance(this@SplashActivity)
                if (!consentHelper.canLoadAndShowAds()) {
                    consentHelper.reset()
                }
                consentHelper.obtainConsentAndShow(this@SplashActivity) {
                    Log.d("DEBUG", "Consent callback được gọi -> gọi loadInterSplash")
//                        checkForNotificationPermission()
                    loadInterSplash()

                }
            }

            override fun onUpdateCancel() {
                finish()
            }
        })


    }

    fun getRemoteConfigBoolean(adUnitId: String): Boolean {
        val mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
        return mFirebaseRemoteConfig.getBoolean(adUnitId)
    }

    fun getRemoteConfigLong(adUnitId: String): Long {
        val mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
        return mFirebaseRemoteConfig.getLong(adUnitId)
    }

    override fun onStop() {
        super.onStop()
        if (::inAppUpdate.isInitialized)
            inAppUpdate.onDestroy()
        Admob.getInstance().dismissLoadingDialog()
    }

    override fun onDestroy() {
        super.onDestroy()
        Admob.getInstance().dismissLoadingDialog()
    }

    override fun onResume() {
        super.onResume()

        Admob.getInstance().onCheckShowSplashWhenFail(this, mInterCallback, 1000)

        if (::inAppUpdate.isInitialized)
            inAppUpdate.onResume()

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (::inAppUpdate.isInitialized)
            inAppUpdate.onActivityResult(requestCode, resultCode, data)
    }
}