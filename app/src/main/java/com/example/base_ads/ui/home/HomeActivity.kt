package com.example.base_ads.ui.home

import android.view.LayoutInflater
import com.example.base_ads.base.BaseActivity
import com.example.base_ads.databinding.ActivityHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity: BaseActivity<ActivityHomeBinding>() {

    override fun setBinding(layoutInflater: LayoutInflater): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(layoutInflater)
    }

    override fun initView() {

    }

    override fun viewListener() {
    }

    override fun dataObservable() {

    }
}