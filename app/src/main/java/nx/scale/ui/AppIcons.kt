package nx.scale.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AppIcons {
    val Display: ImageVector = ImageVector.Builder("Display", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 5f); lineTo(20f, 5f); curveTo(21.1f, 5f, 22f, 5.9f, 22f, 7f)
            lineTo(22f, 16f); curveTo(22f, 17.1f, 21.1f, 18f, 20f, 18f)
            lineTo(14f, 18f); lineTo(14f, 20f); lineTo(16f, 20f); lineTo(16f, 22f)
            lineTo(8f, 22f); lineTo(8f, 20f); lineTo(10f, 20f); lineTo(10f, 18f)
            lineTo(4f, 18f); curveTo(2.9f, 18f, 2f, 17.1f, 2f, 16f)
            lineTo(2f, 7f); curveTo(2f, 5.9f, 2.9f, 5f, 4f, 5f)
            close(); moveTo(4f, 7f); lineTo(4f, 16f); lineTo(20f, 16f); lineTo(20f, 7f); close()
        }
    }.build()

    val Tune: ImageVector = ImageVector.Builder("Tune", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 6f); lineTo(10f, 6f); lineTo(10f, 8f); lineTo(3f, 8f); close()
            moveTo(14f, 6f); lineTo(21f, 6f); lineTo(21f, 8f); lineTo(14f, 8f); close()
            moveTo(10f, 4f); lineTo(14f, 4f); lineTo(14f, 10f); lineTo(10f, 10f); close()
            moveTo(3f, 11f); lineTo(6f, 11f); lineTo(6f, 13f); lineTo(3f, 13f); close()
            moveTo(10f, 11f); lineTo(21f, 11f); lineTo(21f, 13f); lineTo(10f, 13f); close()
            moveTo(6f, 9f); lineTo(10f, 9f); lineTo(10f, 15f); lineTo(6f, 15f); close()
            moveTo(3f, 16f); lineTo(14f, 16f); lineTo(14f, 18f); lineTo(3f, 18f); close()
            moveTo(18f, 16f); lineTo(21f, 16f); lineTo(21f, 18f); lineTo(18f, 18f); close()
            moveTo(14f, 14f); lineTo(18f, 14f); lineTo(18f, 20f); lineTo(14f, 20f); close()
        }
    }.build()

    val Add: ImageVector = ImageVector.Builder("Add", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 13f); lineTo(13f, 13f); lineTo(13f, 19f); lineTo(11f, 19f)
            lineTo(11f, 13f); lineTo(5f, 13f); lineTo(5f, 11f); lineTo(11f, 11f)
            lineTo(11f, 5f); lineTo(13f, 5f); lineTo(13f, 11f); lineTo(19f, 11f); close()
        }
    }.build()

    val Delete: ImageVector = ImageVector.Builder("Delete", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 19f); curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f)
            lineTo(16f, 21f); curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f)
            lineTo(18f, 7f); lineTo(6f, 7f); close()
            moveTo(19f, 4f); lineTo(15.5f, 4f); lineTo(14.5f, 3f)
            lineTo(9.5f, 3f); lineTo(8.5f, 4f); lineTo(5f, 4f)
            lineTo(5f, 6f); lineTo(19f, 6f); close()
        }
    }.build()

    val Refresh: ImageVector = ImageVector.Builder("Refresh", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17.65f, 6.35f); curveTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
            curveTo(7.58f, 4f, 4.01f, 7.58f, 4.01f, 12f)
            curveTo(4.01f, 16.42f, 7.58f, 20f, 12f, 20f)
            curveTo(15.73f, 20f, 18.84f, 17.45f, 19.73f, 14f)
            lineTo(17.65f, 14f); curveTo(16.83f, 16.33f, 14.61f, 18f, 12f, 18f)
            curveTo(8.69f, 18f, 6f, 15.31f, 6f, 12f)
            curveTo(6f, 8.69f, 8.69f, 6f, 12f, 6f)
            curveTo(13.66f, 6f, 15.14f, 6.69f, 16.22f, 7.78f)
            lineTo(13f, 11f); lineTo(20f, 11f); lineTo(20f, 4f); close()
        }
    }.build()

    val Link: ImageVector = ImageVector.Builder("Link", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3.9f, 12f); curveTo(3.9f, 10.29f, 5.29f, 8.9f, 7f, 8.9f)
            lineTo(11f, 8.9f); lineTo(11f, 7f); lineTo(7f, 7f)
            curveTo(4.24f, 7f, 2f, 9.24f, 2f, 12f)
            curveTo(2f, 14.76f, 4.24f, 17f, 7f, 17f)
            lineTo(11f, 17f); lineTo(11f, 15.1f); lineTo(7f, 15.1f)
            curveTo(5.29f, 15.1f, 3.9f, 13.71f, 3.9f, 12f); close()
            moveTo(8f, 13f); lineTo(16f, 13f); lineTo(16f, 11f); lineTo(8f, 11f); close()
            moveTo(17f, 7f); lineTo(13f, 7f); lineTo(13f, 8.9f); lineTo(17f, 8.9f)
            curveTo(18.71f, 8.9f, 20.1f, 10.29f, 20.1f, 12f)
            curveTo(20.1f, 13.71f, 18.71f, 15.1f, 17f, 15.1f)
            lineTo(13f, 15.1f); lineTo(13f, 17f); lineTo(17f, 17f)
            curveTo(19.76f, 17f, 22f, 14.76f, 22f, 12f)
            curveTo(22f, 9.24f, 19.76f, 7f, 17f, 7f); close()
        }
    }.build()

    val LinkOff: ImageVector = ImageVector.Builder("LinkOff", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17f, 7f); lineTo(13f, 7f); lineTo(13f, 8.9f); lineTo(17f, 8.9f)
            curveTo(18.71f, 8.9f, 20.1f, 10.29f, 20.1f, 12f)
            curveTo(20.1f, 12.93f, 19.68f, 13.76f, 19.03f, 14.33f)
            lineTo(20.38f, 15.68f); curveTo(21.37f, 14.75f, 22f, 13.45f, 22f, 12f)
            curveTo(22f, 9.24f, 19.76f, 7f, 17f, 7f); close()
            moveTo(16f, 11f); lineTo(14.81f, 11f); lineTo(16.81f, 13f); lineTo(16f, 13f); close()
            moveTo(2f, 4.27f); lineTo(4.11f, 6.38f); curveTo(2.83f, 7.28f, 2f, 8.55f, 2f, 10f)
            curveTo(2f, 11.64f, 2.81f, 13.09f, 4.06f, 14f); lineTo(4f, 14f)
            lineTo(4f, 14.09f); curveTo(4.02f, 14.1f, 4.04f, 14.11f, 4.06f, 14.12f)
            lineTo(2f, 12f); close()
            // simpler: draw a broken link
            moveTo(3.9f, 12f); curveTo(3.9f, 10.29f, 5.29f, 8.9f, 7f, 8.9f)
            lineTo(8.68f, 8.9f); lineTo(10.58f, 10.8f); lineTo(8f, 10.8f); lineTo(8f, 13f); lineTo(12.78f, 13f)
            lineTo(14.78f, 15f); lineTo(13f, 15f); lineTo(13f, 15.1f); lineTo(7f, 15.1f)
            curveTo(5.29f, 15.1f, 3.9f, 13.71f, 3.9f, 12f); close()
            moveTo(2.39f, 1.73f); lineTo(1.11f, 3f); lineTo(5.11f, 7f); lineTo(7f, 7f); lineTo(7f, 8.9f)
            lineTo(7f, 8.89f); lineTo(20f, 21.89f); lineTo(21.28f, 20.61f); close()
            moveTo(13f, 7f); lineTo(13f, 8.9f); lineTo(16.11f, 8.9f); lineTo(14.21f, 7f); close()
        }
    }.build()

    val Check: ImageVector = ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(9f, 16.17f); lineTo(4.83f, 12f); lineTo(3.41f, 13.41f)
            lineTo(9f, 19f); lineTo(21f, 7f); lineTo(19.59f, 5.59f); close()
        }
    }.build()

    val Lock: ImageVector = ImageVector.Builder("Lock", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(18f, 8f); lineTo(17f, 8f); lineTo(17f, 6f)
            curveTo(17f, 3.24f, 14.76f, 1f, 12f, 1f)
            curveTo(9.24f, 1f, 7f, 3.24f, 7f, 6f)
            lineTo(7f, 8f); lineTo(6f, 8f)
            curveTo(4.9f, 8f, 4f, 8.9f, 4f, 10f)
            lineTo(4f, 20f); curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
            lineTo(18f, 22f); curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
            lineTo(20f, 10f); curveTo(20f, 8.9f, 19.1f, 8f, 18f, 8f); close()
            moveTo(12f, 17f); curveTo(10.9f, 17f, 10f, 16.1f, 10f, 15f)
            curveTo(10f, 13.9f, 10.9f, 13f, 12f, 13f)
            curveTo(13.1f, 13f, 14f, 13.9f, 14f, 15f)
            curveTo(14f, 16.1f, 13.1f, 17f, 12f, 17f); close()
            moveTo(15.1f, 8f); lineTo(8.9f, 8f); lineTo(8.9f, 6f)
            curveTo(8.9f, 4.29f, 10.29f, 2.9f, 12f, 2.9f)
            curveTo(13.71f, 2.9f, 15.1f, 4.29f, 15.1f, 6f); close()
        }
    }.build()
}
