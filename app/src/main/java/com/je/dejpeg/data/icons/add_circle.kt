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
val add_circle: ImageVector
    get() {
        if (_add_circle != null) {
            return _add_circle!!
        }
        _add_circle =
            ImageVector.Builder(
                name = "add_circle",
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
                        moveTo(10.8f, 13.2f)
                        verticalLineTo(16f)
                        quadToRelative(0f, 0.51f, 0.35f, 0.86f)
                        reflectiveQuadTo(12f, 17.2f)
                        reflectiveQuadToRelative(0.85f, -0.34f)
                        reflectiveQuadTo(13.2f, 16f)
                        verticalLineTo(13.2f)
                        horizontalLineTo(16f)
                        quadToRelative(0.51f, 0f, 0.86f, -0.35f)
                        reflectiveQuadTo(17.2f, 12f)
                        reflectiveQuadTo(16.86f, 11.15f)
                        reflectiveQuadTo(16f, 10.8f)
                        horizontalLineTo(13.2f)
                        verticalLineTo(8f)
                        quadToRelative(0f, -0.51f, -0.35f, -0.86f)
                        reflectiveQuadTo(12f, 6.8f)
                        reflectiveQuadTo(11.15f, 7.14f)
                        reflectiveQuadTo(10.8f, 8f)
                        verticalLineToRelative(2.8f)
                        horizontalLineTo(8f)
                        quadToRelative(-0.51f, 0f, -0.86f, 0.35f)
                        reflectiveQuadTo(6.8f, 12f)
                        reflectiveQuadToRelative(0.34f, 0.85f)
                        reflectiveQuadTo(8f, 13.2f)
                        horizontalLineToRelative(2.8f)
                        close()
                        moveTo(12f, 22.85f)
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
        return _add_circle!!
    }

private var _add_circle: ImageVector? = null
