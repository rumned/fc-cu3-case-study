plugins {
    id("com.android.application") version "8.13.0" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    // KSP generates the Room code. Its version must start with the Kotlin version above.
    id("com.google.devtools.ksp") version "2.0.21-1.0.27" apply false
}
