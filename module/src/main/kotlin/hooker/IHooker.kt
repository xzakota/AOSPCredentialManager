package hooker

abstract class IHooker(protected val classLoader : ClassLoader) {
    abstract fun init()
}
