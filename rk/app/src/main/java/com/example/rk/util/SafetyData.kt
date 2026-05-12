package com.example.rk.util

import androidx.compose.ui.graphics.Color

object SafetyData {

    val tasks = listOf(
        "Welding", "Height Work", "Digging Trench", "Electrical Repair",
        "Factory Material Handling", "Construction Mixing",
        "Machine Operation", "Loading/Unloading", "Others"
    )

    val taskPPEMap = mapOf(
        "Welding"                   to listOf("Helmet","Face Shield","Gloves","Safety Boots","Apron","Goggles"),
        "Height Work"               to listOf("Helmet","Harness","Safety Boots","Gloves","Reflective Vest"),
        "Digging Trench"            to listOf("Helmet","Safety Boots","Gloves","Reflective Vest"),
        "Electrical Repair"         to listOf("Insulated Gloves","Safety Boots","Goggles","Helmet"),
        "Factory Material Handling" to listOf("Gloves","Safety Boots","Helmet","Back Support Belt"),
        "Construction Mixing"       to listOf("Mask/Respirator","Gloves","Safety Boots","Goggles","Helmet"),
        "Machine Operation"         to listOf("Helmet","Gloves","Safety Boots","Ear Protection","Goggles"),
        "Loading/Unloading"         to listOf("Gloves","Safety Boots","Helmet","Reflective Vest","Back Support Belt"),
        "Others"                    to listOf("Helmet","Gloves","Safety Boots")
    )

    val taskRiskMap = mapOf(
        "Welding"                   to "Critical",
        "Height Work"               to "Critical",
        "Digging Trench"            to "High",
        "Electrical Repair"         to "Critical",
        "Factory Material Handling" to "Medium",
        "Construction Mixing"       to "High",
        "Machine Operation"         to "High",
        "Loading/Unloading"         to "Medium",
        "Others"                    to "Low"
    )

    val injuryWarnings = mapOf(
        "Welding"                   to listOf("Burn risk","Eye damage (UV)","Respiratory harm"),
        "Height Work"               to listOf("Fatal fall risk","Head injury","Spinal injury"),
        "Digging Trench"            to listOf("Collapse risk","Cut/crush injury","Back strain"),
        "Electrical Repair"         to listOf("Electrocution","Cardiac arrest","Burns"),
        "Factory Material Handling" to listOf("Crush injury","Back strain","Slip/trip"),
        "Construction Mixing"       to listOf("Dust inhalation","Eye irritation","Skin burns"),
        "Machine Operation"         to listOf("Crush injury","Hearing loss","Hand/arm injury"),
        "Loading/Unloading"         to listOf("Back injury","Crush risk","Slip/trip"),
        "Others"                    to listOf("General injury risk")
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int
    )

    val quizQuestions = listOf(
        QuizQuestion(
            "What must you wear before working at heights?",
            listOf("Sunglasses","Harness and Helmet","Boots only","Nothing"),
            correctIndex = 1
        ),
        QuizQuestion(
            "What is a 'near miss'?",
            listOf("A direct accident","An incident that nearly caused harm","A minor cut","Falling down"),
            correctIndex = 1
        ),
        QuizQuestion(
            "Why wear goggles during welding?",
            listOf("For style","To protect eyes from sparks and UV","To see better","Not required"),
            correctIndex = 1
        ),
        QuizQuestion(
            "When should you inspect your PPE?",
            listOf("Only after an accident","Once a month","Every start of day","Never"),
            correctIndex = 2
        ),
        QuizQuestion(
            "Who is responsible for your safety on-site?",
            listOf("Only the supervisor","Only the company","Everyone including yourself","Government"),
            correctIndex = 2
        )
    )

    fun getRiskColor(riskLevel: String): Color = when(riskLevel) {
        "Critical" -> Color(0xFFD00000)
        "High"     -> Color(0xFFE85D04)
        "Medium"   -> Color(0xFFF48C06)
        else       -> Color(0xFF38B000)
    }

    fun calculateScore(ppeCompletion: Float, lastQuizPercent: Float, streakDays: Int): Int {
        val base = (ppeCompletion * 50f) + (lastQuizPercent * 30f)
        val streakBonus = minOf(streakDays * 2, 20)
        return (base + streakBonus).toInt().coerceIn(0, 100)
    }

    fun getStreakUpdatedDays(lastDateStr: String, currentDays: Int): Int {
        if (lastDateStr.isEmpty()) return 1
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val last = runCatching { sdf.parse(lastDateStr) }.getOrNull() ?: return 1
        val today = java.util.Calendar.getInstance().time
        val diff = ((today.time - last.time) / (1000 * 60 * 60 * 24)).toInt()
        return when (diff) {
            0    -> currentDays
            1    -> currentDays + 1
            else -> 1
        }
    }
}
