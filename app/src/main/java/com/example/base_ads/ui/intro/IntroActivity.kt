package com.example.base_ads.ui.intro

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import com.example.base_ads.BuildConfig
import com.example.base_ads.R
import com.example.base_ads.base.BaseActivity
import com.example.base_ads.databinding.ActivityIntroBinding
import com.example.base_ads.extensions.hasNetworkConnection
import com.example.base_ads.ui.main.MainActivity
import com.example.base_ads.util.MyApp
import com.example.base_ads.util.SystemUtil
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.LoadAdError
import com.nlbn.ads.callback.AdCallback
import com.nlbn.ads.util.Admob
import com.nlbn.ads.util.ConsentHelper
import kotlin.inc
import kotlin.math.abs

class IntroActivity: BaseActivity<ActivityIntroBinding>() {

    private var introAdapter: IntroAdapter? = null
    private val mHelpGuid = mutableListOf<Guid>()

    private var isFromSetting = false

    override fun setBinding(layoutInflater: LayoutInflater): ActivityIntroBinding {
        return ActivityIntroBinding.inflate(layoutInflater)
    }

    override fun initView() {
        SystemUtil.setLocale(this@IntroActivity)
        isFromSetting = intent.getBooleanExtra("isFromSetting", false)
        initViewPager()
    }
    private fun initViewPager() {
        mHelpGuid.add(
            Guid(
                index = 0,
                img =  R.drawable.guide_2_2,
                imgReplace = R.drawable.guide_2_2,
                title = getString(R.string.title_intro1),
                content = getString(R.string.content_intro1),
                idAd = "native_intro",
                isShowAd = MyApp.getConfigBooleanWithKey(this@IntroActivity, MyApp.key_is_load_native_intro, true)
            )
        )

        mHelpGuid.add(
            Guid(
                index = 1,
                img = R.drawable.guide_2,
                imgReplace = R.drawable.guide_2_2,
                title = getString(R.string.title_intro2),
                content = getString(R.string.content_intro2),
                idAd = "",
                isShowAd = false
            )
        )
        Log.d("CHECK_1","Admob.getInstance().isLoadFullAds -------${Admob.getInstance().isLoadFullAds}")
        if (MyApp.getConfigBooleanWithKey(
                this@IntroActivity,
                MyApp.key_is_load_native_full_intro_2,
                true
            ) && BuildConfig.DEBUG && ConsentHelper.getInstance(this)
                .canRequestAds()
        ) {
            mHelpGuid.add(
                Guid(
                    index = -1,
                    img = 0,
                    imgReplace = 0,
                    title = "",
                    content = "",
                    idAd = "native_full_intro2",
                    isShowAd = true
                )
            )
        }

        mHelpGuid.add(
            Guid(
                index = 2,
                img = R.drawable.guide_3,
                imgReplace = R.drawable.guide_3,
                title = getString(R.string.title_intro3),
                content = getString(R.string.content_intro3),
                idAd = "native_intro_2",
                isShowAd = MyApp.getConfigBooleanWithKey(
                    this@IntroActivity,
                    MyApp.key_is_load_native_intro_2,
                    true
                ) && ! BuildConfig.DEBUG
            )
        )

        if (MyApp.getConfigBooleanWithKey(
                this@IntroActivity,
                MyApp.key_is_load_native_full_intro_3,
                true
            ) &&  BuildConfig.DEBUG&& hasNetworkConnection() && ConsentHelper.getInstance(this)
                .canRequestAds()
        ) {
            mHelpGuid.add(
                Guid(
                    index = -1,
                    img = 0,
                    imgReplace = 0,
                    title = "",
                    content = "",
                    idAd = "native_full_intro3",
                    isShowAd = true
                )
            )
        }

        mHelpGuid.add(
            Guid(
                index = 3,
                img = R.drawable.guide_4,
                imgReplace = R.drawable.guide_4_4,
                title = getString(R.string.title_intro4),
                content = getString(R.string.content_intro4),
                idAd = "native_intro_3",
                isShowAd = MyApp.getConfigBooleanWithKey(
                    this@IntroActivity,
                    MyApp.key_is_load_native_intro_3,
                    true
                ) &&  BuildConfig.DEBUG
            )
        )
        Log.d("DOAN_CHECK","size list${mHelpGuid.size}")
        introAdapter = IntroAdapter(mHelpGuid, this@IntroActivity) {
            if (binding.viewPager2.currentItem != mHelpGuid.size - 1) {
                binding.viewPager2.currentItem++
            } else {
                gotoNextScreen()
            }
        }
        binding.viewPager2.adapter = introAdapter
        binding.viewPager2.clipToPadding = false
        binding.viewPager2.clipChildren = false
        binding.viewPager2.offscreenPageLimit = 4
        binding.viewPager2.getChildAt(0).overScrollMode = RecyclerView.OVER_SCROLL_ALWAYS
        val compositePageTransformer = CompositePageTransformer()
        compositePageTransformer.addTransformer(MarginPageTransformer(100))
        compositePageTransformer.addTransformer { view, position ->
            val r = 1 - abs(position)
            view.scaleY = 0.8f + r * 0.2f
            val absPosition = abs(position)
            view.alpha = 1.0f - (1.0f - 0.3f) * absPosition
        }

        binding.viewPager2.setPageTransformer(compositePageTransformer)

    }
    override fun viewListener() {
    }

    override fun dataObservable() {
    }
    private fun gotoNextScreen() {
        if (Admob.getInstance().isLoadFullAds && MyApp.getConfigBooleanWithKey(
                this,
                MyApp.key_is_load_inter_intro,
                true
            )
        ) {
            val intent = Intent(this, MainActivity::class.java)
            showInter(intent)
        } else {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
    private fun showInter(intent: Intent) {
//        if (MyApp.getConfigBooleanWithKey(
//                this,
//                MyApp.key_is_load_native_full_all,
//                true
//            )
//        ) {
        Admob.getInstance().loadAndShowInterWithNativeFullScreenFromConfig(
            this,
            "inter_intro",
            "native_full_intro",
            true,
            object : AdCallback() {
                override fun onNextAction() {
                    super.onNextAction()
                    startActivity(intent)
                }

                override fun onAdFailedToLoad(p0: LoadAdError?) {
                    super.onAdFailedToLoad(p0)
                    Log.d("TAG123", "onAdFailedToLoad: " + p0?.message)
                }

                override fun onAdFailedToShow(p0: AdError?) {
                    super.onAdFailedToShow(p0)
                    Log.d("TAG123", "onAdFailedToShow: " + p0?.message)
                }
            })
//        } else {
//            AdsConfig.showInterAds(
//                this@IntroActivity,
//                this@IntroActivity,
//                intent,
//                true,
//                MyApp.key_is_load_inter_intro,
//                getString(R.string.inter_intro)
//            )
//        }

    }
}