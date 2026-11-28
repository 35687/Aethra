package com.app.nosatmosphereeffect.profiles

/** Narrows Samsung's shortcut result to the routine launcher on One UI. */
internal object SamsungRoutineShortcutPolicy {
    const val PACKAGE = "com.samsung.android.app.routines"
    const val CREATE_SHORTCUT_ACTION = "android.intent.action.CREATE_SHORTCUT"
    const val SHORTCUT_LAUNCH_CLASS = "com.samsung.android.app.routines.ui.shortcut.ShortcutLaunchActivity"
    const val ROUTINE_UUID_EXTRA = "EXTRA_KEY_ROUTINE_UUID"

    fun canLink(componentPackage: String?, componentClass: String?): Boolean =
        componentPackage == PACKAGE && componentClass == SHORTCUT_LAUNCH_CLASS

    fun hasRoutineUuid(value: Any?): Boolean = when (value) {
        is Long -> value != 0L
        is Int -> value != 0
        is String -> value.isNotBlank()
        else -> false
    }
}
