package com.googsu.boardgame

import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Point(val x: Float, val y: Float, val z: Float)
private data class Face(val number: Int, val corners: List<Point>)

// The front, right and top are 1, 2 and 3. Opposite faces add up to seven.
private val corners = listOf(-1f to -1f, 1f to -1f, 1f to 1f, -1f to 1f)
private val faces = listOf(
    Face(1, corners.map { (u,v) -> Point(u,v,1f) }),
    Face(2, corners.map { (u,v) -> Point(1f,v,-u) }),
    Face(3, corners.map { (u,v) -> Point(u,-1f,v) }),
    Face(4, corners.map { (u,v) -> Point(u,1f,-v) }),
    Face(5, corners.map { (u,v) -> Point(-1f,v,u) }),
    Face(6, corners.map { (u,v) -> Point(-u,v,-1f) })
)
private val angles = listOf(0 to 0, 0 to -90, -90 to 0, 90 to 0, 0 to 90, 0 to 180)
private val pips = listOf("5","19","159","1379","13579","134679")

@Composable
internal fun DiceCube(from: Int, value: Int, index: Int, progress: () -> Float, modifier: Modifier) {
    val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }
    val core = remember { Path() }
    val matrix = remember { Matrix() }
    val src = remember { floatArrayOf(0f,0f,100f,0f,100f,100f,0f,100f) }
    Canvas(modifier) {
        val t = (progress() * 1.18f - index * .035f).coerceIn(0f,1f)
        val eased = 1f - (1f-t)*(1f-t)
        val (ax,ay) = angles[from-1]
        val (bx,by) = angles[value-1]
        val x = (ax + (bx-ax+720)*eased) * PI / 180
        val y = (ay + (by-ay+if (index%2 == 0) 360 else -360)*eased) * PI / 180
        val cx = cos(x).toFloat()
        val sx = sin(x).toFloat()
        val cy = cos(y).toFloat()
        val sy = sin(y).toFloat()
        val lift = if (t < .68f) {
            val u = t / .68f
            .56f*u*(1-u)
        } else {
            val u = (t-.68f)/.32f
            .14f*u*(1-u)
        }
        val side = size.minDimension
        val scale = side*(.33f - lift*.45f)
        fun project(p: Point): Point {
            val rx = cy*p.x + sy*p.z
            val rz = cy*p.z - sy*p.x
            val ry = cx*p.y - sx*rz
            val z = sx*p.y + cx*rz
            // Fixed camera tilt after rotation keeps the scoring face upright.
            val tx = .966f*rx - .259f*z
            val tz = .259f*rx + .966f*z
            val ty = .978f*ry + .208f*tz
            val depth = .978f*tz - .208f*ry
            val k = scale * 10f/(10f-depth)
            return Point(center.x + tx*k, center.y + ty*k - side*lift, depth)
        }

        val canvas = drawContext.canvas.nativeCanvas
        canvas.save()
        canvas.translate(center.x, center.y + side*.377f)
        canvas.scale(1f,.23f)
        paint.shader = RadialGradient(0f,0f,side*.49f,0x99001814.toInt(),0x00001814,Shader.TileMode.CLAMP)
        canvas.drawCircle(0f,0f,side*.49f,paint)
        paint.shader = null
        canvas.restore()

        // A slightly inset solid core closes the seams between rounded faces.
        core.rewind()
        for (face in faces) {
            face.corners.forEachIndexed { i, corner ->
                val p = project(Point(corner.x*.96f, corner.y*.96f, corner.z*.96f))
                if (i == 0) core.moveTo(p.x,p.y) else core.lineTo(p.x,p.y)
            }
            core.close()
            paint.color = 0xFFE7DEC6.toInt()
            canvas.drawPath(core,paint)
            core.rewind()
        }
        for (face in faces) {
            val points = face.corners.map(::project)
            val (a,b,c) = points
            if ((b.x-a.x)*(c.y-a.y) <= (b.y-a.y)*(c.x-a.x)) continue
            val dst = FloatArray(8) { i -> if (i%2 == 0) points[i/2].x else points[i/2].y }
            if (!matrix.setPolyToPoly(src,0,dst,0,4)) continue
            canvas.save()
            canvas.concat(matrix)
            val depth = points.sumOf { it.z.toDouble() } / 4
            val shade = if (depth > .65) 0xFFF1E9D6 else if (a.y+c.y < center.y*2-side*lift*2) 0xFFE7DEC6 else 0xFFB2A589
            paint.color = shade.toInt()
            canvas.drawRoundRect(-.4f,-.4f,100.4f,100.4f,6f,6f,paint)
            paint.shader = LinearGradient(0f,0f,85f,100f,0xFFFFFFFF.toInt(),shade.toInt(),Shader.TileMode.CLAMP)
            canvas.drawRoundRect(1f,1f,99f,97f,9f,9f,paint)
            paint.shader = null
            for (digit in pips[face.number-1]) {
                val pos = digit-'1'
                val px = 23f + pos%3*27
                val py = 23f + pos/3*27
                val radius = if (face.number == 1) 13f else 9.5f
                paint.color = 0x88FFFFFF.toInt()
                canvas.drawCircle(px,py+1.4f,radius,paint)
                paint.color = if (face.number == 1) 0xFFD43836.toInt() else 0xFF182534.toInt()
                canvas.drawCircle(px,py,radius,paint)
            }
            canvas.restore()
        }
    }
}
