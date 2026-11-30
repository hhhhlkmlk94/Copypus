package com.emilioaugust.copypus

import com.emilioaugust.copypus.data.enums.AppLanguage
import com.emilioaugust.copypus.data.repository.SnippetRepository
import com.emilioaugust.copypus.utils.ClipboardType
import com.emilioaugust.copypus.utils.detectClipboardType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LocalizationAndUtilsTest {
    @Test
    fun chineseLanguageIsDefaultFirstOptionWithValidBcp47Tag() {
        assertEquals(AppLanguage.CHINESE, AppLanguage.entries.first())
        assertEquals("zh-CN", AppLanguage.CHINESE.code)

        val locale = Locale.forLanguageTag(AppLanguage.CHINESE.code)
        assertEquals("zh", locale.language)
        assertEquals("CN", locale.country)
    }

    @Test
    fun allExpectedLanguagesAreRegistered() {
        val codes = AppLanguage.entries.map { it.code }
        assertEquals(listOf("zh-CN", "en", "ru", "es"), codes)
    }

    @Test
    fun snippetKeyRegexAcceptsChineseAndAsciiKeys() {
        assertTrue(SnippetRepository.KEY_REGEX.matches("邮箱"))
        assertTrue(SnippetRepository.KEY_REGEX.matches("work_email-1"))
        assertFalse(SnippetRepository.KEY_REGEX.matches("bad key"))
        assertFalse(SnippetRepository.KEY_REGEX.matches(""))
    }

    @Test
    fun clipboardTypeDetectionHandlesLinksCodeAndText() {
        assertEquals(ClipboardType.LINK, detectClipboardType("https://github.com/emilioaugust/Copypus"))
        assertEquals(ClipboardType.CODE, detectClipboardType("fun main() { println(1) }"))
        assertEquals(ClipboardType.TEXT, detectClipboardType("你好，这是一段普通文本"))
    }
}
