package com.example.cast

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.util.LruCache
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.i18n.HorizonStrings
import com.example.ui.i18n.localizedTvTexts
import com.example.ui.i18n.stringsForLanguage
import com.example.vision.DetectedFaceBox
import com.example.data.local.entity.MealPlanEntity
import com.example.data.local.entity.StudentEntity
import com.example.ui.components.dayFullLabel
import com.example.ui.components.dessertDrawableRes
import com.example.ui.components.dishDrawableRes
import com.example.ui.components.sideDrawableRes
import java.io.ByteArrayOutputStream
import kotlin.math.max

data class TvDisplaySnapshot(
    val schoolName: String = "",
    val languageCode: String = "FR",
    val tvWelcomeTitle: String = "",
    val tvWelcomeSubtitle: String = "",
    val tvFooterMessage: String = "",
    val tvShowClass: Boolean = true,
    val tvShowRemainingCount: Boolean = true,
    val fullDate: String = "",
    val currentTime: String = "",
    val presentCount: Int = 0,
    val remainingCount: Int = 0,
    val latestStudentUid: String? = null,
    val latestStudentName: String? = null,
    val latestStudentClass: String? = null,
    val latestStudentGender: String? = null,
    val latestStudentAvatarColorHex: Long? = null,
    val latestStudentPhotoUri: String? = null,
    val todayMealDayIndex: Int = 0,
    val todayMealMainDish: String = "",
    val todayMealSideDish: String = "",
    val todayMealDessert: String = "",
    val todayMealStyleKey: String = MealPlanEntity.STYLE_COUSCOUS,
    val todayMealMainPhotoUri: String? = null,
    val todayMealSidePhotoUri: String? = null,
    val todayMealDessertPhotoUri: String? = null,
    val activeEvent: TvCastEvent? = null
)

/**
 * Renders an authentic 16:9 JPEG frame of the École Horizon TV screen
 * (welcome campus dashboard or full-screen check-in result overlay) for Google Cast.
 *
 * Uses preloaded in-memory student portraits, cached campus backdrop, and pre-rendered
 * result frames so check-in overlays push instantaneously in a single network burst.
 */
class TvFrameRenderer(private val context: Context?) {

    private var cachedBackdrop: Bitmap? = null
    private val tvRenderLock = Any()
    private val prewarmRenderLock = Any()
    private val liveRenderLock = Any()

