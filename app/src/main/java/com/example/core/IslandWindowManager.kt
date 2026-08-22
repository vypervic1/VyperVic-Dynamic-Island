package com.example.core

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.model.GestureAction
import com.example.model.GestureType
import com.example.model.IslandSettings
import com.example.model.IslandState
import com.example.ui.island.VyperVicIsland
import com.example.ui.theme.VyperVicIslandTheme
import com.example.util.IslandLogger
import com.example.util.ServiceLifecycleOwner
import com.example.util.performHapticClick
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Manages overlay window lifecycle, input transparency switching, and ComposeView attachment. */
class IslandWindowManager(
    private val context: Context,
    private val scope: CoroutineScope,
    private val stateFlow: StateFlow<IslandState>,
    private val settingsFlow: StateFlow<IslandSettings>
) {
    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var composeView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var lifecycleOwner: ServiceLifecycleOwner? = null
    private val gestureExecutor = GestureActionExecutor(context)

    /** Attaches the dynamic island view tree to the WindowManager overlay. */
    fun attach() {
        if (!Settings.canDrawOverlays(context)) {
            IslandLogger.d("WindowManager", "Overlay permission not granted, skipping attach")
            return
        }

        if (composeView != null) return

        try {
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                x = settingsFlow.value.xOffset
                y = settingsFlow.value.yOffset
            }

            val owner = ServiceLifecycleOwner()
            owner.start()
            lifecycleOwner = owner

            val view = ComposeView(context).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                setViewTreeLifecycleOwner(owner)
                setViewTreeSavedStateRegistryOwner(owner)
                setViewTreeViewModelStoreOwner(owner)

                setContent {
                    VyperVicIslandTheme {
                        val state by stateFlow.collectAsState()
                        val settings by settingsFlow.collectAsState()

                        VyperVicIsland(
                            state = state,
                            settings = settings,
                            onGestureAction = { gesture ->
                                handleGesture(gesture, settings)
                            }
                        )
                    }
                }
            }

            windowManager.addView(view, params)
            composeView = view
            layoutParams = params

            // Monitor state changes to toggle touch transparency when idle
            scope.launch {
                stateFlow.collect { state ->
                    val isIdle = state is IslandState.Idle
                    setInputTransparent(isIdle)
                }
            }
        } catch (e: Exception) {
            IslandLogger.e("WindowManager", "Failed attaching island overlay window", e)
        }
    }

    /** Updates overlay position coordinates in response to settings adjustments. */
    fun updateLayout(settings: IslandSettings) {
        try {
            val view = composeView ?: return
            val params = layoutParams ?: return
            params.x = settings.xOffset
            params.y = settings.yOffset
            windowManager.updateViewLayout(view, params)
        } catch (e: Exception) {
            IslandLogger.e("WindowManager", "Error updating layout coordinates", e)
        }
    }

    /** Toggles FLAG_NOT_TOUCHABLE to eliminate input event consumption during idle resting states. */
    fun setInputTransparent(transparent: Boolean) {
        try {
            val view = composeView ?: return
            val params = layoutParams ?: return

            val flags = if (transparent) {
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            } else {
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            }

            if (params.flags != flags) {
                params.flags = flags
                windowManager.updateViewLayout(view, params)
            }
        } catch (e: Exception) {
            IslandLogger.e("WindowManager", "Error updating touchability flags", e)
        }
    }

    private fun handleGesture(gesture: GestureType, settings: IslandSettings) {
        if (settings.hapticOnGesture) {
            context.performHapticClick()
        }
        val targetAction = when (gesture) {
            GestureType.TAP -> settings.gestureTap
            GestureType.DOUBLE_TAP -> settings.gestureDoubleTap
            GestureType.LONG_PRESS -> settings.gestureLongPress
        }
        if (targetAction != GestureAction.NONE) {
            gestureExecutor.execute(targetAction)
        }
    }

    /** Safely removes the overlay view and destroys the associated lifecycle owner. */
    fun detach() {
        try {
            composeView?.let { windowManager.removeView(it) }
        } catch (e: Exception) {
            IslandLogger.e("WindowManager", "Error removing overlay view", e)
        } finally {
            composeView = null
            layoutParams = null
            lifecycleOwner?.destroy()
            lifecycleOwner = null
        }
    }
}
