package com.godson.skim

import android.app.Application

class SkimApplication : Application() {
    val container by lazy { AppContainer(this) }
}
