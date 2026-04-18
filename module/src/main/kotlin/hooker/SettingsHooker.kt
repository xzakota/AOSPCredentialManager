package hooker

import android.annotation.SuppressLint
import android.credentials.CredentialManager
import com.v7878.unsafe.Reflection
import com.v7878.unsafe.invoke.EmulatedStackFrame
import com.v7878.unsafe.invoke.Transformers
import com.v7878.vmtools.Hooks.EntryPointType
import util.AndroidLogger
import util.HookUtils

@SuppressLint("PrivateApi")
class SettingsHooker(classLoader : ClassLoader) : IHooker(classLoader) {
    @Throws(Throwable::class)
    override fun init() {
        val clazz = classLoader.runCatching {
            loadClass(CLASS_NAME_PREF_CONTROLLER)
        }.getOrElse {
            AndroidLogger.e("Class[$CLASS_NAME_PREF_CONTROLLER] not found", it)
            return
        }

        val method = runCatching {
            Reflection.getDeclaredMethod(
                clazz, METHOD_NAME_GET_PROVIDER_INFOS,
                CredentialManager::class.java, Int::class.java
            )
        }.getOrElse {
            AndroidLogger.e("Method[$METHOD_NAME_GET_PROVIDER_INFOS] not found", it)
            return
        }

        HookUtils.hook(EntryPointType.CURRENT, method, EntryPointType.DIRECT) { original, frame ->
            frame.accessor().runCatching {
                val manager = getReference<CredentialManager>(0)
                val userId = getInt(1)

                val returnType = frame.type().returnType()
                if (returnType == List::class.java) {
                    // 3 -> CredentialManager.PROVIDER_FILTER_USER_PROVIDERS_INCLUDING_HIDDEN
                    val result = METHOD_GET_PROVIDER_SERVICES.invokeWithArguments(manager, userId, 3)
                    setValue(EmulatedStackFrame.RETURN_VALUE_IDX, result)
                } else {
                    error("Unknown return type: $returnType")
                }
            }.onFailure {
                AndroidLogger.e("Invoke getCredentialProviderServices failed", it)
                Transformers.invokeExact(original, frame)
            }
        }
    }

    private companion object {
        /////////////////////////////////////////////////////////////////////////////////////
        // com.android.settings.applications.credentials.DefaultCombinedPreferenceController
        /////////////////////////////////////////////////////////////////////////////////////

        private const val CLASS_NAME_PREF_CONTROLLER = "com.android.settings.applications.credentials.DefaultCombinedPreferenceController"

        private const val METHOD_NAME_GET_PROVIDER_INFOS = "getCombinedProviderInfos"

        /////////////////////////////////////////////////////////////////////////////////////
        // class android.credentials.CredentialManager
        /////////////////////////////////////////////////////////////////////////////////////

        private val METHOD_GET_PROVIDER_SERVICES = Reflection.unreflect(
            Reflection.getDeclaredMethod(
                CredentialManager::class.java, "getCredentialProviderServices",
                Int::class.java, Int::class.java
            )
        )
    }
}
