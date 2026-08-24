package com.buildkt.material3.components

import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.svg.SvgDecoder
import okhttp3.OkHttpClient

object CoilImageLoader : SingletonImageLoader.Factory  {
    override fun newImageLoader(context: Context): ImageLoader {
        return ImageLoader.Builder(context)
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
}
