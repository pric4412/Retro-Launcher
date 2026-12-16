package fr.retrolauncher.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class Ecran { ACCUEIL, ALLER_A, APPLIS, RECHERCHE, MESSAGE }

/** Actions vers le reste du téléphone, fournies par l'activité. */
class Actions(
    val ouvrirAppli: (AppInfo) -> Unit,
    val composer: (String) -> Unit,
    val reglages: () -> Unit,
    val navigateur: () -> Unit,
    val appareilPhoto: () -> Unit,
    val choisirLauncher: () -> Unit,
)

private val ENTREES_ALLER_A = listOf("Internet", "Appareil photo", "Snake", "Personnaliser", "Quitter le launcher")
private const val COLONNES = 4

@Composable
fun Launcher(
    applis: List<AppInfo>,
    retourAccueil: Int,
    themeInitial: Int,
    onTheme: (Int) -> Unit,
    actions: Actions,
) {
    var ecran by remember { mutableStateOf(Ecran.ACCUEIL) }
    var selection by remember { mutableIntStateOf(0) }
    var saisie by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var theme by remember { mutableIntStateOf(themeInitial.coerceIn(0, THEMES.lastIndex)) }
    val resultats = remember(saisie, applis) { applis.filter { T9.correspond(it.label, saisie) } }

    fun accueil() {
        ecran = Ecran.ACCUEIL
        selection = 0
        saisie = ""
    }

    fun afficher(texte: String) {
        message = texte
        ecran = Ecran.MESSAGE
    }

    // Touche Accueil d'Android pendant qu'on est déjà dans le launcher : retour à l'accueil.
    LaunchedEffect(retourAccueil) { accueil() }

    // Retour : on remonte d'un niveau, mais on ne quitte jamais l'écran d'accueil.
    BackHandler(enabled = true) {
        if (ecran == Ecran.RECHERCHE && saisie.length > 1) saisie = saisie.dropLast(1) else accueil()
    }

    fun choisirAllerA(index: Int) {
        when (index) {
            0 -> actions.navigateur()
            1 -> actions.appareilPhoto()
            2 -> afficher("Snake\narrive bientôt")
            3 -> {
                theme = (theme + 1) % THEMES.size
                onTheme(theme)
                afficher("Thème :\n${THEMES[theme].nom}")
            }
            4 -> actions.choisirLauncher()
        }
    }

    fun commencerRecherche(c: Char) {
        if (!c.isDigit()) return
        saisie = c.toString()
        selection = 0
        ecran = Ecran.RECHERCHE
    }

    fun onTouche(t: Touche) {
        when (ecran) {
            Ecran.ACCUEIL -> when (t) {
                Touche.SoftGauche -> { ecran = Ecran.ALLER_A; selection = 0 }
                Touche.Ok -> { ecran = Ecran.APPLIS; selection = 0 }
                Touche.SoftDroite -> actions.reglages()
                Touche.Appel -> actions.composer("")
                is Touche.Chiffre -> commencerRecherche(t.caractere)
                else -> {}
            }

            Ecran.ALLER_A -> when (t) {
                is Touche.Fleche -> when (t.direction) {
                    Direction.HAUT -> selection = Navigation.deplacerListe(selection, -1, ENTREES_ALLER_A.size)
                    Direction.BAS -> selection = Navigation.deplacerListe(selection, 1, ENTREES_ALLER_A.size)
                    else -> {}
                }
                Touche.Ok, Touche.SoftGauche -> choisirAllerA(selection)
                Touche.SoftDroite, Touche.Raccrocher -> accueil()
                else -> {}
            }

            Ecran.APPLIS -> when (t) {
                is Touche.Fleche -> selection = Navigation.deplacerGrille(selection, t.direction, applis.size, COLONNES)
                Touche.Ok, Touche.SoftGauche -> applis.getOrNull(selection)?.let(actions.ouvrirAppli)
                Touche.SoftDroite, Touche.Raccrocher -> accueil()
                Touche.Appel -> actions.composer("")
                is Touche.Chiffre -> commencerRecherche(t.caractere)
            }

            Ecran.RECHERCHE -> when (t) {
                is Touche.Chiffre -> if (t.caractere.isDigit()) { saisie += t.caractere; selection = 0 }
                is Touche.Fleche -> when (t.direction) {
                    Direction.HAUT -> selection = Navigation.deplacerListe(selection, -1, resultats.size)
                    Direction.BAS -> selection = Navigation.deplacerListe(selection, 1, resultats.size)
                    else -> {}
                }
                Touche.Ok, Touche.SoftGauche -> resultats.getOrNull(selection)?.let(actions.ouvrirAppli)
                // Appel : ouvre l'appli trouvée, sinon compose le numéro tapé.
                Touche.Appel -> {
                    val app = resultats.getOrNull(selection)
                    if (app != null) actions.ouvrirAppli(app) else actions.composer(saisie)
                }
                Touche.SoftDroite -> if (saisie.length > 1) { saisie = saisie.dropLast(1); selection = 0 } else accueil()
                Touche.Raccrocher -> accueil()
            }

            Ecran.MESSAGE -> accueil()
        }
    }

    val th = THEMES[theme]
    val heure = maintenant()

    Column(
        Modifier
            .fillMaxSize()
            .background(COQUE)
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Text(
            "RETRO",
            color = TOUCHE_TEXTE,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        )

        // L'écran des applis est sombre, comme sur la photo de référence.
        val sombre = ecran == Ecran.APPLIS
        val fond = if (sombre) th.pixel else th.fond
        val encre = if (sombre) th.fond else th.pixel

        EcranLcd(fond, Modifier.fillMaxWidth().weight(0.48f)) {
            when (ecran) {
                Ecran.ACCUEIL -> {
                    BarreEtat("", encre)
                    Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.weight(1f))
                        TexteLcd(heure.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH)), encre, 20.sp)
                        TexteLcd(heure.format(DateTimeFormatter.ofPattern("HH:mm")), encre, 52.sp)
                        Spacer(Modifier.weight(1f))
                    }
                    LibellesSoft("Aller à", "Menu", "Réglages", encre) { onTouche(it) }
                }

                Ecran.ALLER_A -> {
                    BarreEtat("Aller à", encre)
                    ListeLcd(ENTREES_ALLER_A, selection, fond, encre, Modifier.weight(1f).padding(top = 6.dp)) { i ->
                        if (i == selection) choisirAllerA(i) else selection = i
                    }
                    LibellesSoft("Choisir", "", "Retour", encre) { onTouche(it) }
                }

                Ecran.APPLIS -> {
                    BarreEtat("Menu", encre)
                    GrilleApplis(applis, selection, COLONNES, encre, fond, Modifier.weight(1f).padding(top = 6.dp)) { i ->
                        if (i == selection) applis.getOrNull(i)?.let(actions.ouvrirAppli) else selection = i
                    }
                    LibellesSoft("Ouvrir", "", "Retour", encre) { onTouche(it) }
                }

                Ecran.RECHERCHE -> {
                    BarreEtat("Recherche", encre)
                    TexteLcd(saisie, encre, 22.sp, Modifier.fillMaxWidth().padding(vertical = 4.dp), TextAlign.End)
                    val libelles = if (resultats.isEmpty()) listOf("Aucune appli", "Vert = composer") else resultats.map { it.label }
                    ListeLcd(libelles, if (resultats.isEmpty()) -1 else selection, fond, encre, Modifier.weight(1f)) { i ->
                        val app = resultats.getOrNull(i) ?: return@ListeLcd
                        if (i == selection) actions.ouvrirAppli(app) else selection = i
                    }
                    LibellesSoft("Ouvrir", "", "Effacer", encre) { onTouche(it) }
                }

                Ecran.MESSAGE -> {
                    BarreEtat("", encre)
                    MessageLcd(message, encre, Modifier.weight(1f))
                    LibellesSoft("", "OK", "", encre) { onTouche(it) }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Clavier(Modifier.fillMaxWidth().weight(0.52f)) { onTouche(it) }
    }
}
