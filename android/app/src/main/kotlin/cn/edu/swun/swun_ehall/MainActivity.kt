package cn.edu.swun.swun_ehall

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cn.edu.swun.swun_ehall.data.http.WebViewHost
import cn.edu.swun.swun_ehall.data.update.UpdateClient
import cn.edu.swun.swun_ehall.data.update.UpdateDownload
import cn.edu.swun.swun_ehall.ui.SwunApp
import cn.edu.swun.swun_ehall.ui.theme.applyPredictiveBack

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val skipSplash = SwunApplication.pickingMedia
        SwunApplication.markPickingMedia(application, false)
        WebViewHost.bind(this)
        enableEdgeToEdge()
        applyPredictiveBack(this, getSharedPreferences("swun_theme", 0).getBoolean("predictiveBack", false))
        setContent { SwunApp(playSplash = savedInstanceState == null && !skipSplash) }
        handleUpdateIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUpdateIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        WebViewHost.bind(this)
    }

    override fun onDestroy() {
        WebViewHost.unbind(this)
        super.onDestroy()
    }

    private fun handleUpdateIntent(intent: Intent?) {
        if (intent?.action != UpdateDownload.ACTION_INSTALL) return
        val path = intent.getStringExtra(UpdateDownload.EXTRA_PATH).orEmpty()
        val file = UpdateClient.resolveSafeApk(this, path) ?: return
        UpdateClient.install(this, file)
    }
}
