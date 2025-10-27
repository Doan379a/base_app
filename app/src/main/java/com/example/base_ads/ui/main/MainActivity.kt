package com.example.base_ads.ui.main

import android.content.Intent
import android.view.LayoutInflater
import com.example.base_ads.R
import com.example.base_ads.base.BaseActivity
import com.example.base_ads.databinding.ActivityMainBinding
import com.example.base_ads.ui.home.HomeActivity
import com.example.base_ads.util.AdsConfig
import com.example.base_ads.util.MyApp

class MainActivity : BaseActivity<ActivityMainBinding>() {
    override fun setBinding(layoutInflater: LayoutInflater): ActivityMainBinding {
        return ActivityMainBinding.inflate(layoutInflater)
    }

    override fun initView() {

        AdsConfig.loadBanner(
            this@MainActivity,
            this@MainActivity,
            binding.banner,
            findViewById(R.id.shimmer)
        )
        AdsConfig.loadCollapsibleBannerBottom(
            this@MainActivity,
            this@MainActivity,
            binding.bannerBottom
        )

        AdsConfig.loadCollapsibleBannerTop(
            this@MainActivity,
            this@MainActivity,
            binding.bannerTop
        )


    }

    override fun viewListener() {
        binding.nextFragment.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }
    }

    override fun dataObservable() {
    }
}