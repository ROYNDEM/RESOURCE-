package com.roy.ngong.data

import kotlinx.serialization.Serializable

// This data class will represent the document in Firestore
@Serializable
data class GeneralData(
    val verseOfTheDay: String = "",
    val announcement: String = ""
)

@Serializable
data class SundayResourceInventory(
    val date: String = "",
    val biscuitBoxes: Int = 0,
    val printingReams: Int = 0,
    val recordedBy: String = ""
)