package com.buildkt.backend.auth

/** Keeps the tokens instead of emailing them. */
internal class RecordingAuthEmails : AuthEmails {
    data class Sent(val kind: String, val to: String, val token: String)

    val sent = mutableListOf<Sent>()

    fun verification(to: String) = sent.last { it.kind == "verify" && it.to == to }.token

    fun reset(to: String) = sent.last { it.kind == "reset" && it.to == to }.token

    override suspend fun sendVerification(to: String, token: String) {
        sent += Sent("verify", to, token)
    }

    override suspend fun sendPasswordReset(to: String, token: String) {
        sent += Sent("reset", to, token)
    }
}
