package com.buildkt.backend.auth

import com.password4j.Argon2Function
import com.password4j.BcryptFunction
import com.password4j.Password
import com.password4j.types.Argon2

/**
 * Hashes passwords with Argon2id (OWASP's recommended parameters: 19 MiB, 2 iterations, 1 lane) and verifies them.
 *
 * [verify] also accepts bcrypt hashes (`$2a$`, `$2b$`, `$2y$`), which is what Supabase and most hosted auth services
 * store, so imported accounts keep their passwords; [needsRehash] tells the caller to upgrade them on the next login.
 */
class PasswordHasher {

    fun hash(password: String): String = Password.hash(password).addRandomSalt(SALT_BYTES).with(argon2).result

    fun verify(password: String, hash: String): Boolean = runCatching {
        when {
            hash.startsWith("\$argon2") -> Password.check(password, hash).with(Argon2Function.getInstanceFromHash(hash))
            hash.startsWith("\$2") -> Password.check(password, hash).with(BcryptFunction.getInstanceFromHash(hash))
            else -> false
        }
    }.getOrDefault(false)

    /** `true` if [hash] isn't Argon2id with the current parameters. */
    fun needsRehash(hash: String): Boolean = !hash.startsWith(CURRENT_PREFIX)

    private companion object {
        const val SALT_BYTES = 16
        const val MEMORY_KIB = 19_456
        const val ITERATIONS = 2
        const val PARALLELISM = 1
        const val OUTPUT_BYTES = 32
        const val CURRENT_PREFIX = "\$argon2id\$v=19\$m=$MEMORY_KIB,t=$ITERATIONS,p=$PARALLELISM\$"

        val argon2: Argon2Function =
            Argon2Function.getInstance(MEMORY_KIB, ITERATIONS, PARALLELISM, OUTPUT_BYTES, Argon2.ID)
    }
}
