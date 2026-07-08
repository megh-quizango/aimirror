package com.quizangomedia.casttotv

import android.content.Context
import androidx.activity.ComponentActivity
import com.quizangomedia.casttotv.utils.LocaleHelper

open class BaseActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLocale(newBase))
    }
}
