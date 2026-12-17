package repro

expect sealed class Base() {
    open fun isSupported(): Boolean
}

// DotKt 0.9.37: error "class 'Leaf' is not abstract and does not implement abstract base class member"
// on this line, although the actual Leaf below does implement `payload`.
expect class Leaf(value: Int) : Base
