package fr.retrolauncher.app

import android.os.BatteryManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime

/** Cadre de l'écran LCD. */
@Composable
fun EcranLcd(fond: Color, modifier: Modifier, contenu: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(fond).padding(10.dp),
        content = contenu,
    )
}

@Composable
fun TexteLcd(
    texte: String,
    couleur: Color,
    taille: TextUnit,
    modifier: Modifier = Modifier,
    alignement: TextAlign? = null,
) {
    Text(
        texte,
        color = couleur,
        fontSize = taille,
        fontFamily = FontFamily.Monospace,
        textAlign = alignement,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Heure courante, mise à jour chaque seconde. */
@Composable
fun maintenant(): LocalDateTime {
    var instant by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            instant = LocalDateTime.now()
            delay(1_000)
        }
    }
    return instant
}

/** Niveau de batterie en %, relu toutes les 30 secondes. */
@Composable
fun niveauBatterie(): Int {
    val contexte = LocalContext.current
    var niveau by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        val gestionnaire = contexte.getSystemService(BatteryManager::class.java)
        while (true) {
            niveau = gestionnaire?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 0
            delay(30_000)
        }
    }
    return niveau
}

/** Ligne du haut de l'écran : heure à gauche, titre au centre, batterie à droite. */
@Composable
fun BarreEtat(titre: String, couleur: Color) {
    val batterie = niveauBatterie()
    val heure = maintenant()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TexteLcd("%02d:%02d".format(heure.hour, heure.minute), couleur, 12.sp, Modifier.weight(1f))
        TexteLcd(titre, couleur, 16.sp, Modifier.weight(2f), TextAlign.Center)
        TexteLcd("$batterie%", couleur, 12.sp, Modifier.weight(1f), TextAlign.End)
    }
}

/** Libellés des trois touches contextuelles, en bas de l'écran. Touchables aussi. */
@Composable
fun LibellesSoft(
    gauche: String,
    centre: String,
    droite: String,
    couleur: Color,
    onTouche: (Touche) -> Unit,
) {
    Row(Modifier.fillMaxWidth()) {
        TexteLcd(gauche, couleur, 16.sp, Modifier.weight(1f).clickable { onTouche(Touche.SoftGauche) })
        TexteLcd(centre, couleur, 16.sp, Modifier.weight(1f).clickable { onTouche(Touche.Ok) }, TextAlign.Center)
        TexteLcd(droite, couleur, 16.sp, Modifier.weight(1f).clickable { onTouche(Touche.SoftDroite) }, TextAlign.End)
    }
}

/** Liste avec la ligne sélectionnée en négatif, comme sur les vieux menus. */
@Composable
fun ListeLcd(
    elements: List<String>,
    selection: Int,
    fond: Color,
    pixel: Color,
    modifier: Modifier,
    onTap: (Int) -> Unit,
) {
    val etat = rememberLazyListState()
    LaunchedEffect(selection, elements.size) {
        if (elements.isNotEmpty()) etat.animateScrollToItem(maxOf(0, selection - 2))
    }
    LazyColumn(modifier, state = etat) {
        itemsIndexed(elements) { index, texte ->
            val choisi = index == selection
            TexteLcd(
                texte,
                if (choisi) fond else pixel,
                18.sp,
                Modifier
                    .fillMaxWidth()
                    .background(if (choisi) pixel else Color.Transparent)
                    .clickable { onTap(index) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

/** Grille d'icônes sur écran sombre, comme sur la photo de référence. */
@Composable
fun GrilleApplis(
    applis: List<AppInfo>,
    selection: Int,
    colonnes: Int,
    clair: Color,
    sombre: Color,
    modifier: Modifier,
    onTap: (Int) -> Unit,
) {
    val etat = rememberLazyGridState()
    LaunchedEffect(selection, applis.size) {
        if (applis.isEmpty()) return@LaunchedEffect
        val visibles = etat.layoutInfo.visibleItemsInfo.map { it.index }
        if (selection !in visibles) etat.animateScrollToItem(selection - selection % colonnes)
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(colonnes),
        state = etat,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        itemsIndexed(applis) { index, app ->
            val choisie = index == selection
            Column(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (choisie) clair.copy(alpha = 0.3f) else Color.Transparent)
                    .clickable { onTap(index) }
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val icone = app.icone
                if (icone != null) {
                    Image(icone, contentDescription = app.label, modifier = Modifier.size(40.dp))
                } else {
                    Box(Modifier.size(40.dp).background(clair.copy(alpha = 0.2f), RoundedCornerShape(10.dp)))
                }
                Spacer(Modifier.height(2.dp))
                TexteLcd(app.label, clair, 10.sp, alignement = TextAlign.Center)
            }
        }
    }
}

/** Texte centré au milieu de l'écran (messages, accueil). */
@Composable
fun MessageLcd(texte: String, couleur: Color, modifier: Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            texte,
            color = couleur,
            fontSize = 18.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
        )
    }
}
