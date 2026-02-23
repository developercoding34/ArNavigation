package com.dursunkatar.arnavigation

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt Application class for AR Navigation.
 * This class initializes Hilt's dependency injection component.
 * Referenced in AndroidManifest.xml via android:name=".ArNavigationApp".
 */
@HiltAndroidApp
class ArNavigationApp : Application()
