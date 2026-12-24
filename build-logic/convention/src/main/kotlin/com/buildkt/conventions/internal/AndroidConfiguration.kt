package com.buildkt.conventions.internal

internal data object AndroidConfiguration {
    /** The JDK that compiles the code and runs the unit tests. */
    const val JDK_VERSION = 21

    /**
     * The bytecode every module compiles to. Older than [JDK_VERSION] so that projects using the published libraries
     * don't need Java 21, and Gradle can still load `:library:lint-rules` and the KSP processor when it runs on Java 17.
     */
    const val JVM_TARGET_VERSION = 17

    const val SDK_COMPILE_VERSION = 37
    const val SDK_COMPILE_MINOR_VERSION = 2
    const val SDK_MIN_VERSION = 26
}
