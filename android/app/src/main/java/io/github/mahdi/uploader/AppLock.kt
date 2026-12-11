package io.github.mahdi.uploader

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

// 5.0.0: قفل التطبيق البيومتري — بصمة/وجه مع جلسة فك واحدة لكل تشغيل
object AppLock {

    private const val PREFS = "uploader_ui"
    private const val KEY_PREF = "app_lock_pref" // نية المستخدم محفوظة حتى لو الجهاز بلا بصمة حالياً

    private var unlocked = false
    private var prompting = false

    /** إعداد المستخدم: هل يريد القفل؟ */
    fun isPrefOn(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_PREF, false)

    /** هل الجهاز يدعم البصمة/الوجه مع قفل شاشة مفعّل؟ */
    fun available(context: Context): Boolean =
        BiometricManager.from(context).canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS

    /** القفل فعّال فعلياً = مفعّل بالإعداد + مدعوم بالجهاز */
    fun isEnabled(context: Context): Boolean = isPrefOn(context) && available(context)

    fun setPref(context: Context, value: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_PREF, value).apply()
        if (!value) unlocked = false
    }

    fun unlockSession() {
        unlocked = true
    }

    fun lockSession() {
        unlocked = false
    }

    /** هل يجب عرض بوابة القفل الآن؟ (لا شيء يُحمى قبل تسجيل الدخول) */
    fun needsGate(context: Context): Boolean =
        Store.token(context).isNotEmpty() && isEnabled(context) && !unlocked

    /**
     * عرض نافذة البصمة/الوجه.
     * onResult(true) عند النجاح — onResult(false) عند الإلغاء أو الخطأ.
     */
    fun prompt(activity: FragmentActivity, onResult: (Boolean) -> Unit) {
        if (prompting) return
        prompting = true
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    prompting = false
                    unlocked = true
                    onResult(true)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    prompting = false
                    onResult(false)
                }
            })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.lock_title))
            .setSubtitle(activity.getString(R.string.lock_subtitle))
            .setNegativeButtonText(activity.getString(R.string.lock_cancel))
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            .build()
        prompt.authenticate(info)
    }
}
