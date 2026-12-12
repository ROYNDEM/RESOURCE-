
package com.roy.ngong.data

import com.google.firebase.serialization.ServerTimestamp
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val dateString: String = "", // The date in "YYYY-MM-DD" format for easy querying
    @ServerTimestamp
    val createdAt: Instant? = null,
    val createdBy: String = "" // Email or UID of the admin who created it
)