import androidx.lifecycle.ClrMainDispatcher
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

/** A single-threaded UI loop standing in for the host's (Tizen/WinUI/AppKit) event loop. */
object Loop {
    private val queue = ArrayDeque<() -> Unit>()
    val mainThreadId = System.Environment.CurrentManagedThreadId

    fun post(block: () -> Unit) {
        check(System.Environment.CurrentManagedThreadId == mainThreadId) { "post from another thread" }
        queue.addLast(block)
    }

    fun pump() {
        while (queue.isNotEmpty()) queue.removeFirst().invoke()
    }
}

class Owner : LifecycleOwner {
    val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry
}

class CounterViewModel : ViewModel() {
    var count = 0
    val log = ArrayList<String>()

    fun start(): Job =
        viewModelScope.launch {
            count++
            log.add("vm: first step ran immediately")
            yield()
            count++
            log.add("vm: resumed after yield (count=$count)")
            try {
                awaitCancellation()
            } finally {
                log.add("vm: scope cancelled")
            }
        }

    override fun onCleared() {
        log.add("vm: onCleared")
    }
}

fun main() {
    // 1. LifecycleRegistry without a host dispatcher (isMainThread() defaults to true).
    val owner = Owner()
    owner.registry.addObserver(
        LifecycleEventObserver { _, event -> println("observer: $event") }
    )
    owner.registry.currentState = Lifecycle.State.CREATED
    owner.registry.currentState = Lifecycle.State.STARTED
    owner.registry.currentState = Lifecycle.State.RESUMED
    println("state: ${owner.registry.currentState}")

    // 2. The host installs Dispatchers.Main.
    ClrMainDispatcher.install(post = { block -> Loop.post(block) }, isMainThread = { System.Environment.CurrentManagedThreadId == Loop.mainThreadId })
    println("installed: ${ClrMainDispatcher.dispatcher} / ${ClrMainDispatcher.dispatcher?.immediate}")

    // 3. ViewModel with viewModelScope on Dispatchers.Main.immediate.
    val store = ViewModelStore()
    val storeOwner = object : ViewModelStoreOwner {
        override val viewModelStore: ViewModelStore = store
    }
    val factory = viewModelFactory { initializer { CounterViewModel() } }
    val vm = ViewModelProvider.create(storeOwner, factory)[CounterViewModel::class]
    val same = ViewModelProvider.create(storeOwner, factory)[CounterViewModel::class]
    println("same instance: ${vm === same}")
    val job = vm.start()
    println("after launch: count=${vm.count}")
    Loop.pump()
    println("after pump: count=${vm.count}")
    store.clear()
    Loop.pump()
    vm.log.forEach(::println)
    println("vm job cancelled: ${job.isCancelled}")

    // 4. repeatOnLifecycle on the lifecycle's coroutineScope.
    val owner2 = Owner()
    owner2.registry.currentState = Lifecycle.State.CREATED
    owner2.lifecycle.coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
        owner2.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            println("repeat: started")
            try {
                awaitCancellation()
            } finally {
                println("repeat: stopped")
            }
        }
        println("repeat: lifecycle destroyed")
    }
    Loop.pump()
    owner2.registry.currentState = Lifecycle.State.RESUMED
    Loop.pump()
    owner2.registry.currentState = Lifecycle.State.CREATED
    Loop.pump()
    owner2.registry.currentState = Lifecycle.State.STARTED
    Loop.pump()
    owner2.registry.currentState = Lifecycle.State.DESTROYED
    Loop.pump()

    // 5. Back to the first owner: tear it down.
    owner.registry.currentState = Lifecycle.State.DESTROYED
    println("state: ${owner.registry.currentState}")
    println("DONE")
}
