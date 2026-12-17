package io.github.mahdi.uploader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 5.0.0 — اختبارات وحدة للمنطق النقي (تعمل على JVM بلا جهاز أو شبكة).
 * تشغيل: ./gradlew :app:testReleaseUnitTest
 */
class LogicTests {

    // ---------- Gamification ----------

    @Test
    fun rankFor_level1_isBeginner() {
        assertEquals("مبتدئ 🌱", Gamification.rankFor(1))
    }

    @Test
    fun rankFor_progressionCoversAllBands() {
        assertEquals("مبتدئ 🌱", Gamification.rankFor(3))
        assertEquals("متمرن ⚡", Gamification.rankFor(4))
        assertEquals("محترف 🎯", Gamification.rankFor(7))
        assertEquals("خبير 🚀", Gamification.rankFor(10))
        assertEquals("بطل 🏅", Gamification.rankFor(16))
    }

    @Test
    fun rankFor_neverOutOfRange() {
        for (level in -10..200) {
            assertTrue("المستوى $level أعطى لقباً فارغاً", Gamification.rankFor(level).isNotBlank())
        }
    }

    // ---------- UploadEngine.cleanPath ----------

    @Test
    fun cleanPath_stripsTraversalAndDots() {
        assertEquals("a/b/c.txt", UploadEngine.cleanPath("../a/./b/../../c.txt"))
        assertEquals("a/b", UploadEngine.cleanPath("\\a\\b"))
        assertEquals("", UploadEngine.cleanPath("///"))
        assertEquals("x", UploadEngine.cleanPath("x"))
    }

    // ---------- SecurityUtils ----------

    @Test
    fun suggestCommitMessage_singleFile() {
        assertEquals("إضافة photo.png", SecurityUtils.suggestCommitMessage(listOf("docs/photo.png")))
    }

    @Test
    fun suggestCommitMessage_commonFolder() {
        assertEquals(
            "إضافة مجلد assets (3 ملف)",
            SecurityUtils.suggestCommitMessage(listOf("assets/a", "assets/b", "assets/c"))
        )
    }

    @Test
    fun suggestCommitMessage_empty() {
        assertEquals("", SecurityUtils.suggestCommitMessage(emptyList()))
    }

    private fun tmpFile(name: String, content: String): File =
        File.createTempFile("tmp_", name).apply {
            writeText(content)
            deleteOnExit()
        }

    @Test
    fun findSensitive_flagsPrivateKeyName() {
        val f = tmpFile(".txt", "hello")
        val found = SecurityUtils.findSensitive(
            listOf(UploadEngine.Item("keys/id_rsa", 5L, f))
        )
        assertTrue("id_rsa لم يُكشف", "keys/id_rsa" in found)
    }

    @Test
    fun findSensitive_flagsSecretPatternInText() {
        val f = tmpFile(".txt", "token = ghp_" + "A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5")
        val found = SecurityUtils.findSensitive(
            listOf(UploadEngine.Item("src/config.txt", f.length(), f))
        )
        assertTrue("النمط السري لم يُكشف", "src/config.txt" in found)
    }

    @Test
    fun findSensitive_passesCleanFiles() {
        val f = tmpFile(".txt", "just a normal readme file, nothing secret here")
        val found = SecurityUtils.findSensitive(
            listOf(UploadEngine.Item("README.md", f.length(), f))
        )
        assertTrue("ملف نظيف وُسم بالخطأ: $found", found.isEmpty())
    }

    // ---------- ShareHosts.t4tName (محرك Top4toP) ----------

    @Test
    fun t4tName_removesForbiddenChars() {
        assertEquals("my file___.txt", ShareHosts.t4tName("my file<>:.txt"))
    }

    @Test
    fun t4tName_hiddenFileGetsBinExtension() {
        assertEquals("hidden.bin", ShareHosts.t4tName(".hidden"))
    }

    @Test
    fun t4tName_emptyBecomesFileBin() {
        assertEquals("file.bin", ShareHosts.t4tName(""))
    }

    @Test
    fun t4tName_longNameKeepsTailAndExtension() {
        val long = "x".repeat(130) + ".apk"
        val out = ShareHosts.t4tName(long)
        assertTrue("الاسم أطول من الحد: ${out.length}", out.length <= 115)
        assertTrue("الامتداد ضاع", out.endsWith(".apk"))
    }
}
