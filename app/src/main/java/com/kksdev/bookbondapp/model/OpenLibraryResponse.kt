package com.kksdev.bookbondapp.model

import com.google.gson.annotations.SerializedName

// ---------- Genre API: /subjects/fantasy.json ----------
data class SubjectResponse(
    @SerializedName("works") val works: List<SubjectWork>? = null
)

data class SubjectWork(
    @SerializedName("key") val key: String? = null,          // "/works/OL82563W"
    @SerializedName("title") val title: String? = null,
    @SerializedName("cover_id") val coverId: Long? = null,
    @SerializedName("authors") val authors: List<SubjectAuthor>? = null
)

data class SubjectAuthor(
    @SerializedName("name") val name: String? = null
)

// ---------- Search API: /search.json?q=harry ----------
data class SearchResponse(
    @SerializedName("docs") val docs: List<SearchDoc>? = null
)

data class SearchDoc(
    @SerializedName("key") val key: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("author_name") val authorNames: List<String>? = null,
    @SerializedName("cover_i") val coverId: Long? = null,
    @SerializedName("subject") val subjects: List<String>? = null
)