/**
 * ============================================================================
 * PROJETO: Copilot Ultra 3D System (Boot & Package Update Receiver — 10/10)
 * ============================================================================
 */

package com.seuprojeto.copilot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.seuprojeto.copilot.automation.engine.ZeroConfigAutoBootstrap

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val appCtx = context.applicationContext
            runCatching { CopilotSettings.init(appCtx) }
            runCatching { ZeroConfigAutoBootstrap.inicializarDeFabrica(appCtx) }
            runCatching { MissionEngine.resetarDiaSePreciso(appCtx) }
            runCatching { LivingMemory.garantirDigestDiario(appCtx) }
            runCatching { AutoRevive.agendar(appCtx) }
            runCatching { AutoRevive.garantirServicos(appCtx) }
        }
    }
}
