// InvalidCastException at `fails`: ComposableLambdaImpl to Decorator. Needs DotKtX.AndroidX.Compose.Runtime and the Compose compiler plugin.
import androidx.compose.runtime.Composable

fun interface Decorator {
    @Composable fun Decoration(inner: @Composable () -> Unit)
}

val works = object : Decorator {
    @Composable override fun Decoration(inner: @Composable () -> Unit) = inner()
}

val fails = Decorator { it() }

fun main() = println("$works $fails")
