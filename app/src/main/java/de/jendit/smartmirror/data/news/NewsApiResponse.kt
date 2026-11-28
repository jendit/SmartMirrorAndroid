package de.jendit.smartmirror.data.news

data class NewsApiResponse(
    val news: List<NewsItem>? = emptyList()
)

data class NewsItem(
    val title: String,
    val firstSentence: String = "",
    val date: String = "",
    val shareURL: String = ""
)
