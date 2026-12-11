package com.example.siklabaio.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Reusable, lightweight custom Android View rendering SIKLAB.AIO's cute interactive
 * flame mascot with smooth flickering, periodic blinking, pupil eye-tracking,
 * password covering/peeking hands, and success/error reactions.
 */
class FlameMascotView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    enum class MascotState {
        IDLE,
        TRACKING,
        PASSWORD_HIDDEN,
        PASSWORD_PEEK,
        SUCCESS,
        ERROR
    }

    companion object {
        private const val CANVAS_SIZE = 200f
        const val DEFAULT_MAX_TRACKED_CHARS = 24

        /**
         * Maps typed text length [0..maxChars] to normalized horizontal pupil look [-1f..1f].
         */
        fun calculateLookX(textLength: Int, maxChars: Int = DEFAULT_MAX_TRACKED_CHARS): Float {
            if (maxChars <= 0) return 0f
            val clamped = textLength.coerceIn(0, maxChars)
            val fraction = clamped.toFloat() / maxChars.toFloat()
            return (-1f + fraction * 2f).coerceIn(-1f, 1f)
        }

        /**
         * Resolves which mascot state corresponds to the current login form focus and password toggle.
         */
        fun resolveFocusState(
            isUsernameFocused: Boolean,
            isPasswordFocused: Boolean,
            isPasswordVisible: Boolean
        ): MascotState = when {
            isPasswordFocused && isPasswordVisible -> MascotState.PASSWORD_PEEK
            isPasswordFocused -> MascotState.PASSWORD_HIDDEN
            isUsernameFocused -> MascotState.TRACKING
            else -> MascotState.IDLE
        }
    }

    var state: MascotState = MascotState.IDLE
        private set

    // Continuous flicker phase (0..2π)
    private var flickerPhase: Float = 0f

    // Smoothly animated expression properties
    private var lookX: Float = 0f
    private var lookY: Float = 0f
    private var blinkProgress: Float = 0f // 0 = open, 1 = closed
    private var leftHandCover: Float = 0f // 0 = hidden at base, 1 = covering left eye
    private var rightHandCover: Float = 0f // 0 = hidden at base, 1 = covering right eye
    private var bounceOffsetY: Float = 0f
    private var shakeOffsetX: Float = 0f
    private var reactionScale: Float = 1f

    // Track current form context so temporary reactions (SUCCESS / ERROR) settle back cleanly
    private var lastBaseState: MascotState = MascotState.IDLE
    private var lastTrackedLength: Int = 0
    private var isPasswordVisibleFlag: Boolean = false

    // Animators
    private var flickerAnimator: ValueAnimator? = null
    private var lookXAnimator: ValueAnimator? = null
    private var lookYAnimator: ValueAnimator? = null
    private var handsAnimator: ValueAnimator? = null
    private var blinkAnimator: ValueAnimator? = null
    private var reactionAnimator: ValueAnimator? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    private val blinkRunnable = object : Runnable {
        override fun run() {
            if (state == MascotState.IDLE || state == MascotState.TRACKING || state == MascotState.PASSWORD_PEEK) {
                playBlink()
            }
            scheduleNextBlink()
        }
    }
    private val settleReactionRunnable = Runnable {
        if (state == MascotState.SUCCESS || state == MascotState.ERROR) {
            applyBaseState(lastBaseState)
        }
    }

    // Reusable drawing objects (allocated once to avoid GC churn during 60/120fps animations)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val outerFlamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val innerFlamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val eyeWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFFDF9")
        style = Paint.Style.FILL
    }
    private val eyeRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A1B17")
        style = Paint.Style.STROKE
        strokeWidth = 2.0f
    }
    private val pupilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1D1615")
        style = Paint.Style.FILL
    }
    private val catchlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val cheekPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF5C3D")
        alpha = 70
        style = Paint.Style.FILL
    }
    private val featureStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A1B17")
        style = Paint.Style.STROKE
        strokeWidth = 3.4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val mouthFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C1E14")
        style = Paint.Style.FILL
    }
    private val handFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF7426")
        style = Paint.Style.FILL
    }
    private val handHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFBC58")
        style = Paint.Style.FILL
    }
    private val handStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B83E12")
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val outerFlamePath = Path()
    private val innerFlamePath = Path()
    private val mouthPath = Path()
    private val eyeArcPath = Path()
    private val handPath = Path()
    private val tempRect = RectF()

    init {
        setupShaders()
        if (isInEditMode) {
            flickerPhase = 0.6f
        }
    }

    private fun setupShaders() {
        glowPaint.shader = RadialGradient(
            100f, 114f, 86f,
            intArrayOf(
                Color.parseColor("#44FF7A2F"),
                Color.parseColor("#1AFF8C24"),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )

        outerFlamePaint.shader = LinearGradient(
            100f, 22f, 100f, 178f,
            intArrayOf(
                Color.parseColor("#FFB647"),
                Color.parseColor("#FF8522"),
                Color.parseColor("#E84A1A")
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )

        innerFlamePaint.shader = LinearGradient(
            100f, 64f, 100f, 168f,
            intArrayOf(
                Color.parseColor("#FFF6B3"),
                Color.parseColor("#FFE066"),
                Color.parseColor("#FFB938")
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!isInEditMode) {
            startFlickerLoop()
            scheduleNextBlink()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAllAnimations()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val defaultPx = (132f * resources.displayMetrics.density).toInt()
        val width = resolveSize(defaultPx, widthMeasureSpec)
        val height = resolveSize(defaultPx, heightMeasureSpec)
        setMeasuredDimension(width, height)
    }

    // --- Public API ---

    fun setMascotState(newState: MascotState) {
        mainHandler.removeCallbacks(settleReactionRunnable)
        when (newState) {
            MascotState.SUCCESS -> triggerSuccess()
            MascotState.ERROR -> triggerError()
            else -> {
                lastBaseState = newState
                applyBaseState(newState)
            }
        }
    }

    fun trackTextLength(textLength: Int, maxChars: Int = DEFAULT_MAX_TRACKED_CHARS) {
        lastTrackedLength = textLength
        lastBaseState = MascotState.TRACKING
        if (state == MascotState.SUCCESS || state == MascotState.ERROR) {
            mainHandler.removeCallbacks(settleReactionRunnable)
            state = MascotState.TRACKING
        } else if (state != MascotState.TRACKING) {
            state = MascotState.TRACKING
        }
        animateHands(0f, 0f)
        animateLook(calculateLookX(textLength, maxChars), 0.55f)
    }

    fun setPasswordVisible(visible: Boolean) {
        isPasswordVisibleFlag = visible
        if (state == MascotState.PASSWORD_HIDDEN || state == MascotState.PASSWORD_PEEK ||
            lastBaseState == MascotState.PASSWORD_HIDDEN || lastBaseState == MascotState.PASSWORD_PEEK
        ) {
            val target = if (visible) MascotState.PASSWORD_PEEK else MascotState.PASSWORD_HIDDEN
            lastBaseState = target
            applyBaseState(target)
        }
    }

    fun onFormFocusChanged(isUsernameFocused: Boolean, isPasswordFocused: Boolean) {
        val resolved = resolveFocusState(
            isUsernameFocused = isUsernameFocused,
            isPasswordFocused = isPasswordFocused,
            isPasswordVisible = isPasswordVisibleFlag
        )
        lastBaseState = resolved
        if (state != MascotState.SUCCESS && state != MascotState.ERROR) {
            applyBaseState(resolved)
        }
    }

    fun triggerSuccess() {
        mainHandler.removeCallbacks(settleReactionRunnable)
        reactionAnimator?.cancel()
        state = MascotState.SUCCESS
        animateHands(0f, 0f)
        animateLook(0f, -0.1f)

        reactionAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 650L
            interpolator = OvershootInterpolator(1.6f)
            addUpdateListener { anim ->
                val t = anim.animatedValue as Float
                val arc = sin(t.coerceIn(0f, 1f) * PI).toFloat()
                bounceOffsetY = -12f * arc
                reactionScale = 1f + 0.08f * arc
                shakeOffsetX = 0f
                invalidate()
            }
            start()
        }
        mainHandler.postDelayed(settleReactionRunnable, 1500L)
    }

    fun triggerError() {
        mainHandler.removeCallbacks(settleReactionRunnable)
        reactionAnimator?.cancel()
        state = MascotState.ERROR
        animateHands(0f, 0f)
        animateLook(0f, 0.2f)

        reactionAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 520L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val t = anim.animatedValue as Float
                val decay = 1f - t
                shakeOffsetX = sin(t * PI * 6.0).toFloat() * 11f * decay
                bounceOffsetY = 0f
                reactionScale = 1f
                invalidate()
            }
            start()
        }
        mainHandler.postDelayed(settleReactionRunnable, 1300L)
    }

    // --- Internal animation helpers ---

    private fun applyBaseState(target: MascotState) {
        state = target
        bounceOffsetY = 0f
        shakeOffsetX = 0f
        reactionScale = 1f
        when (target) {
            MascotState.IDLE -> {
                animateHands(0f, 0f)
                animateLook(0f, 0f)
            }
            MascotState.TRACKING -> {
                animateHands(0f, 0f)
                animateLook(calculateLookX(lastTrackedLength), 0.55f)
            }
            MascotState.PASSWORD_HIDDEN -> {
                animateHands(1f, 1f)
                animateLook(0f, 0.1f)
            }
            MascotState.PASSWORD_PEEK -> {
                animateHands(1f, 0.18f)
                animateLook(0.15f, 0.55f)
            }
            MascotState.SUCCESS, MascotState.ERROR -> Unit
        }
        invalidate()
    }

    private fun startFlickerLoop() {
        flickerAnimator?.cancel()
        flickerAnimator = ValueAnimator.ofFloat(0f, (2.0 * PI).toFloat()).apply {
            duration = 2600L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                flickerPhase = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun scheduleNextBlink() {
        mainHandler.removeCallbacks(blinkRunnable)
        val delayMs = Random.nextLong(2600L, 4600L)
        mainHandler.postDelayed(blinkRunnable, delayMs)
    }

    private fun playBlink() {
        blinkAnimator?.cancel()
        blinkAnimator = ValueAnimator.ofFloat(0f, 1f, 0f).apply {
            duration = 160L
            addUpdateListener {
                blinkProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun animateLook(targetX: Float, targetY: Float) {
        lookXAnimator?.cancel()
        lookXAnimator = ValueAnimator.ofFloat(lookX, targetX).apply {
            duration = 180L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                lookX = it.animatedValue as Float
                invalidate()
            }
            start()
        }

        lookYAnimator?.cancel()
        lookYAnimator = ValueAnimator.ofFloat(lookY, targetY).apply {
            duration = 200L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                lookY = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun animateHands(targetLeft: Float, targetRight: Float) {
        val startLeft = leftHandCover
        val startRight = rightHandCover
        handsAnimator?.cancel()
        handsAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 260L
            interpolator = DecelerateInterpolator(1.4f)
            addUpdateListener {
                val t = it.animatedValue as Float
                leftHandCover = startLeft + (targetLeft - startLeft) * t
                rightHandCover = startRight + (targetRight - startRight) * t
                invalidate()
            }
            start()
        }
    }

    private fun stopAllAnimations() {
        mainHandler.removeCallbacks(blinkRunnable)
        mainHandler.removeCallbacks(settleReactionRunnable)
        flickerAnimator?.cancel()
        lookXAnimator?.cancel()
        lookYAnimator?.cancel()
        handsAnimator?.cancel()
        blinkAnimator?.cancel()
        reactionAnimator?.cancel()
    }

    // --- Drawing ---

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return

        val scale = size / CANVAS_SIZE
        val dx = (width - size) / 2f
        val dy = (height - size) / 2f

        canvas.save()
        canvas.translate(dx, dy)
        canvas.scale(scale, scale)

        // Apply reaction shake/bounce/scale around the character center
        canvas.translate(shakeOffsetX, bounceOffsetY)
        canvas.scale(reactionScale, reactionScale, 100f, 115f)

        val swayPrimary = sin(flickerPhase.toDouble()).toFloat()
        val swaySecondary = sin((flickerPhase * 2f + 0.9f).toDouble()).toFloat()
        val headLeanX = lookX * 3.5f

        // 1. Soft radial warm glow
        canvas.drawCircle(100f, 114f, 84f + swaySecondary * 2.2f, glowPaint)

        // 2. Outer flame silhouette
        drawOuterFlame(canvas, swayPrimary, swaySecondary, headLeanX)

        // 3. Bright yellow inner core
        drawInnerFlame(canvas, swayPrimary, swaySecondary, headLeanX)

        // 4. Cheeks
        cheekPaint.alpha = if (state == MascotState.SUCCESS) 125 else 70
        canvas.drawOval(55f + headLeanX * 0.4f, 123f, 71f + headLeanX * 0.4f, 133f, cheekPaint)
        canvas.drawOval(129f + headLeanX * 0.4f, 123f, 145f + headLeanX * 0.4f, 133f, cheekPaint)

        // 5. Eyes & eyebrows
        drawEyes(canvas, headLeanX)

        // 6. Mouth
        drawMouth(canvas, headLeanX)

        // 7. Little flame-hands (smoothly cover eyes on password entry)
        if (leftHandCover > 0.01f) {
            drawFlameHand(canvas, isLeft = true, cover = leftHandCover)
        }
        if (rightHandCover > 0.01f) {
            drawFlameHand(canvas, isLeft = false, cover = rightHandCover)
        }

        canvas.restore()
    }

    private fun drawOuterFlame(
        canvas: Canvas,
        swayPrimary: Float,
        swaySecondary: Float,
        headLeanX: Float
    ) {
        val tipX = 100f + swayPrimary * 5.2f + headLeanX * 1.1f
        val tipY = 23f + swaySecondary * 2.8f - if (state == MascotState.SUCCESS) 4f else 0f
        val sideLickY = 66f + swayPrimary * 2.5f

        outerFlamePath.reset()
        outerFlamePath.moveTo(100f, 176f)
        // Left rounded belly curving up to cute left-upper curve and tip
        outerFlamePath.cubicTo(52f, 176f, 36f, 144f, 44f, 108f)
        outerFlamePath.cubicTo(50f, 80f, 70f, 64f, 79f, 52f)
        outerFlamePath.cubicTo(86f, 42f, 92f, 32f, tipX, tipY)
        // Right upper tip curving down into a playful secondary right flame tuft
        outerFlamePath.cubicTo(112f + swayPrimary * 2f, 38f, 122f, 52f, 125f, sideLickY)
        outerFlamePath.cubicTo(132f, 57f, 140f, 59f, 141f + swaySecondary * 1.8f, 70f)
        outerFlamePath.cubicTo(156f, 92f, 162f, 124f, 152f, 148f)
        outerFlamePath.cubicTo(143f, 168f, 125f, 176f, 100f, 176f)
        outerFlamePath.close()

        canvas.drawPath(outerFlamePath, outerFlamePaint)
    }

    private fun drawInnerFlame(
        canvas: Canvas,
        swayPrimary: Float,
        swaySecondary: Float,
        headLeanX: Float
    ) {
        val innerTipX = 100f - swaySecondary * 3.0f + headLeanX * 0.7f
        val innerTipY = 64f + swayPrimary * 2.5f

        innerFlamePath.reset()
        innerFlamePath.moveTo(100f, 166f)
        innerFlamePath.cubicTo(68f, 166f, 56f, 142f, 64f, 114f)
        innerFlamePath.cubicTo(70f, 92f, 86f, 80f, innerTipX, innerTipY)
        innerFlamePath.cubicTo(114f, 80f, 130f, 94f, 136f, 116f)
        innerFlamePath.cubicTo(144f, 142f, 132f, 166f, 100f, 166f)
        innerFlamePath.close()

        canvas.drawPath(innerFlamePath, innerFlamePaint)
    }

    private fun drawEyes(canvas: Canvas, headLeanX: Float) {
        val leftX = 79f + headLeanX * 0.45f
        val rightX = 121f + headLeanX * 0.45f
        val eyeY = 112f + lookY * 2.2f

        when (state) {
            MascotState.SUCCESS -> {
                // Happy smiling curved ^ ^ eyes
                drawHappyEyeArc(canvas, leftX, eyeY + 2f)
                drawHappyEyeArc(canvas, rightX, eyeY + 2f)
            }
            MascotState.PASSWORD_HIDDEN -> {
                // Eyes gently closed behind raised hands
                drawClosedEye(canvas, leftX, eyeY)
                drawClosedEye(canvas, rightX, eyeY)
            }
            MascotState.PASSWORD_PEEK -> {
                // Left eye closed behind hand, right eye peeking downward
                drawClosedEye(canvas, leftX, eyeY)
                drawOpenEye(canvas, rightX, eyeY, isShocked = false)
            }
            MascotState.ERROR -> {
                drawOpenEye(canvas, leftX, eyeY, isShocked = true)
                drawOpenEye(canvas, rightX, eyeY, isShocked = true)
                // Worried angled eyebrows
                featureStrokePaint.strokeWidth = 3.0f
                canvas.drawLine(leftX - 9f, eyeY - 14f, leftX + 6f, eyeY - 19f, featureStrokePaint)
                canvas.drawLine(rightX - 6f, eyeY - 19f, rightX + 9f, eyeY - 14f, featureStrokePaint)
            }
            MascotState.IDLE, MascotState.TRACKING -> {
                if (blinkProgress > 0.78f) {
                    drawClosedEye(canvas, leftX, eyeY)
                    drawClosedEye(canvas, rightX, eyeY)
                } else {
                    drawOpenEye(canvas, leftX, eyeY, isShocked = false)
                    drawOpenEye(canvas, rightX, eyeY, isShocked = false)
                }
            }
        }
    }

    private fun drawOpenEye(canvas: Canvas, cx: Float, cy: Float, isShocked: Boolean) {
        val openness = (1f - blinkProgress * 0.92f).coerceIn(0.08f, 1f)
        val rx = if (isShocked) 13.0f else 12.2f
        val ry = rx * openness

        tempRect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        canvas.drawOval(tempRect, eyeWhitePaint)
        canvas.drawOval(tempRect, eyeRimPaint)

        // Pupil smoothly offset by lookX / lookY
        val pupilRadius = if (isShocked) 4.4f else 6.0f
        val pupilDx = if (isShocked) 0f else lookX * 4.5f
        val pupilDy = if (isShocked) 0f else lookY * 3.4f * openness
        val px = cx + pupilDx
        val py = cy + pupilDy

        canvas.drawCircle(px, py, pupilRadius.coerceAtMost(ry), pupilPaint)

        // Crisp white catchlight sparkle
        if (openness > 0.45f) {
            val sparkleR = if (isShocked) 1.7f else 2.2f
            canvas.drawCircle(px - 2.1f, py - 2.1f, sparkleR, catchlightPaint)
        }
    }

    private fun drawClosedEye(canvas: Canvas, cx: Float, cy: Float) {
        eyeArcPath.reset()
        eyeArcPath.moveTo(cx - 10f, cy)
        eyeArcPath.quadTo(cx, cy + 5.5f, cx + 10f, cy)
        featureStrokePaint.strokeWidth = 3.2f
        canvas.drawPath(eyeArcPath, featureStrokePaint)
    }

    private fun drawHappyEyeArc(canvas: Canvas, cx: Float, cy: Float) {
        eyeArcPath.reset()
        eyeArcPath.moveTo(cx - 10.5f, cy + 2f)
        eyeArcPath.quadTo(cx, cy - 9.5f, cx + 10.5f, cy + 2f)
        featureStrokePaint.strokeWidth = 3.6f
        canvas.drawPath(eyeArcPath, featureStrokePaint)
    }

    private fun drawMouth(canvas: Canvas, headLeanX: Float) {
        val mx = 100f + headLeanX * 0.45f
        val my = 132f + lookY * 1.4f
        featureStrokePaint.strokeWidth = 3.2f

        mouthPath.reset()
        when (state) {
            MascotState.SUCCESS -> {
                // Big cheerful open smile
                mouthPath.moveTo(mx - 12f, my - 2f)
                mouthPath.quadTo(mx, my + 16f, mx + 12f, my - 2f)
                mouthPath.close()
                canvas.drawPath(mouthPath, mouthFillPaint)
                canvas.drawPath(mouthPath, featureStrokePaint)
            }
            MascotState.ERROR -> {
                // Wavy worried/shocked mouth
                mouthPath.moveTo(mx - 10f, my + 5f)
                mouthPath.cubicTo(mx - 5f, my - 2f, mx + 5f, my - 2f, mx + 10f, my + 5f)
                canvas.drawPath(mouthPath, featureStrokePaint)
            }
            MascotState.PASSWORD_PEEK -> {
                // Playful subtle smirk
                mouthPath.moveTo(mx - 7f, my + 1f)
                mouthPath.quadTo(mx + 2f, my + 7f, mx + 9f, my - 1f)
                canvas.drawPath(mouthPath, featureStrokePaint)
            }
            MascotState.PASSWORD_HIDDEN -> {
                // Shy tiny smile
                mouthPath.moveTo(mx - 5f, my + 1f)
                mouthPath.quadTo(mx, my + 5f, mx + 5f, my + 1f)
                canvas.drawPath(mouthPath, featureStrokePaint)
            }
            MascotState.IDLE, MascotState.TRACKING -> {
                // Friendly warm smile
                mouthPath.moveTo(mx - 8.5f, my)
                mouthPath.quadTo(mx, my + 8.5f, mx + 8.5f, my)
                canvas.drawPath(mouthPath, featureStrokePaint)
            }
        }
    }

    private fun drawFlameHand(canvas: Canvas, isLeft: Boolean, cover: Float) {
        // Resting position tucked low at the bottom-sides; raised position right over each eye
        val startX = if (isLeft) 50f else 150f
        val startY = 176f
        val endX = if (isLeft) 79f else 121f
        val endY = 113f

        val cx = startX + (endX - startX) * cover
        val cy = startY + (endY - startY) * cover
        val rotation = if (isLeft) {
            -28f + 40f * cover
        } else {
            28f - 40f * cover
        }

        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotation)

        // Cute rounded flame-mitten with 3 little soft scalloped fingers
        handPath.reset()
        handPath.moveTo(-13f, 6f)
        handPath.cubicTo(-16f, -4f, -13f, -15f, -6f, -15f)
        handPath.cubicTo(-3f, -20f, 3f, -20f, 6f, -15f)
        handPath.cubicTo(13f, -15f, 16f, -4f, 13f, 6f)
        handPath.cubicTo(11f, 15f, -11f, 15f, -13f, 6f)
        handPath.close()

        canvas.drawPath(handPath, handFillPaint)
        canvas.drawCircle(0f, 1f, 6.5f, handHighlightPaint)
        canvas.drawPath(handPath, handStrokePaint)

        canvas.restore()
    }
}
