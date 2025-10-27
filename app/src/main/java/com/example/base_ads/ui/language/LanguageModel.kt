package com.example.base_ads.ui.language

import android.content.Context
import android.content.SharedPreferences
import android.os.Parcelable
import android.util.Log
import com.example.base_ads.R
import com.example.base_ads.util.SystemUtil
import kotlinx.android.parcel.Parcelize

@Parcelize
data class LanguageModel(
    var languageName: String,
    var isoLanguage: String,
    var isCheck: Boolean,
    var image: Int? = null
) : Parcelable {
    constructor() : this("", "", false, 0) {}
}

 fun setLanguageDefault1(context: Context): MutableList<LanguageModel> {
    var lists: MutableList<LanguageModel> = kotlin.collections.ArrayList()
    lists.add(LanguageModel(context.getString(R.string.english), "en", false, R.drawable.ic_english))
    lists.add(
        LanguageModel(
            context.getString(R.string.spanish),
            "es",
            false,
            R.drawable.ic_flag_spanish
        )
    )
    lists.add(LanguageModel(context.getString(R.string.french), "fr", false, R.drawable.ic_flag_france))
    lists.add(LanguageModel(context.getString(R.string.hindi), "hi", false, R.drawable.ic_flag_hindi))

    lists.add(
        LanguageModel(
            context.getString(R.string.chinese_simplified),
            "zh-CN",
            false,
            R.drawable.ic_flag_china
        )
    )
    lists.add(
        LanguageModel(
            context.getString(R.string.chinese_tranditional),
            "zh-TW",
            false,
            R.drawable.ic_flag_china
        )
    )
    lists.add(
        LanguageModel(
            context.getString(R.string.brazil),
            "pt-BR",
            false,
            R.drawable.ic_flag_brazil
        )
    )
    lists.add(
        LanguageModel(
            context.getString(R.string.portuguese),
            "pt",
            false,
            R.drawable.ic_flag_portuguese
        )
    )
    lists.add(LanguageModel(context.getString(R.string.arabic), "ar", false, R.drawable.ic_flag_arabic))
    lists.add(
        LanguageModel(
            context.getString(R.string.bengali),
            "bn",
            false,
            R.drawable.ic_flag_bangladet
        )
    )
    lists.add(
        LanguageModel(
            context.getString(R.string.russian),
            "ru",
            false,
            R.drawable.ic_flag_russia
        )
    )
    lists.add(LanguageModel(context.getString(R.string.german), "de", false, R.drawable.ic_flag_german))
    lists.add(
        LanguageModel(
            context.getString(R.string.japanese),
            "ja",
            false,
            R.drawable.ic_flag_japan
        )
    )

    lists.add(
        LanguageModel(
            context.getString(R.string.turkish),
            "tr",
            false,
            R.drawable.ic_flag_turkey
        )
    )
    lists.add(LanguageModel(context.getString(R.string.korean), "ko", false, R.drawable.ic_flag_korean))
    lists.add(LanguageModel(context.getString(R.string.indonesia), "in", false, R.drawable.ic_flag_indo))

    return lists
}
 fun setLanguageDefault(context: Context,sharedPreferences: SharedPreferences): MutableList<LanguageModel> {
    var lists: MutableList<LanguageModel> = kotlin.collections.ArrayList()
    var key: String = SystemUtil.getPreLanguage(context)!!
    lists.add(LanguageModel( context.getString(R.string.english), "en", false, R.drawable.ic_english))
    lists.add(
        LanguageModel(
            context.getString(R.string.spanish),
            "es",
            false,
            R.drawable.ic_flag_spanish
        )
    )
    lists.add(LanguageModel(context.getString(R.string.french), "fr", false, R.drawable.ic_flag_france))
    lists.add(LanguageModel(context.getString(R.string.hindi), "hi", false, R.drawable.ic_flag_hindi))

    lists.add(
        LanguageModel(
            context.getString(R.string.chinese_simplified),
            "zh-CN",
            false,
            R.drawable.ic_flag_china
        )
    )
    lists.add(
        LanguageModel(
            context.getString(R.string.chinese_tranditional),
            "zh-TW",
            false,
            R.drawable.ic_flag_china
        )
    )
    lists.add(
        LanguageModel(
            context.getString(R.string.brazil),
            "pt-BR",
            false,
            R.drawable.ic_flag_brazil
        )
    )
    lists.add(
        LanguageModel(
            context.getString(R.string.portuguese),
            "pt",
            false,
            R.drawable.ic_flag_portuguese
        )
    )
    lists.add(LanguageModel(context.getString(R.string.arabic), "ar", false, R.drawable.ic_flag_arabic))
    lists.add(
        LanguageModel(
            context.getString(R.string.bengali),
            "bn",
            false,
            R.drawable.ic_flag_bangladet
        )
    )
    lists.add(
        LanguageModel(
            context.getString(R.string.russian),
            "ru",
            false,
            R.drawable.ic_flag_russia
        )
    )
    lists.add(LanguageModel(context.getString(R.string.german), "de", false, R.drawable.ic_flag_german))
    lists.add(
        LanguageModel(
            context.getString(R.string.japanese),
            "ja",
            false,
            R.drawable.ic_flag_japan
        )
    )

    lists.add(
        LanguageModel(
            context.getString(R.string.turkish),
            "tr",
            false,
            R.drawable.ic_flag_turkey
        )
    )
    lists.add(LanguageModel(context.getString(R.string.korean), "ko", false, R.drawable.ic_flag_korean))
    lists.add(LanguageModel(context.getString(R.string.indonesia), "in", false, R.drawable.ic_flag_indo))


    Log.e("", "setLanguageDefault: $key")
    for (i in lists.indices) {
        if (!sharedPreferences.getBoolean("nativeLanguage", false)) {
            if (key == lists[i].isoLanguage) {
                val data = lists[i]
                data.isCheck = true
                lists.remove(lists[i])
                lists.add(0, data)
                break
            }
        } else {
            if (key == lists[i].isoLanguage) {
                lists[i].isCheck = true
            }
        }
    }
    return lists
}