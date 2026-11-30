package com.app.nosatmosphereeffect.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.aethra.shell.AethraActivity
import com.aethra.shell.AethraSection

/**
 * Legacy component of the wallpaper gallery. The launcher icon, pinned shortcuts and older intents still point here,
 * so it stays declared, but the gallery itself now lives in the Aethra shell (Wallpapers section). It forwards
 * every launch there and finishes without drawing anything.
 */
class ProfilesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isLauncher = intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_LAUNCHER)
        startActivity(
            Intent(this, AethraActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .apply { if (!isLauncher) putExtra(AethraSection.EXTRA_SECTION, AethraSection.WALLPAPERS.id) }
        )
        finish()
    }
}
