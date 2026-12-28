package com.buildkt.pricetrack.server.auth

import com.buildkt.pricetrack.api.ApiRoutes.Links
import com.buildkt.pricetrack.server.AppLinks
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private val TOKEN = Regex("[A-Za-z0-9_-]{1,128}")

/**
 * The links in emails. On a phone with the app they open it (App Links, declared by `assetlinks.json`) and never reach
 * the server; anywhere else they show how to continue. The pages only explain: they don't use up the token, since mail
 * scanners open links too.
 */
fun Route.linkRoutes(links: AppLinks) {
    get("/.well-known/assetlinks.json") {
        call.respond(links.toAssetLinks())
    }
    listOf(
        Links.VERIFY_EMAIL to "Confirm your email",
        Links.RESET_PASSWORD to "Choose a new password",
    ).forEach { (path, title) ->
        get(path) {
            val token = call.request.queryParameters[Links.TOKEN]?.takeIf(TOKEN::matches)
            call.response.header(HttpHeaders.CacheControl, "no-store")
            call.response.header("Referrer-Policy", "no-referrer")
            call.response.header("Content-Security-Policy", "default-src 'none'")
            call.respondText(page(title, path, token, links.debugScheme), ContentType.Text.Html)
        }
    }
}

private fun page(title: String, path: String, token: String?, debugScheme: String?): String {
    val debugLink = if (debugScheme != null && token != null) {
        "<p><a href=\"$debugScheme:/$path?${Links.TOKEN}=$token\">Open the debug app</a></p>"
    } else {
        ""
    }
    return """
        <!DOCTYPE html>
        <html lang="en">
        <head><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>$title</title></head>
        <body>
        <h1>$title</h1>
        <p>Open this link on the phone where PriceTrack is installed.</p>
        $debugLink
        </body>
        </html>
    """.trimIndent()
}

private fun AppLinks.toAssetLinks(): List<AssetLinkDto> = if (certificateFingerprints.isEmpty()) {
    emptyList()
} else {
    listOf(
        AssetLinkDto(
            relation = listOf("delegate_permission/common.handle_all_urls"),
            target = AssetLinkTargetDto("android_app", packageName, certificateFingerprints),
        ),
    )
}

@Serializable
private data class AssetLinkDto(val relation: List<String>, val target: AssetLinkTargetDto)

@Serializable
private data class AssetLinkTargetDto(
    val namespace: String,
    @SerialName("package_name") val packageName: String,
    @SerialName("sha256_cert_fingerprints") val certificateFingerprints: List<String>,
)
