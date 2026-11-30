package app.reelbrain

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.app.Activity
import android.os.Bundle

/**
 * Android never restarts a force-stopped app on its own, so the blocker cannot come back after Force stop. Settings disables
 * Force stop for an active device admin, so the user can opt in to that. No admin policies are used.
 */
class ForceStopGuard : DeviceAdminReceiver() {
    companion object {
        fun component(ctx: Context) = ComponentName(ctx, ForceStopGuard::class.java)
        fun active(ctx: Context) = ctx.getSystemService(DevicePolicyManager::class.java).isAdminActive(component(ctx))
        fun request(ctx: Context): Intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component(ctx))
            .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Turns off Force stop for Reel Analyser, so the blocker and time limits can't be switched off by force stopping the app. " +
                    "No other device controls are used. Turn it off here, or in the app, before uninstalling.")
        fun remove(ctx: Context) = ctx.getSystemService(DevicePolicyManager::class.java).removeActiveAdmin(component(ctx))
    }

    override fun onEnabled(context: Context, intent: Intent) = LimitsService.sync(context)

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence =
        "Force stop protection goes off: force stopping Reel Analyser will switch off the blocker until you open the app again."
}

/** Settings closes the Activate screen at once when it is opened as a new task, so it is opened from here, in our task. */
class ForceStopGuardActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (ForceStopGuard.active(this)) finish() else startActivityForResult(ForceStopGuard.request(this), 8)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) = finish()
}
