package com.muslimlokal.tilawah.presentation.quran.reader

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.muslimlokal.tilawah.BuildConfig
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.component.ArabicText
import com.muslimlokal.tilawah.core.designsystem.theme.QuranArabicTextStyle
import com.muslimlokal.tilawah.core.designsystem.theme.Spacing
import com.muslimlokal.tilawah.domain.model.quran.QuranReaderAyah
import com.muslimlokal.tilawah.domain.repository.QuranJuzRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.security.MessageDigest

@Composable
fun QuranReaderScreen(
    surahNumber: Int? = null,
    juzId: Int? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuranReaderViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(),
) {
    val ayahs by viewModel.ayahs.collectAsStateWithLifecycle()
    LaunchedEffect(surahNumber, juzId) { viewModel.load(surahNumber, juzId) }
    Column(modifier = modifier.fillMaxSize().padding(Spacing.md)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
        Text(
            text = if (juzId != null) stringResource(R.string.juz_reader_title, juzId) else stringResource(R.string.reader_title, surahNumber ?: 0),
            style = MaterialTheme.typography.titleLarge,
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(ayahs, key = { "${it.surah}:${it.ayah}" }) { ayah ->
                ArabicText(text = ayah.textUthmani, modifier = Modifier.padding(vertical = Spacing.sm))
            }
        }
        if (ayahs.isEmpty()) {
            Text(stringResource(R.string.reader_no_ayahs), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (BuildConfig.DEBUG) {
            ArabicFontDiagnosticsPanel(modifier = Modifier.fillMaxWidth())
        }
    }
}

@HiltViewModel
class QuranReaderViewModel @Inject constructor(private val repository: QuranJuzRepository) : ViewModel() {
    private val _ayahs = MutableStateFlow<List<QuranReaderAyah>>(emptyList())
    val ayahs: StateFlow<List<QuranReaderAyah>> = _ayahs.asStateFlow()

    fun load(surah: Int?, juz: Int?) {
        viewModelScope.launch {
            if (juz != null) {
                repository.observeAyahsByJuz(juz).collect { _ayahs.value = it }
            } else if (surah != null) {
                repository.observeAyahsBySurah(surah).collect { _ayahs.value = it }
            }
        }
    }
}

@Composable
internal fun ArabicFontDiagnosticsPanel(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val fontId =
        remember(context) {
            context.resources.getIdentifier(FONT_RESOURCE_NAME, FONT_RESOURCE_TYPE, context.packageName)
        }
    val diagnostics =
        remember(context, fontId) {
            loadArabicFontDiagnostics(context, fontId)
        }
    val style = QuranArabicTextStyle

    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Text(
            text = stringResource(R.string.reader_font_diagnostics_title),
            style = MaterialTheme.typography.titleMedium,
        )
        FontFileDiagnostics(diagnostics = diagnostics)
        HorizontalDivider()
        GlyphDiagnostics(glyphs = diagnostics.glyphs)
        HorizontalDivider()
        TypographyDiagnostics(style = style)
    }
}

@Composable
private fun FontFileDiagnostics(diagnostics: ArabicFontDiagnostics) {
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_resource),
        value = diagnostics.resourceName,
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_size),
        value = diagnostics.fileSizeBytes?.toString() ?: stringResource(R.string.reader_font_diagnostics_unavailable),
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_sha256),
        value = diagnostics.sha256 ?: stringResource(R.string.reader_font_diagnostics_unavailable),
    )
}

@Composable
private fun GlyphDiagnostics(glyphs: List<GlyphDiagnostic>) {
    Text(
        text = stringResource(R.string.reader_font_diagnostics_glyphs),
        style = MaterialTheme.typography.titleSmall,
    )
    glyphs.forEach { glyph ->
        DiagnosticRow(
            label = glyph.codePoint,
            value =
                if (glyph.hasGlyph) {
                    stringResource(R.string.reader_font_diagnostics_yes)
                } else {
                    stringResource(R.string.reader_font_diagnostics_no)
                },
        )
    }
}

@Composable
private fun TypographyDiagnostics(style: TextStyle) {
    Text(
        text = stringResource(R.string.reader_font_diagnostics_active_values),
        style = MaterialTheme.typography.titleSmall,
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_font_synthesis),
        value = style.fontSynthesis?.toString() ?: stringResource(R.string.reader_font_diagnostics_default),
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_font_weight),
        value = style.fontWeight?.weight?.toString() ?: stringResource(R.string.reader_font_diagnostics_default),
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_letter_spacing),
        value = style.letterSpacing.toString(),
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_line_height),
        value = style.lineHeight.toString(),
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_include_font_padding),
        value = stringResource(R.string.reader_font_diagnostics_include_font_padding_unavailable),
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_text_direction),
        value = style.textDirection.toString(),
    )
    DiagnosticRow(
        label = stringResource(R.string.reader_font_diagnostics_text_align),
        value = style.textAlign.toString(),
    )
}

@Composable
private fun DiagnosticRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

private data class ArabicFontDiagnostics(
    val resourceName: String,
    val fileSizeBytes: Long?,
    val sha256: String?,
    val glyphs: List<GlyphDiagnostic>,
)

private data class GlyphDiagnostic(
    val codePoint: String,
    val hasGlyph: Boolean,
)

private fun loadArabicFontDiagnostics(
    context: Context,
    fontId: Int,
): ArabicFontDiagnostics {
    if (fontId == 0) {
        return ArabicFontDiagnostics(
            resourceName = context.getString(R.string.reader_font_diagnostics_missing),
            fileSizeBytes = null,
            sha256 = null,
            glyphs = CODE_POINTS.map { it.toGlyphDiagnostic(false) },
        )
    }

    val fontBytes = context.resources.openRawResource(fontId).use { it.readBytes() }
    val typeface =
        androidx.core.content.res.ResourcesCompat
            .getFont(context, fontId)
            ?: Typeface.DEFAULT
    val paint = Paint().apply { this.typeface = typeface }
    return ArabicFontDiagnostics(
        resourceName = context.resources.getResourceName(fontId),
        fileSizeBytes = fontBytes.size.toLong(),
        sha256 = fontBytes.sha256(),
        glyphs = CODE_POINTS.map { it.toGlyphDiagnostic(paint.hasGlyph(it.toChars())) },
    )
}

private fun Int.toGlyphDiagnostic(hasGlyph: Boolean): GlyphDiagnostic =
    GlyphDiagnostic(codePoint = "U+%04X".format(this), hasGlyph = hasGlyph)

private fun Int.toChars(): String = String(Character.toChars(this))

private fun ByteArray.sha256(): String =
    MessageDigest.getInstance("SHA-256").digest(this).joinToString("") { byte ->
        "%02x".format(byte)
    }

private const val FONT_RESOURCE_NAME = "uthmanic_hafs"
private const val FONT_RESOURCE_TYPE = "font"
private val CODE_POINTS =
    listOf(
        0x06D6,
        0x06D7,
        0x06D8,
        0x06D9,
        0x06DA,
        0x06DB,
        0x06DC,
        0x06DF,
        0x06E0,
        0x06E2,
        0x06E5,
        0x06E6,
        0x06E8,
        0x06EA,
        0x06EB,
        0x06ED,
        0x0670,
        0x0640,
        0x08D3,
    )
