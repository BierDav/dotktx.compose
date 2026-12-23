package java.util.concurrent

inline fun <T> synchronized(lock: Any, block: () -> T): T {
    System.Threading.Monitor.Enter(lock)
    try { return block() } finally { System.Threading.Monitor.Exit(lock) }
}

class AtomicInteger {
    private var value = 0
    fun get() = synchronized(this) { value }
    fun incrementAndGet() = synchronized(this) { ++value }
    fun decrementAndGet() = synchronized(this) { --value }
    fun getAndIncrement() = synchronized(this) { value++ }
}

class ConcurrentLinkedQueue<T> {
    private val items = mutableListOf<T>()
    operator fun plusAssign(item: T) { synchronized(this) { items.add(item) } }
    fun toList(): List<T> = synchronized(this) { items.toList() }
}
