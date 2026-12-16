package fr.retrolauncher.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppInfo(val label: String, val packageName: String, val icone: ImageBitmap?)

class MainActivity : ComponentActivity() {

    /** Incrémenté quand on appuie sur Accueil alors que le launcher est déjà affiché. */
    private val retourAccueil = mutableIntStateOf(0)

    /** Incrémenté à chaque retour sur le launcher, pour relire la liste des applis. */
    private val recharger = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("reglages", MODE_PRIVATE)

        val actions = Actions(
            ouvrirAppli = { app -> packageManager.getLaunchIntentForPackage(app.packageName)?.let { ouvrir(it) } },
            composer = { numero ->
                ouvrir(Intent(Intent.ACTION_DIAL, if (numero.isEmpty()) null else Uri.parse("tel:$numero")))
            },
            reglages = { ouvrir(Intent(Settings.ACTION_SETTINGS)) },
            navigateur = { ouvrir(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER)) },
            appareilPhoto = { ouvrir(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)) },
            choisirLauncher = { ouvrir(Intent(Settings.ACTION_HOME_SETTINGS)) },
        )

        setContent {
            var applis by remember { mutableStateOf(emptyList<AppInfo>()) }
            val cle = recharger.intValue
            LaunchedEffect(cle) {
                applis = withContext(Dispatchers.Default) { chargerApplis() }
            }
            Launcher(
                applis = applis,
                retourAccueil = retourAccueil.intValue,
                themeInitial = prefs.getInt("theme", 0),
                onTheme = { prefs.edit().putInt("theme", it).apply() },
                actions = actions,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        recharger.intValue++
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        retourAccueil.intValue++
    }

    /** Toutes les applis lançables, avec leur icône, triées par nom. */
    private fun chargerApplis(): List<AppInfo> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val icone = try {
                    info.loadIcon(pm).toBitmap(96, 96).asImageBitmap()
                } catch (e: Exception) {
                    null
                }
                AppInfo(info.loadLabel(pm).toString(), info.activityInfo.packageName, icone)
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun ouvrir(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Aucune appli ne sait gérer cette action : on ignore.
        }
    }
}
