package com.example.base_ads.util

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import kotlin.also
import kotlin.collections.dropLastWhile
import kotlin.collections.toTypedArray
import kotlin.jvm.Throws
import kotlin.text.contains
import kotlin.text.equals
import kotlin.text.isEmpty
import kotlin.text.split
import kotlin.text.toRegex

object SystemUtil {
    private var myLocale: Locale? = null

    // Lưu ngôn ngữ đã cài đặt
    fun saveLocale(context: Context, lang: String?) {
        setPreLanguage(context, lang)
    }

    // Load lại ngôn ngữ đã lưu và thay đổi chúng
    fun setLocale(context: Context) {
        val language = getPreLanguage(context)
        if (language == "") {
            val config = Configuration()
            val locale = Locale.getDefault()
            Locale.setDefault(locale)
            config.locale = locale
            context.resources
                .updateConfiguration(config, context.resources.displayMetrics)
        } else {
            changeLang(language, context)
        }
    }

    // method phục vụ cho việc thay đổi ngôn ngữ.
    fun changeLang(lang: String?, context: Context) {
        if (lang.equals("", ignoreCase = true)) return
        if (lang!!.contains("-")) {
            val split = lang.split("-".toRegex()).dropLastWhile { it.isEmpty() }
                .toTypedArray()
            myLocale = Locale(split[0], split[1])
        } else {
            myLocale = Locale(lang)
        }
        saveLocale(context, lang)

        Locale.setDefault(myLocale)
        val resources: Resources = context.resources
        val configuration: Configuration = resources.configuration
        context.createConfigurationContext(configuration)
        configuration.setLocale(myLocale)
        resources.updateConfiguration(configuration, resources.displayMetrics)
    }

    fun getPreLanguage(mContext: Context): String? {
        val preferences = mContext.getSharedPreferences("data", Context.MODE_PRIVATE)
        return preferences.getString("KEY_LANGUAGE", "en")
    }

    fun setPreLanguage(context: Context, language: String?) {
        if (language == null || language === "") {
            return
        } else {
            val preferences = context.getSharedPreferences("data", Context.MODE_PRIVATE)
            val editor = preferences.edit()
            editor.putString("KEY_LANGUAGE", language)
            editor.apply()
        }
    }

    fun getPath(context: Context, uri: Uri?): String? {
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor =
            context.contentResolver.query(uri!!, projection, null, null, null) ?: return null
        val column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
        cursor.moveToFirst()
        val s = cursor.getString(column_index)
        cursor.close()
        return s
    }

    @Throws(IOException::class)
    fun fileFromContentUri(context: Context, contentUri: Uri): File {
        var abc = ""
        var fileName = ""
        try {
            val fileDevice = getPath(context, contentUri)
            val file = File(fileDevice)
            abc = file.name
        } catch (e: Exception) {
            val fileExtension = getFileExtension(context, contentUri)
            try {
                val listUri =
                    contentUri.toString().split("/".toRegex()).dropLastWhile { it.isEmpty() }
                        .toTypedArray()
                val fileNameEx = listUri[listUri.size - 1]
                val urlDecodedTitle =
                    URLDecoder.decode(fileNameEx, StandardCharsets.UTF_8.toString())
                val listUri2 = urlDecodedTitle.split("_".toRegex()).dropLastWhile { it.isEmpty() }
                    .toTypedArray()
                if (listUri2.size > 1) {
                    var i = 0
                    while (i < listUri2.size - 1) {
                        abc += listUri2[i]
                        if (i < listUri2.size - 2) {
                            abc += "_"
                        }
                        i++
                    }
                } else {
                    abc = urlDecodedTitle
                }
                //                if (fileExtension != null) {
//                    if (abc.endsWith(".xls") || abc.endsWith(".xlsx")) {
//
//                    } else {
//                        abc += "." + fileExtension;
//                    }
//                }else {
//
//                }
                if (abc.contains(".")) {
                    Log.e("fileFromContentUri: ", abc)
                } else {
                    Log.e("fileFromContentUri1: ", abc)
                    val arr = fileNameEx.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }
                        .toTypedArray()
                    abc += "." + arr[1]
                }
            } catch (x: Exception) {
                if (fileExtension != null) {
//                    if(abc.endsWith(".xls") || abc.endsWith(".xlsx")){
//
//                    }else {
//                        abc = abc + fileExtension;
//                    }
                } else {
                    abc = ""
                }
            }
        }
        fileName = abc
        val tempFile = File(context.cacheDir, fileName)
        tempFile.createNewFile()
        try {
            val oStream = FileOutputStream(tempFile)
            val inputStream = context.contentResolver.openInputStream(contentUri)
            val buf = ByteArray(1024)
            var len: Int
            while (inputStream!!.read(buf).also { len = it } > 0) {
                oStream.write(buf, 0, len)
            }
            oStream.flush()
        } catch (e: Exception) {
            e.printStackTrace()
            return tempFile
        }
        return tempFile
    }

    private fun getFileExtension(context: Context, uri: Uri): String? {
        val fileType = context.contentResolver.getType(uri)
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(fileType)
    }

    fun getLocalizedContext(context: Context,languageCode: String): Context {
        val locale: Locale

        if (languageCode.contains("-")) {
            val split = languageCode.split("-".toRegex()).dropLastWhile { it.isEmpty() }
                .toTypedArray()
            locale = Locale(split[0], split[1])
        } else {
            locale = Locale(languageCode)
        }

        val config: Configuration = context.resources.configuration
        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }
}