package com.buildkt.material3.components

import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.svg.SvgDecoder

object CoilImageLoader : SingletonImageLoader.Factory  {

    override fun newImageLoader(context: Context): ImageLoader {
        return ImageLoader
            .Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }
}
