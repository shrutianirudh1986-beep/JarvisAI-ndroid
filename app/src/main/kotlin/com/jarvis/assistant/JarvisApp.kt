package com.jarvis.assistant

import android.app.Application
import com.jarvis.assistant.data.BackendClient
import com.jarvis.assistant.data.SecureSettings

/** Manual dependency container: one place that builds shared objects. */
class AppContainer(app: Application) {
    val settings = SecureSettings(app)
    val backend = BackendClient(app)
}

class JarvisApp : Application() {
    val container by lazy { AppContainer(this) }
}
