package com.example.base_ads.ui.intro

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.base_ads.R
import com.example.base_ads.databinding.ItemGuidBinding
import com.example.base_ads.extensions.hide
import com.example.base_ads.extensions.invisible
import com.example.base_ads.extensions.show
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.nlbn.ads.callback.NativeCallback
import com.nlbn.ads.util.Admob

class IntroAdapter(
    private var mHelpGuid: MutableList<Guid>,
    private val context: Context,
    private val onClick: () -> Unit
) : RecyclerView.Adapter<IntroAdapter.IntroAdapterHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IntroAdapterHolder {
        val binding = ItemGuidBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return IntroAdapterHolder(binding)
    }

    override fun onBindViewHolder(holder: IntroAdapterHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return mHelpGuid.size
    }

    inner class IntroAdapterHolder(val binding: ItemGuidBinding) : RecyclerView.ViewHolder(binding.root) {
        var isChange = true
        fun bind(position: Int) {
            val helpGuidModel = mHelpGuid[position]

            binding.tvNext.setOnClickListener {
                onClick.invoke()
            }

            if ((helpGuidModel.index == 1 || helpGuidModel.index == 2) && Admob.getInstance().isLoadFullAds) {
                binding.anim.show()
            } else {
                binding.anim.hide()
            }

            if (helpGuidModel.index != -1) {
                binding.frAdsFull.invisible()
                binding.tvTitle.text = helpGuidModel.title
                binding.tvContent.text = helpGuidModel.content

                binding.indicator.setIndicatorMaxCount(4)
                binding.indicator.setIndicatorActive(helpGuidModel.index)

                binding.imgGuide.setImageResource(helpGuidModel.img)

                binding.frAds.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                    if (binding.viewCalcul.height > binding.img1.height) {
                        binding.main.post {
                            val constraintSet = ConstraintSet()
                            constraintSet.clone(binding.main)
                            constraintSet.connect(
                                binding.lnContent.id, ConstraintSet.TOP,
                                binding.imgGuide.id, ConstraintSet.BOTTOM
                            )
                            constraintSet.connect(
                                binding.rlBottom.id, ConstraintSet.TOP,
                                binding.lnContent.id, ConstraintSet.BOTTOM
                            )
                            constraintSet.clear(binding.imgGuide.id, ConstraintSet.BOTTOM)
                            if (binding.viewCalcul.height > binding.img2.height) {
                                binding.imgGuide.setImageResource(helpGuidModel.imgReplace)
                            } else {
                                binding.imgGuide.setImageResource(helpGuidModel.img)
                            }
                            constraintSet.applyTo(binding.main)
                        }
                    } else {
                        binding.main.post {
                            val constraintSet = ConstraintSet()
                            constraintSet.clone(binding.main)
                            constraintSet.clear(binding.lnContent.id, ConstraintSet.TOP)
                            constraintSet.clear(binding.rlBottom.id, ConstraintSet.TOP)
                            constraintSet.connect(
                                binding.imgGuide.id,
                                ConstraintSet.BOTTOM,
                                binding.lnContent.id,
                                ConstraintSet.TOP
                            )
                            binding.imgGuide.setImageResource(helpGuidModel.img)
                            constraintSet.applyTo(binding.main)
                        }
                    }
                }

                showAds(
                    layoutShimmer = R.layout.ads_shimmer_native,
                    idAd = helpGuidModel.idAd,
                    layoutFullAds = R.layout.ads_native_language_new_full,
                    layoutNormal = R.layout.ads_native_language_new,
                    viewShowAds = binding.frAds,
                    isShowAd = helpGuidModel.isShowAd
                )

            } else {
                binding.frAdsFull.show()
                showAds(
                    layoutShimmer = R.layout.layout_shimer_native_full_screen,
                    idAd = helpGuidModel.idAd,
                    layoutFullAds = R.layout.layout_ads_native_full_screen,
                    layoutNormal = R.layout.layout_ads_native_full_screen,
                    viewShowAds = binding.frAdsFull,
                )
            }
        }

        private fun showAds(
            layoutShimmer: Int,
            idAd: String,
            layoutFullAds: Int,
            layoutNormal: Int,
            viewShowAds: ViewGroup,
            isShowAd: Boolean = true
        ) {
            Log.d("CHECK_ADAPTER","id show ads :$idAd")
            if (!isShowAd) {
                viewShowAds.hide()
                return
            }
            isChange = false
            Admob.getInstance()
                .loadNativeAdFromConfig(context, idAd, object : NativeCallback() {
                    override fun onNativeAdLoaded(nativeAd: NativeAd?) {
                        val adView = if (Admob.getInstance().isLoadFullAds) {
                            LayoutInflater.from(context)
                                .inflate(layoutFullAds, null) as NativeAdView
                        } else {
                            LayoutInflater.from(context)
                                .inflate(layoutNormal, null) as NativeAdView
                        }

                        viewShowAds.removeAllViews()
                        viewShowAds.addView(adView)
                        Admob.getInstance().pushAdsToViewCustom(nativeAd, adView)
                        isChange = true
                    }

                    override fun onAdFailedToLoad() {
                        if (layoutShimmer != R.layout.layout_shimer_native_full_screen) {
                            viewShowAds.hide()
                        }
                        isChange = true
                    }

                    override fun onAdClick() {
                        super.onAdClick()
                        showAds(layoutShimmer, idAd, layoutFullAds, layoutNormal, viewShowAds)
                    }
                })
        }

    }
}
