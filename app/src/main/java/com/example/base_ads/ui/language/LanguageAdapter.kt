package com.example.base_ads.ui.language

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable
import com.example.base_ads.R
import com.example.base_ads.extensions.hide
import com.example.base_ads.extensions.show
import com.nlbn.ads.util.Admob

class LanguageAdapter(
    private val context: Context,
    private val lists: MutableList<LanguageModel>?,
    private val iClickLanguage: IClickLanguage
) : RecyclerView.Adapter<RecyclerView.ViewHolder?>() {
    var isShowTapAnimation = true
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return LanguageViewHolder(
            LayoutInflater.from(context).inflate(R.layout.layout_item_language, parent, false)
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val data = lists!![position]
        if (holder is LanguageViewHolder) {
            holder.bind(data)

            if(position == 3 && isShowTapAnimation){
                holder.lottieViewTab.show()
                holder.lottieViewTab.setAnimation(R.raw.tap_android)
                holder.lottieViewTab.repeatCount = LottieDrawable.INFINITE
                holder.lottieViewTab.playAnimation()
            }else{
                holder.lottieViewTab.hide()
                holder.lottieViewTab.cancelAnimation()
            }
            holder.itemView.setOnClickListener {
                if (isShowTapAnimation == true){
                    isShowTapAnimation = false
                    holder.lottieViewTab.hide()
                }
                iClickLanguage.onClick(data)
            }
            holder.rbLanguage.isChecked = data.isCheck
            if (Admob.getInstance().isLoadFullAds){
                holder.rbLanguage.hide()
            }else{
                holder.rbLanguage .show()
            }
            if (data.isCheck && Admob.getInstance().isLoadFullAds){
                holder.relayLanguage.setBackgroundResource(R.drawable.border_item_language_selected)
                holder.tvTitle.setTextColor(ContextCompat.getColor(context,R.color.white))

            }else{
                holder.relayLanguage.setBackgroundResource(R.drawable.border_item_language)
                holder.tvTitle.setTextColor(ContextCompat.getColor(context,R.color.purple_200))
            }
        }
    }

    override fun getItemCount(): Int {
        return lists?.size ?: 0
    }

    inner class LanguageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var ivAvatar: ImageView
        var tvTitle: TextView
        var rbLanguage: RadioButton
        var relayLanguage: ConstraintLayout
        var lottieViewTab: LottieAnimationView

        init {
            ivAvatar = itemView.findViewById(R.id.img_avatar)
            tvTitle = itemView.findViewById(R.id.tv_title)
            relayLanguage = itemView.findViewById(R.id.relay_language)
            rbLanguage = itemView.findViewById(R.id.rb_language)
            lottieViewTab = itemView.findViewById(R.id.lottie_view_tab)
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        fun bind(data: LanguageModel) {

            ivAvatar.setImageDrawable(context.getDrawable(data.image!!))
            tvTitle.text = data.languageName
        }
    }

    fun setSelectLanguage(model: LanguageModel) {
        for (data in lists!!) {
            data.isCheck = data.languageName == model.languageName
        }
        notifyDataSetChanged()
    }
    fun setSelectLanguage1() {
        isShowTapAnimation = false
    }
}