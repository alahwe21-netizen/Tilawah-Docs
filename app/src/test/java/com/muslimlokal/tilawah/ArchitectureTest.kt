package com.muslimlokal.tilawah

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

/**
 * Menegakkan matriks dependency ARCHITECTURE bagian 5.
 *
 * Sengaja gagal jika ada import yang melanggar, sehingga aturan layer
 * tidak bergantung pada disiplin manual.
 */
class ArchitectureTest {
    private val productionFiles =
        Konsist
            .scopeFromProject()
            .files
            .filter { file -> file.path.contains("/src/main/") }

    @Test
    fun `semua file produksi berada di package com_muslimlokal_tilawah`() {
        productionFiles.assertTrue { file ->
            file.packagee?.name?.startsWith("com.muslimlokal.tilawah") == true
        }
    }

    @Test
    fun `domain tidak boleh bergantung pada android`() {
        filesIn("domain").assertTrue { file ->
            file.imports.none { import ->
                import.name.startsWith("android.") ||
                    import.name.startsWith("androidx.") ||
                    import.name.startsWith("com.google.firebase.") ||
                    import.name.startsWith("com.google.dagger.")
            }
        }
    }

    @Test
    fun `presentation tidak boleh import data`() {
        filesIn("presentation").assertTrue { file ->
            file.imports.none { import -> import.name.contains(".data.") }
        }
    }

    @Test
    fun `data tidak boleh import presentation`() {
        filesIn("data").assertTrue { file ->
            file.imports.none { import -> import.name.contains(".presentation.") }
        }
    }

    @Test
    fun `core designsystem tidak boleh bergantung pada layer lain`() {
        filesIn("core.designsystem").assertTrue { file ->
            file.imports.none { import ->
                import.name.contains(".domain.") ||
                    import.name.contains(".data.") ||
                    import.name.contains(".presentation.")
            }
        }
    }

    @Test
    fun `core common tidak boleh bergantung pada layer lain`() {
        filesIn("core.common").assertTrue { file ->
            file.imports.none { import ->
                import.name.contains(".domain.") ||
                    import.name.contains(".data.") ||
                    import.name.contains(".presentation.")
            }
        }
    }

    @Test
    fun `di tidak boleh import presentation`() {
        filesIn("di").assertTrue { file ->
            file.imports.none { import -> import.name.contains(".presentation.") }
        }
    }

    private fun filesIn(layer: String) =
        productionFiles.filter { file ->
            file.packagee?.name?.contains(".$layer.") == true
        }
}
