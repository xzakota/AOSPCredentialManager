import android.annotation.SuppressLint
import com.v7878.r8.annotations.DoNotObfuscate
import com.v7878.r8.annotations.DoNotObfuscateType
import com.v7878.r8.annotations.DoNotShrink
import com.v7878.r8.annotations.DoNotShrinkType
import com.v7878.unsafe.AndroidUnsafe
import com.v7878.unsafe.Reflection
import com.v7878.unsafe.invoke.Transformers
import com.v7878.vmtools.Hooks.EntryPointType
import com.v7878.zygisk.ZygoteLoader
import hooker.IHooker
import hooker.SettingsHooker
import util.AndroidLogger
import util.HookUtils

@DoNotShrinkType
@DoNotObfuscateType
@SuppressLint("PrivateApi")
object Main {
    @JvmStatic
    @DoNotShrink
    @DoNotObfuscate
    fun main() {
        val processName = ZygoteLoader.getProcessName()
        AndroidLogger.d("Injected process: $processName")

        runCatching {
            HookUtils.hook(EntryPointType.CURRENT, METHOD_UPDATE_CLASS_LOADER, EntryPointType.DIRECT) { original, frame ->
                val accessor = frame.accessor()
                val thisObject = accessor.getReference<Any>(0)
                // val addedPaths = accessor.getReference<List<String>>(1)

                Transformers.invokeExact(original, frame)
                createOrUpdateClassLoaderLocked(thisObject)
            }
        }.onFailure { throwable ->
            AndroidLogger.e("Injected error", throwable)
        }
    }

    @JvmStatic
    @DoNotShrink
    @DoNotObfuscate
    fun premain() = Unit

    fun createOrUpdateClassLoaderLocked(thisObject : Any) {
        val packageName = METHOD_GET_PKG_NAME.invokeWithArguments(thisObject)
        val classLoader = AndroidUnsafe.getObject(thisObject, OFFSET_APP_CLASS_LOADER) as? ClassLoader

        mapOf<String, Class<out IHooker>>(
            "com.android.settings" to SettingsHooker::class.java
        ).runCatching {
            forEach { (key, clazz) ->
                if (key != packageName) {
                    return
                }

                clazz.getConstructor(ClassLoader::class.java).newInstance(classLoader).init()
            }
        }.onFailure { throwable ->
            AndroidLogger.e("Hooker init failed", throwable)
        }
    }

    /////////////////////////////////////////////////////////////////////////////////////
    // class android.app.LoadedApk
    /////////////////////////////////////////////////////////////////////////////////////

    private val CLASS_LOADED_APK = Class.forName("android.app.LoadedApk")

    private val METHOD_GET_PKG_NAME = Reflection.unreflect(
        Reflection.getDeclaredMethod(CLASS_LOADED_APK, "getPackageName")
    )

    private val OFFSET_APP_CLASS_LOADER = Reflection.fieldOffset(
        Reflection.getDeclaredField(CLASS_LOADED_APK, "mClassLoader")
    )

    private val METHOD_UPDATE_CLASS_LOADER = Reflection.getDeclaredMethod(
        CLASS_LOADED_APK, "createOrUpdateClassLoaderLocked", List::class.java
    )
}
