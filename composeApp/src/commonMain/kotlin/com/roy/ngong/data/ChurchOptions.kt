package com.roy.ngong.data

/** The fixed choices used across the app (entry form, reports). */
object ChurchOptions {
    val services = listOf("First Service", "Second Service")

    val classes = listOf(
        "Playgroup", "PP1", "PP2", "Grade 1", "Grade 2", "Grade 3",
        "Grade 4", "Grade 5", "Grade 6", "Grade 7", "Grade 8"
    )

    /** Sort position of a class name in reports (unknown names go last). */
    fun classOrder(className: String): Int {
        val index = classes.indexOfFirst { it.equals(className.trim(), ignoreCase = true) }
        return if (index != -1) index else Int.MAX_VALUE
    }
}
