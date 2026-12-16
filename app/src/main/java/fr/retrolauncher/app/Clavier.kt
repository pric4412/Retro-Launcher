package fr.retrolauncher.app

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

private val LIGNES_CHIFFRES = listOf(
    listOf('1' to "", '2' to "abc", '3' to "def"),
    listOf('4' to "ghi", '5' to "jkl", '6' to "mno"),
    listOf('7' to "pqrs", '8' to "tuv", '9' to "wxyz"),
    listOf('*' to "", '0' to "", '#' to ""),
)

/** Clavier complet : touches contextuelles, appel/raccrocher, pavé directionnel, chiffres. */
@Composable
fun Clavier(modifier: Modifier, onTouche: (Touche) -> Unit) {
    val vue = LocalView.current
    val appui: (Touche) -> Unit = {
        vue.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        onTouche(it)
    }

    Column(modifier, verticalArrangement = Arrangement.SpaceEvenly) {
        // Bloc du haut : soft gauche + appel | pavé | soft droite + raccrocher
        Row(Modifier.fillMaxWidth().weight(2.2f), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).fillMaxHeight()) {
                ZoneTouche(Modifier.weight(1f).fillMaxWidth(), { appui(Touche.SoftGauche) }) { TraitSoft() }
                ZoneTouche(Modifier.weight(1f).fillMaxWidth(), { appui(Touche.Appel) }) { Combine(VERT_APPEL) }
            }
            PaveDirectionnel(Modifier.weight(1.1f).fillMaxHeight().padding(6.dp), appui)
            Column(Modifier.weight(1f).fillMaxHeight()) {
                ZoneTouche(Modifier.weight(1f).fillMaxWidth(), { appui(Touche.SoftDroite) }) { TraitSoft() }
                ZoneTouche(Modifier.weight(1f).fillMaxWidth(), { appui(Touche.Raccrocher) }) { Combine(ROUGE_RACCROCHER) }
            }
        }
        // Les 12 touches chiffrées
        LIGNES_CHIFFRES.forEach { ligne ->
            Row(Modifier.fillMaxWidth().weight(1f)) {
                ligne.forEach { (caractere, lettres) ->
                    ZoneTouche(Modifier.weight(1f).fillMaxHeight(), { appui(Touche.Chiffre(caractere)) }) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(caractere.toString(), color = TOUCHE_TEXTE, fontSize = 26.sp)
                            if (lettres.isNotEmpty()) {
                                Text(
                                    lettres,
                                    color = TOUCHE_LETTRES,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 3.dp, bottom = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoneTouche(modifier: Modifier, onClick: () -> Unit, contenu: @Composable () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { contenu() }
}

@Composable
private fun TraitSoft() {
    Box(Modifier.width(36.dp).height(4.dp).background(TOUCHE_TEXTE, RoundedCornerShape(2.dp)))
}

/** Arc de combiné téléphonique, vert pour appeler, rouge pour raccrocher. */
@Composable
private fun Combine(couleur: Color) {
    Canvas(Modifier.width(40.dp).height(22.dp)) {
        drawArc(
            color = couleur,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

/** Pavé carré : le centre = OK, les bords = flèches. */
@Composable
private fun PaveDirectionnel(modifier: Modifier, onTouche: (Touche) -> Unit) {
    val action by rememberUpdatedState(onTouche)
    val forme = RoundedCornerShape(22.dp)
    Box(
        modifier
            .aspectRatio(1f, matchHeightConstraintsFirst = true)
            .border(3.dp, TOUCHE_TEXTE, forme)
            .clip(forme)
            .pointerInput(Unit) {
                detectTapGestures { p ->
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val dx = (p.x - cx) / cx
                    val dy = (p.y - cy) / cy
                    val touche = when {
                        abs(dx) < 0.4f && abs(dy) < 0.4f -> Touche.Ok
                        abs(dx) > abs(dy) ->
                            Touche.Fleche(if (dx > 0) Direction.DROITE else Direction.GAUCHE)
                        else -> Touche.Fleche(if (dy > 0) Direction.BAS else Direction.HAUT)
                    }
                    action(touche)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val gris = TOUCHE_LETTRES
        Text("▲", color = gris, fontSize = 10.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp))
        Text("▼", color = gris, fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp))
        Text("◀", color = gris, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp))
        Text("▶", color = gris, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp))
        Box(Modifier.size(16.dp).border(2.dp, gris, CircleShape))
    }
}
