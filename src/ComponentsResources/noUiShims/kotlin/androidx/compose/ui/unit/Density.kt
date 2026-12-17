// DotKtX stub until androidx.compose.ui is ported: only what ResourceEnvironment.kt uses.
package androidx.compose.ui.unit

interface Density {
    val density: Float
    val fontScale: Float
}

fun Density(density: Float, fontScale: Float = 1f): Density = DensityImpl(density, fontScale)

private data class DensityImpl(override val density: Float, override val fontScale: Float) : Density
