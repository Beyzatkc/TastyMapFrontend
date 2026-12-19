package org.beem.tastymap.map.cache

interface MapStyleStorage {
    val isPrefetchSupported: Boolean get() = true
    fun getCachedStyle(key: String): String?
    fun saveStyle(key: String, json: String)
}