package com.buildkt.pricetrack.composition

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.buildkt.activityprovider.ActivityProvider
import com.buildkt.material3.components.CoilImageLoader
import javax.inject.Inject

open class Application :
    Application(),
    SingletonImageLoader.Factory {

    @Inject
    lateinit var activityProvider: ActivityProvider

    override fun newImageLoader(context: PlatformContext): ImageLoader = CoilImageLoader.newImageLoader(context)
}
