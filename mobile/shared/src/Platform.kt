package com.alirahimi

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
