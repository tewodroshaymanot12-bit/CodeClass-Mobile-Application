package com.tewodros.codeclass

// ---------- Data classes ----------

data class ClassItem(
    val day: Int,               // 0 = Monday ... 6 = Sunday
    val subject: String,
    val time: String,           // Ethiopian clock, e.g. "2:00-3:40"
    val room: String? = null,
    val free: Boolean = false,
    val night: Boolean = false
)

data class Deadline(
    val title: String,
    val iso: String             // normal (Gregorian) date "yyyy-MM-dd"; shown to the user in Ethiopian
)

data class Course(
    val name: String,
    val code: String,
    val credits: Int,
    val lec: Int,
    val lab: Int,
    val teacher: String
)

// ---------- Fixed data ----------

val DAYS = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

val ETH_MONTHS = listOf(
    "Meskerem", "Tikimt", "Hidar", "Tahsas", "Tir", "Yekatit", "Megabit",
    "Miazia", "Ginbot", "Sene", "Hamle", "Nehase", "Pagume"
)

const val TELEGRAM_LINK = "https://t.me/+3xy0HN1aYM05MWFk"

const val LEC = "New Building A (802, R-002)"
const val B21 = "Building 21 (R-101)"
const val LAB = "Lab B601 / Lab-05"

val defaultClasses = listOf(
    ClassItem(0, "Principles of Compiler Design (Lecture)", "2:00-3:40", LEC),
    ClassItem(0, "Real Time and Embedded Systems (Lecture)", "3:40-6:10", B21),
    ClassItem(0, "Software Testing and Quality Assurance (Lecture/Lab)", "8:00-11:20", LAB),
    ClassItem(1, "Fundamental of Machine Learning (Lecture)", "2:00-3:40", LEC),
    ClassItem(1, "Software Testing and Quality Assurance", "3:40-6:10", LEC),
    ClassItem(1, "Principles of Compiler Design (Lab)", "8:00-11:20", LAB),
    ClassItem(2, "Mobile Application Development (Lecture)", "2:00-3:40", LEC),
    ClassItem(2, "Free", "3:40-6:10", free = true),
    ClassItem(2, "Mobile Application Development (Lab)", "8:00-11:20", LAB),
    ClassItem(3, "Software Testing and Quality Assurance", "2:00-3:40", LEC),
    ClassItem(3, "Fundamental of Machine Learning (Lab)", "3:40-6:10", LAB),
    ClassItem(3, "Free for tut/lec only", "8:00-11:20", free = true),
    ClassItem(4, "Free", "2:00-4:00", free = true),
    ClassItem(4, "Entrepreneurship (Lecture)", "4:00-6:10", B21),
    ClassItem(4, "Free for tut/lec only", "8:00-11:20", free = true)
)

val courses = listOf(
    Course("Entrepreneurship", "MGMT1012", 3, 3, 0, "TPA"),
    Course("Principles of Compiler Design", "SEng4031", 3, 2, 3, "Roza M"),
    Course("Real Time and Embedded Systems", "SEng4033", 3, 2, 3, "Eniyew A"),
    Course("Software Testing and Quality Assurance", "SEng4051", 4, 3, 3, "Birku L"),
    Course("Fundamental of Machine Learning", "SEng4091", 3, 2, 3, "Getaneh A"),
    Course("Mobile Application Development", "SEng4061", 3, 2, 3, "G/Egziabher K")
)
