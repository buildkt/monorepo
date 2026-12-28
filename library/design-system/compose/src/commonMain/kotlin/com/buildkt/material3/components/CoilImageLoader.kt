package com.buildkt.material3.components

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.svg.SvgDecoder
import okhttp3.OkHttpClient

/**
 * Coil's image loader for every platform: `PlatformContext` is the Android `Context` on Android and a placeholder on
 * desktop. OkHttp works here because both targets run on a JVM; a web target needs Coil's Ktor fetcher instead.
 */
object CoilImageLoader : SingletonImageLoader.Factory {
    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .components {
            add(SvgDecoder.Factory())
            add(
                OkHttpNetworkFetcherFactory(
                    callFactory = {
                        OkHttpClient.Builder()
                            .addInterceptor { chain ->
                                val request = chain.request().newBuilder()
                                    .header("User-Agent", "PriceTrack/1.0 (Android)")
                                    .build()
                                chain.proceed(request)
                            }
                            .build()
                    }
                )
            )
        }
        .build()
}
