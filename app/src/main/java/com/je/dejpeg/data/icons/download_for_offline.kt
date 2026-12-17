package com.je.dejpeg.data.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
val download_for_offline: ImageVector
    get() {
        if (_download_for_offline != null) {
            return _download_for_offline!!
        }
        _download_for_offline =
            ImageVector.Builder(
                name = "download_for_offline",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.NonZero,
                    ) {
                        moveTo(8f, 16.88f)
                        horizontalLineToRelative(8f)
                        quadToRelative(0.43f, 0f, 0.71f, -0.29f)
                        reflectiveQuadTo(17f, 15.88f)
                        reflectiveQuadTo(16.71f, 15.16f)
                        reflectiveQuadTo(16f, 14.88f)
                        horizontalLineTo(8f)
                        quadToRelative(-0.42f, 0f, -0.71f, 0.29f)
                        reflectiveQuadTo(7f, 15.88f)
                        reflectiveQuadToRelative(0.29f, 0.71f)
                        quadTo(7.58f, 16.88f, 8f, 16.88f)
                        close()
                        moveToRelative(3f, -6.73f)
                        lineTo(10.1f, 9.27f)
                        quadTo(9.83f, 9f, 9.41f, 9f)
                        reflectiveQuadTo(8.7f, 9.3f)
                        quadTo(8.43f, 9.57f, 8.43f, 10f)
                        reflectiveQuadTo(8.7f, 10.7f)
                        lineToRelative(2.17f, 2.18f)
                        quadToRelative(0.48f, 0.47f, 1.13f, 0.47f)
                        reflectiveQuadToRelative(1.12f, -0.47f)
                        lineTo(15.3f, 10.7f)
                        quadToRelative(0.28f, -0.28f, 0.29f, -0.69f)
                        reflectiveQuadTo(15.3f, 9.3f)
                        quadTo(15.03f, 9.02f, 14.61f, 9.01f)
                        reflectiveQuadTo(13.9f, 9.27f)
                        lineTo(13f, 10.15f)
                        verticalLineTo(7f)
                        quadTo(13f, 6.57f, 12.71f, 6.29f)
                        reflectiveQuadTo(12f, 6f)
                        reflectiveQuadTo(11.29f, 6.29f)
                        reflectiveQuadTo(11f, 7f)
                        verticalLineToRelative(3.15f)
                        close()
                        moveToRelative(1f, 12.7f)
                        quadTo(9.73f, 22.85f, 7.75f, 22f)
                        reflectiveQuadTo(4.31f, 19.69f)
                        reflectiveQuadTo(2f, 16.25f)
                        reflectiveQuadTo(1.15f, 12f)
                        reflectiveQuadTo(2f, 7.75f)
                        reflectiveQuadTo(4.31f, 4.31f)
                        reflectiveQuadTo(7.75f, 2f)
                        reflectiveQuadTo(12f, 1.15f)
                        quadToRelative(2.28f, 0f, 4.25f, 0.85f)
                        reflectiveQuadToRelative(3.44f, 2.31f)
                        reflectiveQuadTo(22f, 7.75f)
                        quadTo(22.85f, 9.73f, 22.85f, 12f)
                        quadToRelative(0f, 2.27f, -0.85f, 4.25f)
                        reflectiveQuadToRelative(-2.31f, 3.44f)
                        reflectiveQuadTo(16.25f, 22f)
                        reflectiveQuadTo(12f, 22.85f)
                        close()
                    }
                }
                .build()
        return _download_for_offline!!
    }

private var _download_for_offline: ImageVector? = null
