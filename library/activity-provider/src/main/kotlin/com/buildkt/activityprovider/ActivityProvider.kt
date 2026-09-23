package com.buildkt.activityprovider

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class ActivityProvider @Inject constructor(application: Application?) {
    private var currentActivityReference = WeakReference<Activity>(null)

    open val currentActivity: Activity?
        get() = currentActivityReference.get()

    init {
        application?.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                currentActivityReference = WeakReference(activity)
            }

            override fun onActivityStarted(activity: Activity) {
                currentActivityReference = WeakReference(activity)
            }

            override fun onActivityResumed(activity: Activity) {
                currentActivityReference = WeakReference(activity)
            }

            override fun onActivityPaused(activity: Activity) {}

            override fun onActivityStopped(activity: Activity) {}

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

            override fun onActivityDestroyed(activity: Activity) {
                if (currentActivityReference.get() == activity) {
                    currentActivityReference.clear()
                }
            }
        })
    }

    constructor() : this(null)
}

fun ActivityProvider.requireCurrentActivity() = currentActivity ?: error("No active activity found")
