package com.app.nosatmosphereeffect.profiles

/** Guards actions that write current wallpaper state into a saved profile. */
internal object ProfileSelectionPolicy {
    fun canSaveCurrentInto(targetProfileId: String?, activeProfileId: String?): Boolean =
        targetProfileId != null && targetProfileId == activeProfileId

    fun needsActivation(targetProfileId: String?, activeProfileId: String?): Boolean =
        targetProfileId != null && targetProfileId != activeProfileId
}
