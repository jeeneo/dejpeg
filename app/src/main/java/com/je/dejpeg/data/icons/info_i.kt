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
val info_i: ImageVector
    get() {
        if (_info_i != null) {
            return _info_i!!
        }
        _info_i =
            ImageVector.Builder(
                name = "info_i",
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
                        moveTo(10.18f, 6.55f)
                        quadTo(9.43f, 5.8f, 9.43f, 4.72f)
                        reflectiveQuadTo(10.18f, 2.9f)
                        reflectiveQuadTo(12f, 2.15f)
                        reflectiveQuadTo(13.83f, 2.9f)
                        reflectiveQuadToRelative(0.75f, 1.82f)
                        reflectiveQuadTo(13.83f, 6.55f)
                        reflectiveQuadTo(12f, 7.3f)
                        reflectiveQuadTo(10.18f, 6.55f)
                        close()
                        moveToRelative(0.35f, 14.7f)
                        quadToRelative(-0.6f, -0.6f, -0.6f, -1.48f)
                        verticalLineToRelative(-8.4f)
                        quadToRelative(0f, -0.88f, 0.6f, -1.48f)
                        reflectiveQuadTo(12f, 9.3f)
                        reflectiveQuadToRelative(1.48f, 0.6f)
                        reflectiveQuadToRelative(0.6f, 1.48f)
                        verticalLineToRelative(8.4f)
                        quadToRelative(0f, 0.88f, -0.6f, 1.48f)
                        reflectiveQuadTo(12f, 21.85f)
                        reflectiveQuadToRelative(-1.47f, -0.6f)
                        close()
                    }
                }
                .build()
        return _info_i!!
    }

private var _info_i: ImageVector? = null
