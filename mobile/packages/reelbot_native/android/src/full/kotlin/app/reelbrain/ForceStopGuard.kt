package app.reelbrain

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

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
