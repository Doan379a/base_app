package com.example.base_ads

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.base_ads.base.BaseFragment
import com.example.base_ads.databinding.FragmentScrollingBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ScrollingFragment : BaseFragment<FragmentScrollingBinding>() {
    override fun setViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentScrollingBinding {
         return FragmentScrollingBinding.inflate(layoutInflater)
    }

    override fun initView() {
        binding.btnSetting.setOnClickListener {
            findNavController().navigate(R.id.action_scrollFragment_to_settingsFragment)
        }
        binding.btnProducttion.setOnClickListener {
            findNavController().navigate(R.id.action_scrollingFragment_to_articleListFragment)
        }
    }

    override fun viewListener() {
    }

    override fun dataObservable() {
    }



}