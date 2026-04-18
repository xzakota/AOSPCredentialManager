package util

import com.v7878.vmtools.HookTransformer
import com.v7878.vmtools.Hooks
import com.v7878.vmtools.Hooks.EntryPointType
import java.lang.reflect.Executable

object HookUtils {
    @JvmStatic
    fun hook(
        targetType : EntryPointType,
        target : Executable,
        hookerType : EntryPointType,
        hooker: HookTransformer
    ) = Hooks.hook(target, targetType, hooker, hookerType)

    @JvmStatic
    fun hookSwap(
        targetType : EntryPointType,
        target : Executable,
        hookerType : EntryPointType,
        hooker: Executable
    ) = Hooks.hookSwap(target, targetType, hooker, hookerType)
}
