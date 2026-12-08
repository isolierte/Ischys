package app.ischys.wear.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import app.ischys.wear.R

/**
 * String resources, read where they are drawn.
 *
 * A composable resolves against the context it runs in, so the Wear app
 * follows the watch's language the way any other app does: `values/` is
 * English, `values-zh/` is Simplified Chinese, and the system picks one
 * without the app holding a language setting of its own. Calling this from
 * the composition (not caching a string at module level) keeps the text
 * correct through a locale change.
 */
object Ctx {
  @Composable
  @ReadOnlyComposable
  fun res(@StringRes id: Int, vararg args: Any): String =
    LocalContext.current.getString(id, *args)
}