    private val jakartaRegular: Typeface by lazy {
        loadFontOrNull(R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
    }

    private val jakartaBold: Typeface by lazy {
        Typeface.create(jakartaRegular, Typeface.BOLD)
    }

    private val sansBold: Typeface by lazy {
        Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    private val pacificoTypeface: Typeface by lazy {
        loadFontOrNull(R.font.pacifico) ?: Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    }

    private val tvRenderBitmap: Bitmap by lazy {
        Bitmap.createBitmap(TV_WIDTH, TV_HEIGHT, Bitmap.Config.RGB_565)
    }

    private val tvRenderCanvas: Canvas by lazy {
        Canvas(tvRenderBitmap)
    }

    private val tvOutStream = ByteArrayOutputStream(98_304)

    private val prewarmBitmap: Bitmap by lazy {
        Bitmap.createBitmap(TV_WIDTH, TV_HEIGHT, Bitmap.Config.RGB_565)
    }

    private val prewarmCanvas: Canvas by lazy {
        Canvas(prewarmBitmap)
    }

    private val prewarmOutStream = ByteArrayOutputStream(98_304)

    private val liveBitmap: Bitmap by lazy {
        Bitmap.createBitmap(LIVE_WIDTH, LIVE_HEIGHT, Bitmap.Config.RGB_565)
    }

    private val liveCanvas: Canvas by lazy {
        Canvas(liveBitmap)
    }

    private val liveOutStream = ByteArrayOutputStream(65_536)
    private val liveMatrix = Matrix()
    private val liveRect = RectF()
    private val liveBitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val liveBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4.5f
        strokeCap = Paint.Cap.ROUND
    }
    private val liveHudScrimPaint = Paint().apply {
        style = Paint.Style.FILL
        shader = LinearGradient(
            0f, 0f, 0f, LIVE_HUD_HEIGHT + 24f,
            intArrayOf(Color.argb(210, 67, 20, 7), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
    }
    private val livePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val studentPhotoCache = LruCache<String, Bitmap>(32)
    private val preRenderedResultCache = LruCache<String, ByteArray>(96)

    private fun loadFontOrNull(fontRes: Int): Typeface? {
        val ctx = context ?: return null
        return runCatching { ResourcesCompat.getFont(ctx, fontRes) }.getOrNull()
    }

    fun clearPreRenderedCache() {
        synchronized(preRenderedResultCache) {
            preRenderedResultCache.evictAll()
        }
    }

    fun prewarmStudentResultFrames(
        students: List<StudentEntity>,
        baseSnapshot: TvDisplaySnapshot,
        shouldContinue: () -> Boolean = { true }
    ) {
        val activeStudents = students.filter { it.isActive }.take(48)
        for (stu in activeStudents) {
            if (!shouldContinue()) return
            val event = TvCastEvent(
                type = "ACCEPTED",
                studentUid = stu.studentUid,
                displayName = stu.displayFullName,
                className = stu.className,
                gender = stu.gender,
                profilePhotoUri = stu.profilePhotoUri
            )
            val snap = baseSnapshot.copy(activeEvent = event)
            val cacheKey = buildPreRenderCacheKey(snap)
            val alreadyCached = synchronized(preRenderedResultCache) {
                preRenderedResultCache.get(cacheKey) != null
            }
            if (!alreadyCached) {
                runCatching { renderIntoCacheIsolated(snap, cacheKey) }
            }
        }
        if (!shouldContinue()) return
        // Also pre-warm the Unknown red frame & base Welcome frame without ever blocking live renders
        runCatching {
            val unknownSnap = baseSnapshot.copy(activeEvent = TvCastEvent(type = "UNKNOWN"))
            val unknownKey = buildPreRenderCacheKey(unknownSnap)
            if (synchronized(preRenderedResultCache) { preRenderedResultCache.get(unknownKey) == null }) {
                renderIntoCacheIsolated(unknownSnap, unknownKey)
            }
            if (!shouldContinue()) return
            val welcomeSnap = baseSnapshot.copy(activeEvent = null)
            val welcomeKey = buildPreRenderCacheKey(welcomeSnap)
            if (synchronized(preRenderedResultCache) { preRenderedResultCache.get(welcomeKey) == null }) {
                renderIntoCacheIsolated(welcomeSnap, welcomeKey)
            }
        }
    }

    private fun renderIntoCacheIsolated(snapshot: TvDisplaySnapshot, cacheKey: String) {
        val bytes = synchronized(prewarmRenderLock) {
            val canvas = prewarmCanvas
            val strings = stringsForLanguage(snapshot.languageCode)
            canvas.save()
            canvas.scale(TV_WIDTH.toFloat() / DESIGN_WIDTH, TV_HEIGHT.toFloat() / DESIGN_HEIGHT)
            val active = snapshot.activeEvent
            if (active != null) {
                drawEventOverlay(canvas, snapshot, active, strings)
            } else {
                drawWelcomeDashboard(canvas, snapshot, strings)
            }
            canvas.restore()

            prewarmOutStream.reset()
            prewarmBitmap.compress(Bitmap.CompressFormat.JPEG, TV_JPEG_QUALITY, prewarmOutStream)
            prewarmOutStream.toByteArray()
        }
        synchronized(preRenderedResultCache) {
            preRenderedResultCache.put(cacheKey, bytes)
        }
    }

    fun renderJpegFrame(snapshot: TvDisplaySnapshot): ByteArray {
        val cacheKey = buildPreRenderCacheKey(snapshot)
        synchronized(preRenderedResultCache) {
            preRenderedResultCache.get(cacheKey)?.let { return it }
        }

        val bytes = synchronized(tvRenderLock) {
            val canvas = tvRenderCanvas
            val strings = stringsForLanguage(snapshot.languageCode)
            canvas.save()
            canvas.scale(TV_WIDTH.toFloat() / DESIGN_WIDTH, TV_HEIGHT.toFloat() / DESIGN_HEIGHT)
            val active = snapshot.activeEvent
            if (active != null) {
                drawEventOverlay(canvas, snapshot, active, strings)
            } else {
                drawWelcomeDashboard(canvas, snapshot, strings)
            }
            canvas.restore()

            tvOutStream.reset()
            tvRenderBitmap.compress(Bitmap.CompressFormat.JPEG, TV_JPEG_QUALITY, tvOutStream)
            tvOutStream.toByteArray()
        }

        synchronized(preRenderedResultCache) {
            preRenderedResultCache.put(cacheKey, bytes)
        }
        return bytes
    }

    private fun buildPreRenderCacheKey(snapshot: TvDisplaySnapshot): String {
        val ev = snapshot.activeEvent
        return if (ev != null) {
            val timePart = if (ev.type == "ALREADY_CHECKED_IN") ev.timeFormatted else ""
            listOf(
                "EV",
                snapshot.languageCode,
                snapshot.tvShowClass.toString(),
                ev.type,
                ev.studentUid,
                ev.displayName,
                ev.className,
                ev.gender,
                ev.profilePhotoUri.orEmpty(),
                timePart
            ).joinToString("|")
        } else {
            listOf(
                "WELCOME",
                snapshot.languageCode,
                snapshot.schoolName,
                snapshot.tvWelcomeTitle,
                snapshot.tvWelcomeSubtitle,
                snapshot.tvFooterMessage,
                snapshot.tvShowClass.toString(),
                snapshot.tvShowRemainingCount.toString(),
                snapshot.fullDate,
                snapshot.currentTime,
                snapshot.presentCount.toString(),
                snapshot.remainingCount.toString(),
                snapshot.latestStudentUid.orEmpty(),
                snapshot.latestStudentName.orEmpty(),
                snapshot.latestStudentClass.orEmpty(),
                snapshot.latestStudentGender.orEmpty(),
                snapshot.latestStudentPhotoUri.orEmpty(),
                snapshot.todayMealDayIndex.toString(),
                snapshot.todayMealMainDish,
                snapshot.todayMealSideDish,
                snapshot.todayMealDessert,
                snapshot.todayMealStyleKey,
                snapshot.todayMealMainPhotoUri.orEmpty(),
                snapshot.todayMealSidePhotoUri.orEmpty(),
                snapshot.todayMealDessertPhotoUri.orEmpty()
            ).joinToString("|")
        }
    }

    /**
     * Renders a zero-allocation, low-latency 960x540 live camera frame with HUD, face detection
     * boxes, and active check-in overlay for real-time LAN/Cast streaming to the TV.
     */
    fun renderLiveCameraOverlayJpeg(
        cameraBitmap: Bitmap,
        mirror: Boolean,
        snapshot: TvDisplaySnapshot,
        faceBoxes: List<DetectedFaceBox>
    ): ByteArray = synchronized(liveRenderLock) {
        val w = LIVE_WIDTH.toFloat()
        val h = LIVE_HEIGHT.toFloat()
        val canvas = liveCanvas
        val strings = stringsForLanguage(snapshot.languageCode)
        val isRtl = strings.languageCode.equals("AR", ignoreCase = true)
        val boldFont = if (isRtl) sansBold else jakartaBold
        val regularFont = fontForLanguage(strings.languageCode)

        // 1. Center-crop live camera feed into 16:9 TV frame
        canvas.drawColor(COLOR_LIVE_BG)
        val srcW = cameraBitmap.width.toFloat().coerceAtLeast(1f)
        val srcH = cameraBitmap.height.toFloat().coerceAtLeast(1f)
        val scale = max(w / srcW, h / srcH)
        val scaledW = srcW * scale
        val scaledH = srcH * scale
        val dx = (w - scaledW) / 2f
        val dy = (h - scaledH) / 2f

        liveMatrix.reset()
        if (mirror) {
            liveMatrix.setScale(-scale, scale)
            liveMatrix.postTranslate(dx + scaledW, dy)
        } else {
            liveMatrix.setScale(scale, scale)
            liveMatrix.postTranslate(dx, dy)
        }
        canvas.drawBitmap(cameraBitmap, liveMatrix, liveBitmapPaint)

        // 2. ML Kit face bounding boxes + cyan corner reticle
        faceBoxes.forEach { box ->
            val nr = box.normalizedRect
            liveRect.set(
                dx + nr.left * scaledW,
                dy + nr.top * scaledH,
                dx + nr.right * scaledW,
                dy + nr.bottom * scaledH
            )
            liveBoxPaint.color = if (box.isCentered) COLOR_ACCEPTED_MID else COLOR_CYAN_FRAME
            canvas.drawRoundRect(liveRect, 12f, 12f, liveBoxPaint)
        }

        // 3. Top HUD bar with School Name, LIVE badge, time & count
        canvas.drawRect(0f, 0f, w, LIVE_HUD_HEIGHT + 24f, liveHudScrimPaint)

        val paint = livePaint
        paint.reset()
        paint.isAntiAlias = true
        paint.style = Paint.Style.FILL

        val pad = 28f
        val displaySchool = snapshot.schoolName.ifBlank { strings.appName }
        paint.typeface = boldFont
        paint.color = Color.WHITE
        paint.textSize = 24f
        paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        canvas.drawText(
            ellipsizeText(displaySchool, paint, w * 0.45f),
            if (isRtl) w - pad else pad,
            34f,
            paint
        )

        paint.typeface = regularFont
        paint.color = Color.argb(220, 226, 232, 240)
        paint.textSize = 16f
        canvas.drawText(
            "${strings.schoolSubtitle} • ${snapshot.presentCount} ${strings.tvCheckedInToday}",
            if (isRtl) w - pad else pad,
            58f,
            paint
        )

        // LIVE red badge + clock on opposite side
        val clockX = if (isRtl) pad else w - pad
        paint.textAlign = if (isRtl) Paint.Align.LEFT else Paint.Align.RIGHT
        paint.typeface = jakartaBold
        paint.color = Color.WHITE
        paint.textSize = 28f
        canvas.drawText(snapshot.currentTime, clockX, 36f, paint)

        paint.textSize = 14f
        val liveTextW = paint.measureText(strings.tvLiveStreamBadge)
        val pillW = liveTextW + 36f
        val pillH = 24f
        val pillLeft = if (isRtl) pad else w - pad - pillW
        val pillTop = 44f
        paint.color = Color.argb(220, 220, 38, 38)
        liveRect.set(pillLeft, pillTop, pillLeft + pillW, pillTop + pillH)
        canvas.drawRoundRect(liveRect, 12f, 12f, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(pillLeft + 13f, pillTop + pillH / 2f, 4f, paint)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(strings.tvLiveStreamBadge, pillLeft + 22f, pillTop + 17f, paint)

        // 4. Active check-in overlay banner if a student just scanned
        snapshot.activeEvent?.let { ev ->
            val bannerH = 114f
            val bannerMargin = 28f
            val bannerLeft = bannerMargin
            val bannerTop = h - bannerH - 22f
            val bannerRight = w - bannerMargin
            val bannerBottom = h - 22f
            val bannerWidth = bannerRight - bannerLeft
            val bannerCenterY = (bannerTop + bannerBottom) / 2f

            val accentColor = when (ev.type) {
                "ACCEPTED" -> COLOR_ACCEPTED_MID
                "ALREADY_CHECKED_IN" -> COLOR_WARNING_MID
                else -> COLOR_ERROR_MID
            }
            paint.color = Color.argb(242, 255, 255, 255)
            liveRect.set(bannerLeft, bannerTop, bannerRight, bannerBottom)
            canvas.drawRoundRect(liveRect, 20f, 20f, paint)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            paint.color = Color.argb(50, 44, 19, 6)
            canvas.drawRoundRect(liveRect, 20f, 20f, paint)
            paint.style = Paint.Style.FILL

            paint.color = accentColor
            liveRect.set(
                if (isRtl) bannerRight - 12f else bannerLeft,
                bannerTop,
                if (isRtl) bannerRight else bannerLeft + 12f,
                bannerBottom
            )
            canvas.drawRoundRect(liveRect, 6f, 6f, paint)

            val hasAvatar = ev.type == "ACCEPTED" || ev.type == "ALREADY_CHECKED_IN"
            val avatarRadius = 38f
            val avatarOffset = if (hasAvatar) 98f else 0f
            if (hasAvatar) {
                val avatarCx = if (isRtl) bannerRight - 28f - avatarRadius else bannerLeft + 28f + avatarRadius
                drawStudentAvatarCircle(
                    canvas = canvas,
                    cx = avatarCx,
                    cy = bannerCenterY,
                    radius = avatarRadius,
                    studentUid = ev.studentUid,
                    photoUri = ev.profilePhotoUri,
                    isGirl = ev.gender == "F",
                    baseColorInt = accentColor,
                    borderColor = accentColor
                )
            }

            val headline = when (ev.type) {
                "ACCEPTED" -> "${strings.tvOverlayWelcome} — ${ev.displayName}"
                "ALREADY_CHECKED_IN" -> "😝 ${strings.tvOverlayAlready} — ${ev.displayName}"
                else -> "😔 ${strings.tvOverlayVerificationRequired}"
            }
            val subline = when (ev.type) {
                "ACCEPTED" -> if (ev.className.isNotBlank()) "${ev.className} • ${strings.tvOverlayAccepted}" else strings.tvOverlayAccepted
                "ALREADY_CHECKED_IN" -> if (ev.className.isNotBlank()) "${ev.className} • ${strings.tvOverlayEnjoyMeal}" else strings.tvOverlayEnjoyMeal
                else -> strings.tvOverlayContactSupervisor
            }

            val textX = if (isRtl) bannerRight - 32f - avatarOffset else bannerLeft + 32f + avatarOffset
            paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
            paint.typeface = boldFont
            paint.color = accentColor
            paint.textSize = 30f
            canvas.drawText(
                ellipsizeText(headline, paint, bannerWidth - 64f - avatarOffset),
                textX,
                bannerTop + 48f,
                paint
            )
            paint.typeface = regularFont
            paint.color = COLOR_TEXT_NAVY
            paint.textSize = 20f
            canvas.drawText(
                ellipsizeText(subline, paint, bannerWidth - 64f - avatarOffset),
                textX,
                bannerTop + 84f,
                paint
            )
        }

        liveOutStream.reset()
        liveBitmap.compress(Bitmap.CompressFormat.JPEG, LIVE_JPEG_QUALITY, liveOutStream)
        liveOutStream.toByteArray()
    }

    private fun drawWelcomeDashboard(
        canvas: Canvas,
        snapshot: TvDisplaySnapshot,
        strings: HorizonStrings
    ) {
        val w = DESIGN_WIDTH
        val h = DESIGN_HEIGHT
        val isRtl = strings.languageCode.equals("AR", ignoreCase = true)

        // 1. Campus photo backdrop + atmospheric navy scrim
        drawCampusBackdrop(canvas, w, h)

        val (welcomeTitle, welcomeSubtitle, footerMessage) = localizedTvTexts(
            snapshot.tvWelcomeTitle,
            snapshot.tvWelcomeSubtitle,
            snapshot.tvFooterMessage,
            strings
        )

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 2. Top bar: School badge + Date/Time
        val sidePad = 64f
        val topY = 48f

        // Graduation/school emblem circle + brand text
        val badgeRadius = 42f
        val badgeCx = if (isRtl) w - sidePad - badgeRadius else sidePad + badgeRadius
        val badgeCy = topY + badgeRadius

        paint.style = Paint.Style.FILL
        paint.color = Color.argb(46, 255, 255, 255)
        canvas.drawCircle(badgeCx, badgeCy, badgeRadius, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.argb(120, 255, 255, 255)
        canvas.drawCircle(badgeCx, badgeCy, badgeRadius, paint)
        drawSchoolCapGlyph(canvas, badgeCx, badgeCy, 42f, Color.WHITE)

        paint.style = Paint.Style.FILL
        paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
        paint.color = Color.WHITE
        paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        val brandX = if (isRtl) badgeCx - badgeRadius - 22f else badgeCx + badgeRadius + 22f
        paint.textSize = 44f
        val schoolDisplay = snapshot.schoolName.ifBlank { strings.appName }
        canvas.drawText(ellipsizeText(schoolDisplay, paint, w * 0.48f), brandX, topY + 42f, paint)

        paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.NORMAL)
        paint.color = Color.argb(225, 255, 255, 255)
        paint.textSize = 26f
        canvas.drawText(strings.schoolSubtitle, brandX, topY + 78f, paint)

        // Date & clock on opposite edge
        paint.textAlign = if (isRtl) Paint.Align.LEFT else Paint.Align.RIGHT
        val clockX = if (isRtl) sidePad else w - sidePad
        paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
        paint.color = Color.argb(235, 255, 255, 255)
        paint.textSize = 30f
        canvas.drawText(snapshot.fullDate, clockX, topY + 34f, paint)

        paint.typeface = Typeface.create(jakartaRegular, Typeface.BOLD)
        paint.color = Color.WHITE
        paint.textSize = 74f
        canvas.drawText(snapshot.currentTime, clockX, topY + 106f, paint)

        // 3. Middle Hero: Welcome Title + Gold Curve + Subtitle + Today's Meal | Latest Check-In Card
        val hasTodayMeal = snapshot.todayMealMainDish.isNotBlank()
        val heroCenterY = if (hasTodayMeal) h * 0.34f else h * 0.49f
        val heroTextX = if (isRtl) w - sidePad else sidePad

        paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        if (isRtl) {
            paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            paint.textSize = if (hasTodayMeal) 82f else 96f
        } else {
            paint.typeface = pacificoTypeface
            paint.textSize = if (hasTodayMeal) 88f else 104f
        }
        paint.color = Color.WHITE
        canvas.drawText(welcomeTitle, heroTextX, heroCenterY - 18f, paint)

        // Curved gold underline under Welcome title
        val underlineWidth = 380f
        val underlineStartX = if (isRtl) w - sidePad - underlineWidth else sidePad
        val underlineY = heroCenterY + 6f
        val curve = Path().apply {
            moveTo(underlineStartX, underlineY + 12f)
            quadTo(
                underlineStartX + underlineWidth * 0.45f,
                underlineY - 10f,
                underlineStartX + underlineWidth,
                underlineY + 8f
            )
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = COLOR_GOLD_ACCENT
        canvas.drawPath(curve, paint)

        paint.style = Paint.Style.FILL
        paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
        paint.color = Color.WHITE
        paint.textSize = if (hasTodayMeal) 36f else 42f
        canvas.drawText(welcomeSubtitle, heroTextX, heroCenterY + 64f, paint)

        // Latest Check-In Card geometry (also used to bound Today's Meal card width cleanly)
        val cardW = 790f
        val cardH = 300f
        val cardLeft = if (isRtl) sidePad else w - sidePad - cardW
        val cardTop = h * 0.48f - cardH / 2f

        if (hasTodayMeal) {
            val mealCardW = w - sidePad * 2f - cardW - 56f
            val mealCardLeft = if (isRtl) w - sidePad - mealCardW else sidePad
            val mealCardTop = heroCenterY + 100f
            val mealCardH = 266f
            drawTodayMealCard(
                canvas = canvas,
                rect = RectF(mealCardLeft, mealCardTop, mealCardLeft + mealCardW, mealCardTop + mealCardH),
                snapshot = snapshot,
                strings = strings,
                isRtl = isRtl
            )
        }

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH)

        paint.style = Paint.Style.FILL
        paint.color = Color.argb(40, 67, 20, 7)
        canvas.drawRoundRect(RectF(cardLeft, cardTop + 8f, cardLeft + cardW, cardTop + cardH + 8f), 40f, 40f, paint)
        paint.color = Color.argb(238, 255, 251, 235)
        canvas.drawRoundRect(cardRect, 40f, 40f, paint)

        val cardPad = 36f
        paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
        paint.color = COLOR_TEXT_SLATE
        paint.textSize = 26f
        paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        val cardTitleX = if (isRtl) cardRect.right - cardPad else cardRect.left + cardPad
        canvas.drawText(strings.tvLatestCheckIn, cardTitleX, cardRect.top + 52f, paint)

        if (!snapshot.latestStudentName.isNullOrBlank()) {
            val avatarRadius = 68f
            val avatarCx = if (isRtl) cardRect.right - cardPad - avatarRadius else cardRect.left + cardPad + avatarRadius
            val avatarCy = cardRect.top + 178f

            drawStudentAvatarCircle(
                canvas = canvas,
                cx = avatarCx,
                cy = avatarCy,
                radius = avatarRadius,
                studentUid = snapshot.latestStudentUid,
                photoUri = snapshot.latestStudentPhotoUri,
                isGirl = snapshot.latestStudentGender == "F",
                baseColorInt = (snapshot.latestStudentAvatarColorHex?.toInt() ?: 0xFFEA580C.toInt()),
                borderColor = Color.WHITE
            )

            val infoX = if (isRtl) avatarCx - avatarRadius - 26f else avatarCx + avatarRadius + 26f
            paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
            paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
            paint.color = COLOR_TEXT_NAVY
            paint.textSize = 38f
            val clippedName = ellipsizeText(snapshot.latestStudentName, paint, cardW - 240f)
            canvas.drawText(clippedName, infoX, cardRect.top + 148f, paint)

            var badgeTop = cardRect.top + 186f
            if (snapshot.tvShowClass && !snapshot.latestStudentClass.isNullOrBlank()) {
                paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.NORMAL)
                paint.color = COLOR_TEXT_SLATE
                paint.textSize = 28f
                canvas.drawText(snapshot.latestStudentClass, infoX, cardRect.top + 188f, paint)
                badgeTop = cardRect.top + 208f
            }

            val isGirl = snapshot.latestStudentGender == "F"
            val statusLabel = if (isGirl) strings.presentFemaleShort else strings.presentMaleShort
            paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
            paint.textSize = 24f
            val labelWidth = paint.measureText(statusLabel)
            val pillW = labelWidth + 52f
            val pillH = 44f
            val pillLeft = if (isRtl) infoX - pillW else infoX
            val pillRect = RectF(pillLeft, badgeTop, pillLeft + pillW, badgeTop + pillH)

            paint.color = COLOR_ACCEPTED_MID
            canvas.drawRoundRect(pillRect, 22f, 22f, paint)

            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(statusLabel, pillRect.centerX(), pillRect.centerY() + 8f, paint)
        } else {
            paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.NORMAL)
            paint.color = COLOR_TEXT_SLATE
            paint.textSize = 28f
            paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
            canvas.drawText(strings.tvWaitingFirstStudent, cardTitleX, cardRect.top + 165f, paint)
        }

        // 4. Bottom Counter Pills
        val countersY = h - 208f
        val pillWidth = 360f
        val pillHeight = 110f
        if (snapshot.tvShowRemainingCount) {
            val gap = 36f
            val startX = (w - (pillWidth * 2f + gap)) / 2f
            val firstRect = RectF(startX, countersY, startX + pillWidth, countersY + pillHeight)
            val secondRect = RectF(startX + pillWidth + gap, countersY, startX + pillWidth * 2f + gap, countersY + pillHeight)
            if (isRtl) {
                drawCounterPill(canvas, secondRect, snapshot.presentCount, strings.tvCheckedInToday, strings.languageCode, isRtl = true)
                drawCounterPill(canvas, firstRect, snapshot.remainingCount, strings.tvRemaining, strings.languageCode, isRtl = true)
            } else {
                drawCounterPill(canvas, firstRect, snapshot.presentCount, strings.tvCheckedInToday, strings.languageCode, isRtl = false)
                drawCounterPill(canvas, secondRect, snapshot.remainingCount, strings.tvRemaining, strings.languageCode, isRtl = false)
            }
        } else {
            val centerRect = RectF((w - pillWidth) / 2f, countersY, (w + pillWidth) / 2f, countersY + pillHeight)
            drawCounterPill(canvas, centerRect, snapshot.presentCount, strings.tvCheckedInToday, strings.languageCode, isRtl = isRtl)
        }

        // 5. Footer ticker bar
        val footerH = 68f
        val footerRect = RectF(0f, h - footerH, w, h)
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(235, 67, 20, 7)
        canvas.drawRect(footerRect, paint)

        paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
        paint.color = Color.WHITE
        paint.textSize = 28f
        paint.textAlign = Paint.Align.CENTER
        val footerText = "★  $footerMessage  ★"
        canvas.drawText(footerText, w / 2f, h - 24f, paint)
    }

    private fun drawCounterPill(
        canvas: Canvas,
        rect: RectF,
        count: Int,
        label: String,
        languageCode: String,
        isRtl: Boolean
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(35, 67, 20, 7)
        canvas.drawRoundRect(RectF(rect.left, rect.top + 5f, rect.right, rect.bottom + 5f), 28f, 28f, paint)
        paint.color = Color.argb(235, 255, 255, 255)
        canvas.drawRoundRect(rect, 28f, 28f, paint)

        // Orange icon dot
        val iconRadius = 24f
        val iconCx = if (isRtl) rect.right - 46f else rect.left + 46f
        val iconCy = rect.centerY()
        paint.color = Color.argb(36, 234, 88, 12)
        canvas.drawCircle(iconCx, iconCy, iconRadius, paint)
        paint.color = COLOR_PRIMARY_VIOLET
        canvas.drawCircle(iconCx - 6f, iconCy - 4f, 6f, paint)
        canvas.drawCircle(iconCx + 6f, iconCy - 4f, 6f, paint)
        canvas.drawOval(RectF(iconCx - 13f, iconCy + 3f, iconCx + 13f, iconCy + 14f), paint)

        val textX = if (isRtl) iconCx - 40f else iconCx + 40f
        paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        paint.typeface = Typeface.create(jakartaRegular, Typeface.BOLD)
        paint.color = COLOR_TEXT_NAVY
        paint.textSize = 44f
        canvas.drawText("$count", textX, rect.top + 52f, paint)

        paint.typeface = Typeface.create(fontForLanguage(languageCode), Typeface.BOLD)
        paint.color = COLOR_TEXT_SLATE
        paint.textSize = 22f
        val clippedLabel = ellipsizeText(label, paint, rect.width() - 108f)
        canvas.drawText(clippedLabel, textX, rect.top + 86f, paint)
    }

    private fun drawEventOverlay(
        canvas: Canvas,
        snapshot: TvDisplaySnapshot,
        event: TvCastEvent,
        strings: HorizonStrings
    ) {
        val w = DESIGN_WIDTH
        val h = DESIGN_HEIGHT

        val (c1, c2, c3) = when (event.type) {
            "ACCEPTED" -> Triple(COLOR_ACCEPTED_DARK, COLOR_ACCEPTED_MID, COLOR_ACCEPTED_LIGHT)
            "ALREADY_CHECKED_IN" -> Triple(COLOR_WARNING_DARK, COLOR_WARNING_MID, COLOR_WARNING_LIGHT)
            else -> Triple(COLOR_ERROR_DARK, COLOR_ERROR_MID, COLOR_ERROR_LIGHT)
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(c1, c2, c3),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Bright radial aura in center matching ResultSunbeamBackdrop
        val auraRadius = max(w, h) * 0.58f
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.52f, h * 0.50f, auraRadius,
                intArrayOf(
                    Color.argb(235, 255, 255, 255),
                    Color.argb(180, 255, 255, 255),
                    Color.argb(28, 255, 255, 255),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.45f, 0.80f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w * 0.52f, h * 0.50f, auraRadius, auraPaint)

        // Diagonal glossy rays
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(30, 255, 255, 255)
            style = Paint.Style.FILL
        }
        for (i in 0..3) {
            val ray = Path().apply {
                moveTo(w * (0.08f + i * 0.22f), 0f)
                lineTo(w * (0.16f + i * 0.22f), 0f)
                lineTo(w * (0.04f + i * 0.22f), h)
                lineTo(w * (-0.04f + i * 0.22f), h)
                close()
            }
            canvas.drawPath(ray, rayPaint)
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cx = w / 2f
        val isRtl = strings.languageCode.equals("AR", ignoreCase = true)

        when (event.type) {
            "ACCEPTED" -> {
                // Top glossy green checkmark badge matching phone AcceptedResultView
                val badgeY = h * 0.17f
                drawBadgeCircle(canvas, cx, badgeY, 80f, Color.rgb(74, 222, 128), COLOR_ACCEPTED_DARK)
                drawCheckGlyph(canvas, cx, badgeY, 76f, Color.WHITE)

                val avatarRadius = 144f
                val cardW = 840f
                val gap = 64f
                val totalW = avatarRadius * 2f + gap + cardW
                val groupLeft = cx - totalW / 2f
                val contentCy = h * 0.59f

                val avatarCx = if (isRtl) groupLeft + cardW + gap + avatarRadius else groupLeft + avatarRadius
                val rightColLeft = if (isRtl) groupLeft else groupLeft + avatarRadius * 2f + gap
                val rightColCx = rightColLeft + cardW / 2f

                drawStudentAvatarCircle(
                    canvas = canvas,
                    cx = avatarCx,
                    cy = contentCy,
                    radius = avatarRadius,
                    studentUid = event.studentUid,
                    photoUri = event.profilePhotoUri,
                    isGirl = event.gender == "F",
                    baseColorInt = COLOR_ACCEPTED_MID,
                    borderColor = COLOR_ACCEPTED_MID
                )

                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
                paint.color = COLOR_ACCEPTED_DARK
                paint.textSize = 68f
                canvas.drawText(
                    ellipsizeText(strings.checkInAcceptedTitle, paint, cardW),
                    rightColCx,
                    contentCy - 148f,
                    paint
                )

                val cardH = if (snapshot.tvShowClass && event.className.isNotBlank()) 172f else 124f
                val cardTop = contentCy - 102f
                val cardRect = RectF(rightColLeft, cardTop, rightColLeft + cardW, cardTop + cardH)
                paint.color = Color.argb(35, 0, 0, 0)
                canvas.drawRoundRect(RectF(rightColLeft, cardTop + 6f, rightColLeft + cardW, cardTop + cardH + 6f), 34f, 34f, paint)
                paint.color = Color.argb(235, 255, 255, 255)
                canvas.drawRoundRect(cardRect, 34f, 34f, paint)

                paint.color = COLOR_TEXT_NAVY
                paint.textSize = 54f
                canvas.drawText(
                    ellipsizeText(event.displayName, paint, cardW - 64f),
                    rightColCx,
                    cardRect.top + 78f,
                    paint
                )
                if (snapshot.tvShowClass && event.className.isNotBlank()) {
                    paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.NORMAL)
                    paint.color = COLOR_TEXT_SLATE
                    paint.textSize = 36f
                    canvas.drawText(event.className, rightColCx, cardRect.top + 136f, paint)
                }

                val presentLabel = if (event.gender == "F") strings.presentFemaleToday else strings.presentMaleToday
                paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
                paint.textSize = 36f
                val pillTextW = paint.measureText(presentLabel)
                val pillW = (pillTextW + 136f).coerceAtMost(cardW)
                val pillTop = cardRect.bottom + 34f
                val pillRect = RectF(rightColCx - pillW / 2f, pillTop, rightColCx + pillW / 2f, pillTop + 76f)
                paint.color = COLOR_ACCEPTED_MID
                canvas.drawRoundRect(pillRect, 38f, 38f, paint)

                // White mini circle checkmark + label inside green pill
                val miniChkX = if (isRtl) pillRect.right - 46f else pillRect.left + 46f
                val miniChkY = pillRect.centerY()
                paint.color = Color.WHITE
                canvas.drawCircle(miniChkX, miniChkY, 20f, paint)
                drawCheckGlyph(canvas, miniChkX, miniChkY, 24f, COLOR_ACCEPTED_DARK)

                paint.color = Color.WHITE
                canvas.drawText(
                    ellipsizeText(presentLabel, paint, pillW - 110f),
                    rightColCx + if (isRtl) -16f else 16f,
                    pillRect.centerY() + 12f,
                    paint
                )
            }

            "ALREADY_CHECKED_IN" -> {
                val badgeY = h * 0.17f
                val badgeR = 82f
                drawBadgeCircle(canvas, cx, badgeY, badgeR, Color.WHITE, Color.rgb(255, 247, 237))
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 7f
                paint.color = COLOR_WARNING_MID
                canvas.drawCircle(cx, badgeY, badgeR, paint)
                paint.style = Paint.Style.FILL
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.DEFAULT
                paint.color = Color.BLACK
                paint.textSize = 90f
                canvas.drawText("😝", cx, badgeY + 32f, paint)

                val avatarRadius = 144f
                val cardW = 840f
                val gap = 64f
                val totalW = avatarRadius * 2f + gap + cardW
                val groupLeft = cx - totalW / 2f
                val contentCy = h * 0.59f

                val avatarCx = if (isRtl) groupLeft + cardW + gap + avatarRadius else groupLeft + avatarRadius
                val rightColLeft = if (isRtl) groupLeft else groupLeft + avatarRadius * 2f + gap
                val rightColCx = rightColLeft + cardW / 2f

                drawStudentAvatarCircle(
                    canvas = canvas,
                    cx = avatarCx,
                    cy = contentCy,
                    radius = avatarRadius,
                    studentUid = event.studentUid,
                    photoUri = event.profilePhotoUri,
                    isGirl = event.gender == "F",
                    baseColorInt = COLOR_WARNING_MID,
                    borderColor = COLOR_WARNING_MID
                )

                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
                paint.color = COLOR_WARNING_DARK
                paint.textSize = 68f
                canvas.drawText(
                    ellipsizeText(strings.alreadyCheckedInTitle, paint, cardW),
                    rightColCx,
                    contentCy - 148f,
                    paint
                )

                val cardH = 166f
                val cardTop = contentCy - 102f
                val cardRect = RectF(rightColLeft, cardTop, rightColLeft + cardW, cardTop + cardH)
                paint.color = Color.argb(35, 0, 0, 0)
                canvas.drawRoundRect(RectF(rightColLeft, cardTop + 6f, rightColLeft + cardW, cardTop + cardH + 6f), 34f, 34f, paint)
                paint.color = Color.argb(235, 255, 255, 255)
                canvas.drawRoundRect(cardRect, 34f, 34f, paint)

                paint.color = COLOR_TEXT_NAVY
                paint.textSize = 48f
                val displayLine = when {
                    event.displayName.isBlank() -> strings.alreadyCheckedInTitle
                    snapshot.tvShowClass && event.className.isNotBlank() -> "${event.displayName} (${event.className})"
                    else -> event.displayName
                }
                canvas.drawText(ellipsizeText(displayLine, paint, cardW - 56f), rightColCx, cardRect.top + 74f, paint)

                paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.NORMAL)
                paint.color = COLOR_TEXT_SLATE
                paint.textSize = 34f
                canvas.drawText(
                    ellipsizeText(strings.thanksForPassing, paint, cardW - 56f),
                    rightColCx,
                    cardRect.top + 130f,
                    paint
                )

                val timeLabel = if (event.timeFormatted.isNotBlank()) {
                    String.format(strings.checkInRecordedAtFmt, event.timeFormatted)
                } else {
                    strings.tvOverlayAlready
                }
                paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
                paint.textSize = 34f
                val pillW = (paint.measureText(timeLabel) + 96f).coerceAtMost(cardW)
                val pillTop = cardRect.bottom + 34f
                val pillRect = RectF(rightColCx - pillW / 2f, pillTop, rightColCx + pillW / 2f, pillTop + 74f)
                paint.color = Color.rgb(255, 237, 213)
                canvas.drawRoundRect(pillRect, 37f, 37f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                paint.color = Color.argb(95, 249, 115, 22)
                canvas.drawRoundRect(pillRect, 37f, 37f, paint)
                paint.style = Paint.Style.FILL
                paint.color = COLOR_TEXT_NAVY
                canvas.drawText(
                    ellipsizeText(timeLabel, paint, pillW - 48f),
                    rightColCx,
                    pillRect.centerY() + 12f,
                    paint
                )
            }

            else -> {
                val badgeY = h * 0.17f
                val badgeR = 82f
                drawBadgeCircle(canvas, cx, badgeY, badgeR, Color.WHITE, Color.rgb(254, 242, 242))
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 7f
                paint.color = COLOR_ERROR_MID
                canvas.drawCircle(cx, badgeY, badgeR, paint)
                paint.style = Paint.Style.FILL
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.DEFAULT
                paint.color = Color.BLACK
                paint.textSize = 90f
                canvas.drawText("😔", cx, badgeY + 32f, paint)

                val boxSize = 264f
                val cardW = 840f
                val gap = 64f
                val totalW = boxSize + gap + cardW
                val groupLeft = cx - totalW / 2f
                val contentCy = h * 0.59f

                val boxLeft = if (isRtl) groupLeft + cardW + gap else groupLeft
                val rightColLeft = if (isRtl) groupLeft else groupLeft + boxSize + gap
                val rightColCx = rightColLeft + cardW / 2f

                val boxRect = RectF(boxLeft, contentCy - boxSize / 2f, boxLeft + boxSize, contentCy + boxSize / 2f)
                paint.color = Color.argb(170, 255, 255, 255)
                canvas.drawRoundRect(boxRect, 36f, 36f, paint)

                // Blue corner brackets & neutral silhouette matching phone UnknownSilhouetteFrame
                val pad = 26f
                val l = boxRect.left + pad
                val t = boxRect.top + pad
                val r = boxRect.right - pad
                val b = boxRect.bottom - pad
                val arm = (boxSize - 2f * pad) * 0.24f
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 9f
                paint.strokeCap = Paint.Cap.ROUND
                paint.color = Color.rgb(234, 88, 12)
                canvas.drawLine(l, t + arm, l, t, paint)
                canvas.drawLine(l, t, l + arm, t, paint)
                canvas.drawLine(r - arm, t, r, t, paint)
                canvas.drawLine(r, t, r, t + arm, paint)
                canvas.drawLine(l, b - arm, l, b, paint)
                canvas.drawLine(l, b, l + arm, b, paint)
                canvas.drawLine(r - arm, b, r, b, paint)
                canvas.drawLine(r, b, r, b - arm, paint)

                paint.style = Paint.Style.FILL
                paint.color = COLOR_TEXT_SLATE
                canvas.drawCircle(boxRect.centerX(), boxRect.centerY() - 28f, 44f, paint)
                canvas.drawArc(
                    RectF(boxRect.centerX() - 78f, boxRect.centerY() + 26f, boxRect.centerX() + 78f, boxRect.centerY() + 148f),
                    180f, 180f, true, paint
                )

                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
                paint.color = COLOR_ERROR_DARK
                paint.textSize = 68f
                canvas.drawText(
                    ellipsizeText(strings.unknownStudentTitle, paint, cardW),
                    rightColCx,
                    contentCy - 122f,
                    paint
                )

                val cardRect = RectF(rightColLeft, contentCy - 72f, rightColLeft + cardW, contentCy + 56f)
                paint.color = Color.argb(235, 255, 255, 255)
                canvas.drawRoundRect(cardRect, 32f, 32f, paint)

                paint.color = COLOR_TEXT_NAVY
                paint.textSize = 38f
                canvas.drawText(
                    ellipsizeText(strings.contactSupervisorMessage, paint, cardW - 56f),
                    rightColCx,
                    cardRect.centerY() + 14f,
                    paint
                )

                paint.textSize = 36f
                val pillW = (paint.measureText(strings.tvOverlayVerificationRequired) + 96f).coerceAtMost(cardW)
                val pillTop = cardRect.bottom + 34f
                val pillRect = RectF(rightColCx - pillW / 2f, pillTop, rightColCx + pillW / 2f, pillTop + 74f)
                paint.color = COLOR_ERROR_DARK
                canvas.drawRoundRect(pillRect, 37f, 37f, paint)
                paint.color = Color.WHITE
                canvas.drawText(
                    ellipsizeText(strings.tvOverlayVerificationRequired, paint, pillW - 48f),
                    rightColCx,
                    pillRect.centerY() + 12f,
                    paint
                )
            }
        }
    }

    private fun drawCampusBackdrop(canvas: Canvas, w: Float, h: Float) {
        val bg = StudentPhotoMemoryCache.getCampusBackdropBitmap(TV_WIDTH, TV_HEIGHT) ?: getScaledCampusBackdrop()
        if (bg != null && !bg.isRecycled) {
            canvas.drawBitmap(bg, null, RectF(0f, 0f, w, h), liveBitmapPaint)
        } else {
            val fallbackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(Color.rgb(184, 59, 10), Color.rgb(210, 74, 16), Color.rgb(234, 88, 12)),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w, h, fallbackPaint)
        }

        val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(
                    Color.argb(110, 154, 52, 18),
                    Color.argb(45, 154, 52, 18),
                    Color.argb(90, 154, 52, 18)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, scrimPaint)
    }

    private fun getScaledCampusBackdrop(): Bitmap? {
        cachedBackdrop?.let { if (!it.isRecycled) return it }
        val ctx = context ?: return null
        return synchronized(this) {
            cachedBackdrop?.let { if (!it.isRecycled) return@synchronized it }
            runCatching {
                val raw = BitmapFactory.decodeResource(ctx.resources, R.drawable.img_ecole_accueil_1796324527153)
                    ?: return@runCatching null
                val scaled = Bitmap.createBitmap(TV_WIDTH, TV_HEIGHT, Bitmap.Config.ARGB_8888)
                val c = Canvas(scaled)
                val scale = max(TV_WIDTH.toFloat() / raw.width, TV_HEIGHT.toFloat() / raw.height)
                val dx = (TV_WIDTH - raw.width * scale) / 2f
                val dy = (TV_HEIGHT - raw.height * scale) / 2f
                val matrix = Matrix().apply {
                    setScale(scale, scale)
                    postTranslate(dx, dy)
                }
                c.drawBitmap(raw, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
                raw.recycle()
                cachedBackdrop = scaled
                scaled
            }.getOrNull()
        }
    }

    private fun drawStudentAvatarCircle(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        studentUid: String?,
        photoUri: String?,
        isGirl: Boolean,
        baseColorInt: Int,
        borderColor: Int
    ) {
        val loadedPhoto = StudentPhotoMemoryCache.getBitmap(studentUid, photoUri)
            ?: decodeStudentPhoto(photoUri)
        if (loadedPhoto != null && !loadedPhoto.isRecycled) {
            canvas.save()
            val clipPath = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            val scale = max((radius * 2f) / loadedPhoto.width, (radius * 2f) / loadedPhoto.height)
            val dx = cx - (loadedPhoto.width * scale) / 2f
            val dy = cy - (loadedPhoto.height * scale) / 2f
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(dx, dy)
            }
            canvas.drawBitmap(loadedPhoto, matrix, liveBitmapPaint)
            canvas.restore()
        } else {
            // Privacy-preserving vector avatar matching StudentAvatar.kt
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.color = Color.rgb(241, 245, 249)
            canvas.drawCircle(cx, cy, radius, p)

            val w = radius * 2f
            val left = cx - radius
            val top = cy - radius
            canvas.save()
            val clipPath = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
            canvas.clipPath(clipPath)

            if (isGirl) {
                p.color = Color.rgb(62, 39, 35)
                canvas.drawOval(RectF(left + w * 0.20f, top + w * 0.14f, left + w * 0.80f, top + w * 0.70f), p)
            }
            p.color = baseColorInt
            canvas.drawArc(RectF(left + w * 0.12f, top + w * 0.64f, left + w * 0.88f, top + w * 1.30f), 180f, 180f, true, p)
            p.color = Color.rgb(243, 198, 165)
            canvas.drawCircle(cx, top + w * 0.43f, w * 0.21f, p)
            p.color = Color.rgb(59, 35, 30)
            canvas.drawArc(RectF(left + w * 0.27f, top + w * 0.17f, left + w * 0.73f, top + w * 0.45f), 185f, 170f, true, p)
            p.color = Color.rgb(30, 41, 59)
            canvas.drawCircle(left + w * 0.41f, top + w * 0.43f, w * 0.028f, p)
            canvas.drawCircle(left + w * 0.59f, top + w * 0.43f, w * 0.028f, p)
            canvas.restore()
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = borderColor
        }
        canvas.drawCircle(cx, cy, radius, borderPaint)
    }

    private fun decodeStudentPhoto(photoUri: String?): Bitmap? {
        val ctx = context ?: return null
        if (photoUri.isNullOrBlank()) return null
        synchronized(studentPhotoCache) {
            studentPhotoCache.get(photoUri)?.takeIf { !it.isRecycled }?.let { return it }
        }
        val decoded = runCatching {
            val parsed = Uri.parse(photoUri)
            val stream = if (parsed.scheme.isNullOrBlank()) {
                java.io.File(photoUri).takeIf { it.exists() }?.inputStream()
            } else {
                ctx.contentResolver.openInputStream(parsed)
            }
            stream?.use {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
        if (decoded != null) {
            synchronized(studentPhotoCache) {
                studentPhotoCache.put(photoUri, decoded)
            }
        }
        return decoded
    }

    private fun drawTodayMealCard(
        canvas: Canvas,
        rect: RectF,
        snapshot: TvDisplaySnapshot,
        strings: HorizonStrings,
        isRtl: Boolean
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(46, 30, 12, 4)
        canvas.drawRoundRect(
            RectF(rect.left, rect.top + 8f, rect.right, rect.bottom + 8f),
            34f,
            34f,
            paint
        )
        paint.color = Color.argb(222, 67, 20, 7)
        canvas.drawRoundRect(rect, 34f, 34f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.argb(120, 251, 191, 36)
        canvas.drawRoundRect(rect, 34f, 34f, paint)

        val pad = 28f
        val dishRadius = 76f
        val dishCx = if (isRtl) rect.right - pad - dishRadius else rect.left + pad + dishRadius
        val dishCy = rect.centerY()

        val dishBitmap = decodeMealBitmap(
            photoUri = snapshot.todayMealMainPhotoUri,
            drawableRes = dishDrawableRes(snapshot.todayMealStyleKey)
        )
        drawCircularMealBitmap(
            canvas = canvas,
            cx = dishCx,
            cy = dishCy,
            radius = dishRadius,
            bitmap = dishBitmap,
            borderColor = COLOR_GOLD_ACCENT,
            fallbackFill = COLOR_PRIMARY_VIOLET
        )

        val textMaxW = rect.width() - pad * 2f - dishRadius * 2f - 28f
        val textX = if (isRtl) dishCx - dishRadius - 26f else dishCx + dishRadius + 26f

        paint.style = Paint.Style.FILL
        paint.textAlign = if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
        paint.color = COLOR_GOLD_ACCENT
        paint.textSize = 24f
        val dayName = dayFullLabel(snapshot.todayMealDayIndex, strings)
        canvas.drawText(
            ellipsizeText("${strings.tvTodayMenuHeader} • $dayName", paint, textMaxW),
            textX,
            rect.top + 48f,
            paint
        )

        paint.color = Color.WHITE
        paint.textSize = 36f
        canvas.drawText(
            ellipsizeText(snapshot.todayMealMainDish, paint, textMaxW),
            textX,
            rect.top + 102f,
            paint
        )

        if (snapshot.todayMealSideDish.isNotBlank()) {
            val sideRadius = 22f
            val sideCy = rect.top + 144f
            val sideCx = if (isRtl) textX - sideRadius else textX + sideRadius
            val sideRes = sideDrawableRes(snapshot.todayMealSideDish)
            val sideBitmap = decodeMealBitmap(
                photoUri = snapshot.todayMealSidePhotoUri,
                drawableRes = sideRes
            )
            drawCircularMealBitmap(
                canvas = canvas,
                cx = sideCx,
                cy = sideCy,
                radius = sideRadius,
                bitmap = sideBitmap,
                borderColor = COLOR_ACCEPTED_MID,
                fallbackFill = COLOR_ACCEPTED_MID
            )

            val sideTextX = if (isRtl) sideCx - sideRadius - 12f else sideCx + sideRadius + 12f
            paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.NORMAL)
            paint.color = Color.argb(235, 167, 243, 208)
            paint.textSize = 25f
            canvas.drawText(
                ellipsizeText(snapshot.todayMealSideDish, paint, textMaxW - sideRadius * 2f - 16f),
                sideTextX,
                sideCy + 9f,
                paint
            )
        }

        if (snapshot.todayMealDessert.isNotBlank()) {
            val dessertRadius = 26f
            val dessertCy = rect.top + 206f
            val dessertCx = if (isRtl) textX - dessertRadius else textX + dessertRadius
            val dessertRes = dessertDrawableRes(snapshot.todayMealDessert)
            val dessertBitmap = decodeMealBitmap(
                photoUri = snapshot.todayMealDessertPhotoUri,
                drawableRes = dessertRes
            )
            drawCircularMealBitmap(
                canvas = canvas,
                cx = dessertCx,
                cy = dessertCy,
                radius = dessertRadius,
                bitmap = dessertBitmap,
                borderColor = COLOR_WARNING_MID,
                fallbackFill = COLOR_WARNING_MID
            )

            val dessertTextX = if (isRtl) dessertCx - dessertRadius - 14f else dessertCx + dessertRadius + 14f
            paint.typeface = Typeface.create(fontForLanguage(strings.languageCode), Typeface.BOLD)
            paint.color = Color.argb(245, 254, 215, 170)
            paint.textSize = 25f
            canvas.drawText(
                ellipsizeText(snapshot.todayMealDessert, paint, textMaxW - dessertRadius * 2f - 18f),
                dessertTextX,
                dessertCy + 9f,
                paint
            )
        }
    }

    private fun decodeMealBitmap(photoUri: String?, drawableRes: Int?): Bitmap? {
        if (!photoUri.isNullOrBlank()) {
            decodeStudentPhoto(photoUri)?.let { return it }
        }
        val ctx = context ?: return null
        if (drawableRes == null) return null
        val cacheKey = "res:$drawableRes"
        synchronized(studentPhotoCache) {
            studentPhotoCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return it }
        }
        val decoded = runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            BitmapFactory.decodeResource(ctx.resources, drawableRes, opts)
        }.getOrNull()
        if (decoded != null) {
            synchronized(studentPhotoCache) {
                studentPhotoCache.put(cacheKey, decoded)
            }
        }
        return decoded
    }

    private fun drawCircularMealBitmap(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        bitmap: Bitmap?,
        borderColor: Int,
        fallbackFill: Int
    ) {
        if (bitmap != null && !bitmap.isRecycled) {
            canvas.save()
            val clipPath = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            val scale = max((radius * 2f) / bitmap.width, (radius * 2f) / bitmap.height)
            val dx = cx - (bitmap.width * scale) / 2f
            val dy = cy - (bitmap.height * scale) / 2f
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(dx, dy)
            }
            canvas.drawBitmap(bitmap, matrix, liveBitmapPaint)
            canvas.restore()
        } else {
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.argb(80, Color.red(fallbackFill), Color.green(fallbackFill), Color.blue(fallbackFill))
            }
            canvas.drawCircle(cx, cy, radius, fillPaint)
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = borderColor
        }
        canvas.drawCircle(cx, cy, radius, borderPaint)
    }

    private fun drawBadgeCircle(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        topColor: Int,
        bottomColor: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx, cy - radius, cx, cy + radius,
                intArrayOf(topColor, bottomColor),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, radius, paint)
    }

    private fun drawCheckGlyph(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = size * 0.14f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            this.color = color
        }
        val path = Path().apply {
            moveTo(cx - size * 0.30f, cy + size * 0.02f)
            lineTo(cx - size * 0.06f, cy + size * 0.26f)
            lineTo(cx + size * 0.34f, cy - size * 0.24f)
        }
        canvas.drawPath(path, paint)
    }

    private fun drawSchoolCapGlyph(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            this.color = color
        }
        val capTop = Path().apply {
            moveTo(cx, cy - size * 0.34f)
            lineTo(cx + size * 0.48f, cy - size * 0.08f)
            lineTo(cx, cy + size * 0.16f)
            lineTo(cx - size * 0.48f, cy - size * 0.08f)
            close()
        }
        canvas.drawPath(capTop, paint)
        val capBase = RectF(cx - size * 0.26f, cy + size * 0.08f, cx + size * 0.26f, cy + size * 0.32f)
        canvas.drawRoundRect(capBase, 6f, 6f, paint)
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun fontForLanguage(languageCode: String): Typeface {
        return if (languageCode.equals("AR", ignoreCase = true)) Typeface.SANS_SERIF else jakartaRegular
    }

    companion object {
        const val DESIGN_WIDTH = 1920f
        const val DESIGN_HEIGHT = 1080f
        const val TV_WIDTH = 1280
        const val TV_HEIGHT = 720
        const val LIVE_WIDTH = 960
        const val LIVE_HEIGHT = 540
        private const val TV_JPEG_QUALITY = 80
        private const val LIVE_HUD_HEIGHT = 72f
        private const val LIVE_JPEG_QUALITY = 65
        private const val COLOR_LIVE_BG = 0xFF161311.toInt()

        private const val COLOR_CYAN_FRAME = 0xFFFBBF24.toInt()
        private const val COLOR_GOLD_ACCENT = 0xFFFBBF24.toInt()
        private const val COLOR_PRIMARY_VIOLET = 0xFFEA580C.toInt()
        private const val COLOR_TEXT_NAVY = 0xFF1C1917.toInt()
        private const val COLOR_TEXT_SLATE = 0xFF57534E.toInt()

        private const val COLOR_ACCEPTED_DARK = 0xFF0B8A42.toInt()
        private const val COLOR_ACCEPTED_MID = 0xFF22C55E.toInt()
        private const val COLOR_ACCEPTED_LIGHT = 0xFF86EFAC.toInt()

        private const val COLOR_WARNING_DARK = 0xFFEA580C.toInt()
        private const val COLOR_WARNING_MID = 0xFFF97316.toInt()
        private const val COLOR_WARNING_LIGHT = 0xFFFDBA74.toInt()

        private const val COLOR_ERROR_DARK = 0xFFB91C1C.toInt()
        private const val COLOR_ERROR_MID = 0xFFEF4444.toInt()
        private const val COLOR_ERROR_LIGHT = 0xFFFCA5A5.toInt()
    }
}
