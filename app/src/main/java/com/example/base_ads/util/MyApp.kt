package com.example.base_ads.util

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.appcompat.app.AppCompatActivity
import androidx.room.TypeConverter

import java.io.ByteArrayOutputStream

class MyApp {

    companion object {
        //app setting
        private const val IS_SHOW_ADS = true
        var key_timeReload = "cb_fetch_interval"

        //showAds
        var key_is_load_native_intro = "is_load_native_intro"
        var key_is_load_native_intro_1 = "is_load_native_intro_1"
        var key_is_load_native_intro_2 = "is_load_native_intro_2"
        var key_is_load_native_intro_3 = "is_load_native_intro_3"
        var key_is_load_native_full_intro_2 = "is_load_native_full_intro2"
        var key_is_load_native_full_intro_3 = "is_load_native_full_intro3"
        var key_is_load_native_full_splash = "is_load_native_full_splash"

        var key_is_load_inter_splash = "is_load_inter_splash"

        //        language
        var key_is_load_native_language = "is_load_native_language"
        var key_is_load_native_language3 = "is_load_native_language3"
        var key_is_load_native_full_all = "is_load_native_full_all"

        ////banner home
        var key_banner_home = "switch_bannerCollapse_bannerDefault_home_map"
        var key_is_load_banner = "is_load_banner"
        var key_is_load_collapsible_banner = "is_load_collapsible_banner"

        ////
        var key_is_load_inter_intro = "is_load_inter_intro"
        var key_is_load_native_lang_selected = "is_load_native_lang_selected"
        fun getConfigBooleanWithKey(mContext: Context, key: String, value: Boolean): Boolean {
            val preferences = mContext.getSharedPreferences(
                mContext.packageName,
                AppCompatActivity.MODE_MULTI_PROCESS
            )
            return preferences.getBoolean(key, value)
        }

        fun setConfigBooleanWithKey(context: Context, key: String, value: Boolean) {
            val isShowAds = if (IS_SHOW_ADS) value else false
            val preferences = context.getSharedPreferences(
                context.packageName,
                AppCompatActivity.MODE_MULTI_PROCESS
            )
            preferences.edit().putBoolean(key, isShowAds).commit()
        }

        fun getConfigLongWithKey(mContext: Context, key: String, value: Long): Long {
            val preferences = mContext.getSharedPreferences(
                mContext.packageName,
                AppCompatActivity.MODE_MULTI_PROCESS
            )
            return preferences.getLong(key, value)
        }

        fun setConfigLongWithKey(context: Context, key: String, value: Long) {
            val preferences = context.getSharedPreferences(
                context.packageName,
                AppCompatActivity.MODE_MULTI_PROCESS
            )
            preferences.edit().putLong(key, value).commit()
        }

        fun isFirstTime(context: Context): Boolean {
            val pre: SharedPreferences = context.getSharedPreferences("data", Context.MODE_PRIVATE)
            return pre.getBoolean("isFirstTime", true)
        }

        fun forceFirstTime(context: Context) {
            val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
            val editor = pre.edit()
            editor.putBoolean("isFirstTime", false)
            editor.commit()
        }

        fun isRated(context: Context): Boolean {
            val pre: SharedPreferences = context.getSharedPreferences("data", Context.MODE_PRIVATE)
            return pre.getBoolean("rated", false)
        }

        fun forceRated(context: Context) {
            val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
            val editor = pre.edit()
            editor.putBoolean("rated", true)
            editor.commit()
        }

        fun getCountOpenApp(context: Context): Int {
            val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
            return pre.getInt("counts", 1)
        }


        fun increaseCountOpenApp(context: Context) {
            val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
            val editor = pre.edit()
            editor.putInt("counts", pre.getInt("counts", 1) + 1)
            editor.commit()
        }


        fun setUUID(context: Context, value: String) {
            val preferences = context.getSharedPreferences(
                context.packageName,
                AppCompatActivity.MODE_MULTI_PROCESS
            )
            preferences.edit().putString("KEY_UUID", value).commit()
        }

        fun getUUID(mContext: Context): String? {
            val preferences = mContext.getSharedPreferences(
                mContext.packageName,
                AppCompatActivity.MODE_MULTI_PROCESS
            )
            return preferences.getString("KEY_UUID", "")
        }


        fun drawableToBitmap(drawable: Drawable): Bitmap? {
            if (drawable is BitmapDrawable) {
                return drawable.bitmap
            }
            var width = drawable.intrinsicWidth
            width = if (width > 0) width else 1
            var height = drawable.intrinsicHeight
            height = if (height > 0) height else 1
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            return bitmap
        }

        @TypeConverter
        fun fromBitmap(bitmap: Bitmap): ByteArray {
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            return outputStream.toByteArray()
        }


        @TypeConverter
        fun toBitmap(byteArray: ByteArray): Bitmap {
            return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
        }
    }
}