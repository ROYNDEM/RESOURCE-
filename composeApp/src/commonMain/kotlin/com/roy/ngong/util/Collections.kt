package com.roy.ngong.util

/**
 * Same as java.util's Map.toSortedMap() (which isn't available on iOS):
 * returns the entries ordered by key.
 */
fun <K : Comparable<K>, V> Map<K, V>.toSortedMap(): Map<K, V> =
    entries.sortedBy { it.key }.associate { it.key to it.value }
