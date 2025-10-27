package com.example.base_ads.ui.product

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.base_ads.R
import com.example.base_ads.data.model.Article

class ArticleAdapter(
    private var articles: List<Article>,
    private val onClick: (Article) -> Unit
) : RecyclerView.Adapter<ArticleAdapter.ArticleViewHolder>() {

    inner class ArticleViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        private val img = view.findViewById<ImageView>(R.id.imageViewArticle)
        private val title = view.findViewById<TextView>(R.id.textTitle)
        private val desc = view.findViewById<TextView>(R.id.textDescription)

        fun bind(article: Article) {
            Log.d("DOAN_1", "bind: $article")
            article.imageUrl?.let {
                Glide.with(view.context)
                    .load(it)
                    .into(img)
            }
            title.text = article.title
            desc.text = article.description
            itemView.setOnClickListener { onClick(article) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArticleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_article, parent, false)
        return ArticleViewHolder(view)
    }

    override fun onBindViewHolder(holder: ArticleViewHolder, position: Int) {
        holder.bind(articles[position])
    }

    override fun getItemCount(): Int = articles.size

    fun updateData(newArticles: List<Article>) {
        articles = newArticles
        notifyDataSetChanged()
    }
}
