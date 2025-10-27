package com.example.base_ads.base

import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.example.base_ads.util.MyApp
import com.example.base_ads.util.SystemUtil

import kotlin.jvm.java
import kotlin.jvm.javaClass
import kotlin.math.log
import kotlin.text.contains


abstract class BaseActivity<T : ViewBinding> : AppCompatActivity() {
    protected lateinit var binding: T
//    var mNetworkReceiver: NetworkReceiver? = null
    var isReloadAds = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SystemUtil.setLocale(baseContext)

        setContentView(getInflatedLayout(layoutInflater))
        initView()
        dataObservable()
        viewListener()
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_FULLSCREEN


    }

    abstract fun setBinding(layoutInflater: LayoutInflater): T

    protected abstract fun initView()
    protected abstract fun viewListener()
    protected abstract fun dataObservable()
    private fun getInflatedLayout(inflater: LayoutInflater): View {
        binding = setBinding(inflater)
        return binding.root
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            fullScreenImmersive(window)
        }
    }

    open fun fullScreenImmersive(window: Window?) {
        if (window != null) {
            fullScreenImmersive(window.decorView)
        }
    }

    open fun fullScreenImmersive(view: View) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            val uiOptions =
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_FULLSCREEN
            view.systemUiVisibility = uiOptions
        }
    }

    open fun stopLocationService() {
//        if (!MyApp.isAppRunBackground) {
//            stopService(Intent(this@BaseActivity, LocationService::class.java))
//        }
    }

    override fun onStop() {
        super.onStop()
        isReloadAds = true
//        if (!javaClass.simpleName.contains("Splash")) {
//            if (mNetworkReceiver != null) {
//                unregisterReceiver(mNetworkReceiver)
//                mNetworkReceiver = null
//            }
//        }
    }

//   open fun registerNetworkBroadcastForNougat() {
//        registerReceiver(mNetworkReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
//    }

    override fun onResume() {
        super.onResume()
        if (!javaClass.simpleName.contains("Splash")) {
//            if (mNetworkReceiver == null) {
//                mNetworkReceiver = NetworkReceiver()
//                registerNetworkBroadcastForNougat()
//            }
        }
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_FULLSCREEN
    }






}