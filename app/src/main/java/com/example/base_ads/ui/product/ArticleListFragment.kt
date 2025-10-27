package com.example.base_ads.ui.product

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.base_ads.R
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.log

@AndroidEntryPoint
class ArticleListFragment : Fragment(R.layout.fragment_article_list) {

    private val viewModel: ArticleListViewModel by viewModels()
    private lateinit var adapter: ArticleAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.rvArticles)
        progressBar = view.findViewById(R.id.progressBar)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = ArticleAdapter(emptyList()) { article ->
//            val action = ArticleListFragmentDirections
//                .actionArticleListToArticleDetail(article)
//            findNavController().navigate(action)
        }
        recyclerView.adapter = adapter

        viewModel.articles.observe(viewLifecycleOwner) { list ->
            progressBar.visibility = View.GONE
            recyclerView.visibility= View.VISIBLE
            Log.d("CHECK_2", "onViewCreated: $list-------${list.size}")
            adapter.updateData(list)
        }

        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let {
                progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Error: $it", Toast.LENGTH_SHORT).show()
            }
        }

        // Khi khởi động, load dữ liệu
        progressBar.visibility = View.VISIBLE
        viewModel.loadArticles()
    }
}
