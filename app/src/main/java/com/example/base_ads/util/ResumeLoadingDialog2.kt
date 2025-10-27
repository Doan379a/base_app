package com.example.base_ads.util

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import com.nlbn.ads.R

class ResumeLoadingDialog2(context: Context?) : Dialog(
    context!!, R.style.AppTheme
) {
    override fun onCreate(savedInstanceState: Bundle) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_resume_loading)
    }
}