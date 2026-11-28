package com.app.nosatmosphereeffect.tiles

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.app.nosatmosphereeffect.activity.ProfilesActivity

/** Opens the profile gallery only after the user has unlocked the device. */
class ProfilesTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply { label = "Fondos"; state = Tile.STATE_INACTIVE; updateTile() }
    }

    override fun onClick() {
        super.onClick()
        unlockAndRun {
            val intent = Intent(this, ProfilesActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            val pending = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (Build.VERSION.SDK_INT >= 34) startActivityAndCollapse(pending)
            else startActivityAndCollapse(intent)
        }
    }
}
