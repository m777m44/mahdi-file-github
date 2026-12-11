package io.github.mahdi.uploader

import android.content.Context

// 3.0.0: نظام الألعابية المحلي — نقاط خبرة، مستويات وألقاب، سلسلة أيام، إنجازات، خريطة حرارية
object Gamification {

    private const val PREFS = "gamification"

    data class State(
        val xp: Int,
        val level: Int,
        val rank: String,
        val xpIntoLevel: Int,
        val xpForLevel: Int,
        val streak: Int,
        val totalUploads: Int,
        val totalFiles: Int,
    )

    private val RANKS = listOf(
        "مبتدئ 🌱", "متمرن ⚡", "محترف 🎯", "خبير 🚀", "نجم ⭐", "بطل 🏅", "أسطورة 👑",
    )

    // XP المطلوب للمستوى L = 100 + (L-1)*80
    private fun xpForLevel(level: Int) = 100 + (level - 1) * 80

    fun rankFor(level: Int): String =
        RANKS[((level - 1) / 3).coerceIn(0, RANKS.size - 1)]

    fun state(context: Context): State {
        val p = prefs(context)
        val xp = p.getInt("xp", 0)
        var level = p.getInt("level", 1)
        var into = xp
        while (into >= xpForLevel(level)) {
            into -= xpForLevel(level)
            level++
        }
        val (uploads, files) = uploadStats(context)
        return State(
            xp = xp, level = level, rank = rankFor(level),
            xpIntoLevel = into, xpForLevel = xpForLevel(level),
            streak = p.getInt("streak", 0),
            totalUploads = uploads, totalFiles = files,
        )
    }

    // يمنح نقاط خبرة عن رفع ناجح ويحدّث سلسلة الأيام — يرجع عدد المستويات الجديدة
    fun awardUpload(context: Context, files: Int): Int {
        val p = prefs(context)
        val before = state(context).level
        val gained = 10 + files.coerceAtMost(50)
        p.edit().putInt("xp", p.getInt("xp", 0) + gained).apply()
        updateStreak(context)
        val after = state(context).level
        return (after - before).coerceAtLeast(0)
    }

    private fun updateStreak(context: Context) {
        val p = prefs(context)
        val today = System.currentTimeMillis() / 86_400_000L
        val last = p.getLong("last_day", -1L)
        val streak = when (last) {
            today -> p.getInt("streak", 1)
            today - 1 -> p.getInt("streak", 0) + 1
            else -> 1
        }
        p.edit().putLong("last_day", today).putInt("streak", streak).apply()
    }

    private fun uploadStats(context: Context): Pair<Int, Int> {
        val hs = ActivityLog.history(context)
        return hs.size to hs.sumOf { it.uploaded }
    }

    // الإنجازات: (العنوان، محقق؟)
    fun achievements(context: Context, reposCount: Int): List<Pair<String, Boolean>> {
        val s = state(context)
        return listOf(
            "🎉 أول رفع" to (s.totalUploads >= 1),
            "📦 10 عمليات رفع" to (s.totalUploads >= 10),
            "🚀 50 عملية رفع" to (s.totalUploads >= 50),
            "👑 100 عملية رفع" to (s.totalUploads >= 100),
            "📄 100 ملف مرفوع" to (s.totalFiles >= 100),
            "🏛️ 1000 ملف مرفوع" to (s.totalFiles >= 1000),
            "🔥 سلسلة 3 أيام" to (s.streak >= 3),
            "💥 سلسلة 7 أيام" to (s.streak >= 7),
            "🌋 سلسلة 30 يوماً" to (s.streak >= 30),
            "⚡ المستوى 5" to (s.level >= 5),
            "🌟 المستوى 10" to (s.level >= 10),
            "🗂️ 10 مستودعات" to (reposCount >= 10),
        )
    }

    // خريطة حرارية: مجموع الملفات المرفوعة لكل يوم خلال الأسابيع الأخيرة
    fun dailyHeatmap(context: Context, weeks: Int = 14): Map<Long, Int> {
        val start = System.currentTimeMillis() / 86_400_000L - weeks * 7L
        val m = HashMap<Long, Int>()
        for (e in ActivityLog.history(context)) {
            val day = e.time / 86_400_000L
            if (day >= start) m[day] = (m[day] ?: 0) + e.uploaded
        }
        return m
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
