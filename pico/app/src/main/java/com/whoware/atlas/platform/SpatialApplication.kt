package com.whoware.atlas.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.whoware.atlas.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
