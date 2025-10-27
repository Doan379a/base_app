package com.example.base_ads.util

import android.content.Context
import androidx.appcompat.app.AppCompatActivity

class MyKey {
    companion object{
        var Key_first_language = "Key_language"
        var Key_first_intro = "Key_intro"


        fun getKeyFirst(mContext: Context,key : String): Boolean {
            val preferences = mContext.getSharedPreferences(mContext.packageName,
                AppCompatActivity.MODE_MULTI_PROCESS)
            return preferences.getBoolean(key, false)
        }

        fun setKeyFirst(context: Context,key : String,value:Boolean) {
            val preferences = context.getSharedPreferences(context.packageName,
                AppCompatActivity.MODE_MULTI_PROCESS)
            preferences.edit().putBoolean(key, value).commit()
        }
    }
}