package com.roy.ngong.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.serialization.ServerTimestamp
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Entity(tableName = "dvbs_data")
@Serializable
data class DVBSRecord(
    @PrimaryKey
    val id: String = "",
    val date: String = "",
    val title: String = "",
    val attendeeCount: Int = 0,
    val topic: String = "",
    val location: String = "",
    val notes: String = "",
    val materialsUsed: List<String> = emptyList(),
    val recordedBy: String = "",
    @ServerTimestamp
    val createdAt: Instant? = null,
    val lastModified: Instant? = null
)

@Entity(tableName = "dvbs_resources")
@Serializable
data class DVBSResource(
    @PrimaryKey
    val id: String = "",
    val date: String = "",
    val dvbsDay: String = "",
    val grade: String = "",
    val teacherName: String = "",
    val numChildren: Int = 0,
    val numNewSalvations: Int = 0,
    val numWorkers: Int = 0,
    val genderCategory: String = "Mixed",
    val recordedBy: String = "",
    @ServerTimestamp
    val createdAt: Instant? = null,
    val lastModified: Instant? = null
)

// For displaying DVBS statistics
data class DVBSStatistics(
    val totalEvents: Int = 0,
    val totalAttendees: Int = 0,
    val averageAttendance: Float = 0f,
    val lastEventDate: String = ""
)

@Entity(tableName = "dvbs_registrations")
@Serializable
data class DVBSRegistration(
    @PrimaryKey
    val id: String = "",
    val childName: String = "",
    val age: Int = 0,
    val gradeClass: String = "",
    val parentGuardianName: String = "",
    val parentGuardianPhone: String = "",
    val eventDate: String = "",
    val dvbsDay: String = "",
    val registrationDate: String = "",
    val registeredBy: String = "",
    val gender: String = "Not Specified",
    @ServerTimestamp
    val createdAt: Instant? = null,
    val lastModified: Instant? = null
)

