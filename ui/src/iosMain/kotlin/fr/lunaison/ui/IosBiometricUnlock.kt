package fr.lunaison.ui

import kotlinx.cinterop.ExperimentalForeignApi
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class)
internal class IosBiometricUnlock : BiometricUnlock {
    private var activeContext: LAContext? = null

    override val available: Boolean
        get() {
            val context = LAContext()
            return try {
                context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, error = null)
            } finally {
                context.invalidate()
            }
        }

    override fun authenticate(title: String, cancelLabel: String, onSuccess: () -> Unit) {
        if (activeContext != null) return
        val context = LAContext()
        if (!context.canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, error = null)) {
            context.invalidate()
            return
        }
        activeContext = context
        context.localizedCancelTitle = cancelLabel
        context.localizedFallbackTitle = ""
        context.evaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, localizedReason = title) { success, _ ->
            dispatch_async(dispatch_get_main_queue()) {
                activeContext = null
                context.invalidate()
                if (success) onSuccess()
            }
        }
    }
}
