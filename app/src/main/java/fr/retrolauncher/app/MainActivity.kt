package fr.retrolauncher.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FondLcd = Color(0xFFC3C95B)   // jaune-vert des écrans LCD rétro
private val PixelLcd = Color(0xFF1E2410)  // pixels sombres
private val Coque = Color(0xFF111111)     // corps du téléphone

data class AppInfo(val label: String, val packageName: String)

enum class Ecran { ACCUEIL, MENU }

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var ecran by remember { mutableStateOf(Ecran.ACCUEIL) }
            // Retour depuis le menu = revenir à l'accueil. Sur l'accueil, on ne fait rien.
            BackHandler(enabled = ecran != Ecran.ACCUEIL) { ecran = Ecran.ACCUEIL }

            Box(
                Modifier
                    .fillMaxSize()
                    .background(Coque)
                    .systemBarsPadding()
                    .padding(16.dp)
            ) {
                when (ecran) {
                    Ecran.ACCUEIL -> Accueil(
                        onAllerA = { ouvrir(Intent(Intent.ACTION_DIAL)) },
                        onMenu = { ecran = Ecran.MENU },
                        onReglages = { ouvrir(Intent(Settings.ACTION_SETTINGS)) },
                    )
                    Ecran.MENU -> Menu(
                        applis = remember { listerApplis() },
                        onOuvrir = { ouvrirAppli(it) },
                        onRetour = { ecran = Ecran.ACCUEIL },
                    )
                }
            }
        }
    }

    /** Liste toutes les applis qui ont une icône dans le tiroir, triées par nom. */
    private fun listerApplis(): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .map { AppInfo(it.loadLabel(packageManager).toString(), it.activityInfo.packageName) }
            .filter { it.packageName != packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun ouvrirAppli(app: AppInfo) {
        packageManager.getLaunchIntentForPackage(app.packageName)?.let { ouvrir(it) }
    }

    private fun ouvrir(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Aucune appli ne sait gérer cette action : on ignore pour l'instant.
        }
    }
}

@Composable
fun TexteLcd(texte: String, taille: TextUnit, modifier: Modifier = Modifier) {
    Text(texte, color = PixelLcd, fontSize = taille, fontFamily = FontFamily.Monospace, modifier = modifier)
}

@Composable
fun Logo() {
    Text(
        "RETRO",
        color = Color.White,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 4.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
    )
}

@Composable
fun EcranLcd(modifier: Modifier, contenu: @Composable () -> Unit) {
    Box(modifier.clip(RoundedCornerShape(12.dp)).background(FondLcd)) { contenu() }
}

@Composable
fun Accueil(onAllerA: () -> Unit, onMenu: () -> Unit, onReglages: () -> Unit) {
    var maintenant by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            maintenant = LocalDateTime.now()
            delay(1_000)
        }
    }
    val date = maintenant.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH))
    val heure = maintenant.format(DateTimeFormatter.ofPattern("HH:mm"))

    Column(Modifier.fillMaxSize()) {
        Logo()
        EcranLcd(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                Spacer(Modifier.weight(1f))
                TexteLcd(date, 20.sp, Modifier.align(Alignment.CenterHorizontally))
                TexteLcd(heure, 48.sp, Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TexteLcd("Aller à", 18.sp, Modifier.clickable(onClick = onAllerA).padding(8.dp))
                    TexteLcd("Menu", 18.sp, Modifier.clickable(onClick = onMenu).padding(8.dp))
                    TexteLcd("Réglages", 18.sp, Modifier.clickable(onClick = onReglages).padding(8.dp))
                }
            }
        }
    }
}

@Composable
fun Menu(applis: List<AppInfo>, onOuvrir: (AppInfo) -> Unit, onRetour: () -> Unit) {
    var selection by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        Logo()
        EcranLcd(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.fillMaxSize().padding(8.dp)) {
                TexteLcd("Menu", 20.sp, Modifier.align(Alignment.CenterHorizontally))
                LazyColumn(Modifier.weight(1f)) {
                    itemsIndexed(applis) { index, app ->
                        val choisie = index == selection
                        Text(
                            app.label,
                            color = if (choisie) FondLcd else PixelLcd,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (choisie) PixelLcd else Color.Transparent)
                                // 1er appui : sélectionne. 2e appui : ouvre.
                                .clickable { if (choisie) onOuvrir(app) else selection = index }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TexteLcd(
                        "Ouvrir", 18.sp,
                        Modifier.clickable { applis.getOrNull(selection)?.let(onOuvrir) }.padding(8.dp),
                    )
                    TexteLcd("Retour", 18.sp, Modifier.clickable(onClick = onRetour).padding(8.dp))
                }
            }
        }
    }
}
