package com.alirahimi.shirazmetro.feature.about.domain

data class Contributor(
    val login: String,
    val avatarUrl: String,
    val profileUrl: String,
    val contributions: Int,
)
