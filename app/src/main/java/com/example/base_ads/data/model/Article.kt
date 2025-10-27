package com.example.base_ads.data.model

data class Article(
    val id: String?,           // từ source.id
    val sourceName: String?,   // từ source.name
    val author: String?,
    val title: String,
    val description: String,
    val url: String,
    val imageUrl: String?,
    val publishedAt: String?,
    val content: String
)
fun ArticleDto.toDomain(): Article {
    return Article(
        id = this.source?.id,
        sourceName = this.source?.name,
        author = this.author,
        title = this.title.orEmpty()+"siussssss",
        description = this.description.orEmpty(),
        url = this.url.orEmpty(),
        imageUrl = this.urlToImage,
        publishedAt = this.publishedAt,
        content = this.content.orEmpty()
    )
}