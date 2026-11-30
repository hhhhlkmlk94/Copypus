package com.emilioaugust.copypus.utils

import android.content.Context
import android.content.res.Configuration
import com.emilioaugust.copypus.data.datastore.SettingsDataStore
import java.util.Locale

object LocaleHelper {
    fun setLocale(context: Context, lang: String): Context {
        val locale = Locale.forLanguageTag(lang)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }

    suspend fun withSavedLocale(context: Context): Context {
        val appContext = context.applicationContext ?: return context
        val language = SettingsDataStore(appContext).getAppLanguage()
        return setLocale(context, language.code)
    }
}