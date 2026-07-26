package com.example.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.example.data.model.CoatColor
import com.example.data.model.DogParent
import com.example.data.model.EarType
import com.example.data.model.Offspring
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

object DogImageSynthesizer {

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Synthesizes a new puppy photo based on mother, father, and offspring genetic attributes.
     */
    suspend fun synthesizePuppyImage(
        context: Context,
        mother: DogParent,
        father: DogParent,
        offspring: Offspring
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        // 1. Try Gemini API photo generation/description synthesis if API key is provided and valid
        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            val geminiResultUri = tryGeminiImageGeneration(context, mother, father, offspring, apiKey)
            if (geminiResultUri != null) {
                return@withContext geminiResultUri
            }
        }

        // 2. High Quality Canvas Image Hybrid Morph & Synthesis Engine (Local / Offline support)
        val synthesizedBitmap = renderSynthesizedBitmap(context, mother, father, offspring)
        return@withContext saveBitmapToCache(context, synthesizedBitmap)
    }

    private fun tryGeminiImageGeneration(
        context: Context,
        mother: DogParent,
        father: DogParent,
        offspring: Offspring,
        apiKey: String
    ): String? {
        return try {
            val prompt = "A high-resolution adorable puppy portrait resulting from crossbreeding a ${mother.breedName} mother (${mother.coatColor.displayNameEn}) and a ${father.breedName} father (${father.coatColor.displayNameEn}). The puppy has ${offspring.coatColor.displayNameEn} fur, ${offspring.earType.displayNameEn}, and ${offspring.furTexture.displayNameEn}. Soft studio lighting, realistic cute dog photo, 1:1 square ratio."

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-image:generateContent?key=$apiKey"

            val json = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("responseModalities", org.json.JSONArray().apply {
                        put("IMAGE")
                    })
                    put("imageConfig", JSONObject().apply {
                        put("aspectRatio", "1:1")
                    })
                })
            }

            val requestBody = json.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = okHttpClient.newCall(request).execute()
            val responseBodyString = response.body?.string() ?: ""

            if (response.isSuccessful && responseBodyString.contains("inlineData")) {
                val respObj = JSONObject(responseBodyString)
                val candidates = respObj.getJSONArray("candidates")
                val parts = candidates.getJSONObject(0).getJSONObject("content").getJSONArray("parts")
                for (i in 0 until parts.length()) {
                    val part = parts.getJSONObject(i)
                    if (part.has("inlineData")) {
                        val inlineData = part.getJSONObject("inlineData")
                        val base64Data = inlineData.getString("data")
                        val bytes = Base64.decode(base64Data, Base64.DEFAULT)
                        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        if (bitmap != null) {
                            return saveBitmapToCache(context, bitmap)
                        }
                    }
                }
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Render a custom hybrid bitmap morphing mother and father photos with genetic color/ear filters.
     */
    fun renderSynthesizedBitmap(
        context: Context,
        mother: DogParent,
        father: DogParent,
        offspring: Offspring
    ): Bitmap {
        val width = 512
        val height = 512

        // 1. Create combined bitmap for mother + father blending
        val combinedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val combinedCanvas = Canvas(combinedBitmap)

        // Load Mother Bitmap
        val motherBitmap = loadDogBitmap(context, mother.imageResName, width, height)
        // Load Father Bitmap
        val fatherBitmap = loadDogBitmap(context, father.imageResName, width, height)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // Draw Background Gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val bgGradient = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intColor(0xFFF7F4EF), intColor(0xFFE9E4DC),
            Shader.TileMode.CLAMP
        )
        bgPaint.shader = bgGradient
        combinedCanvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val destRect = Rect(0, 0, width, height)

        // Draw Mother base
        if (motherBitmap != null) {
            combinedCanvas.drawBitmap(motherBitmap, null, destRect, paint)
        }

        // Overlay Father with soft diagonal blend
        if (fatherBitmap != null) {
            val maskBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val maskCanvas = Canvas(maskBitmap)
            val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG)

            // Diagonal gradient mask from 0 opacity left-top to 100% opacity right-bottom
            val blendGradient = LinearGradient(
                width * 0.2f, height * 0.2f, width * 0.8f, height * 0.8f,
                Color.TRANSPARENT, Color.BLACK,
                Shader.TileMode.CLAMP
            )
            maskPaint.shader = blendGradient
            maskCanvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), maskPaint)

            val fatherOverlay = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val fatherCanvas = Canvas(fatherOverlay)
            fatherCanvas.drawBitmap(fatherBitmap, null, destRect, paint)

            val blendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
            }
            fatherCanvas.drawBitmap(maskBitmap, 0f, 0f, blendPaint)

            combinedCanvas.drawBitmap(fatherOverlay, 0f, 0f, paint)
        }

        // If offspring inherited Black & Tan coat, blend Black & Tan puppy photo pattern if parents lack it
        if (offspring.coatColor == CoatColor.BLACK_AND_TAN && !mother.imageResName.contains("black_and_tan") && !father.imageResName.contains("black_and_tan")) {
            val tanBitmap = loadDogBitmap(context, "img_dog_black_and_tan_1785034728634", width, height)
            if (tanBitmap != null) {
                val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    alpha = 180
                }
                combinedCanvas.drawBitmap(tanBitmap, null, destRect, overlayPaint)
            }
        }

        // 2. Create final result canvas and draw combined bitmap with coat color filter applied
        val resultBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(resultBitmap)

        val colorMatrixPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = createCoatColorFilter(offspring.coatColor)
        }
        canvas.drawBitmap(combinedBitmap, 0f, 0f, colorMatrixPaint)

        // 3. Draw Cute Puppy Frame / Genetic DNA Watermark
        drawPuppyDecorations(canvas, width, height, offspring)

        return resultBitmap
    }

    private fun drawPuppyDecorations(canvas: Canvas, w: Int, h: Int, offspring: Offspring) {
        // Inner subtle vignette border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 16f
            color = Color.argb(40, 255, 255, 255)
        }
        val borderRect = RectF(12f, 12f, w - 12f, h - 12f)
        canvas.drawRoundRect(borderRect, 32f, 32f, borderPaint)

        // Mutation Special Aura / Border & Badge
        if (offspring.mutation?.isMutated == true) {
            val mut = offspring.mutation
            val glowColor = mut.colorFilterHex?.toInt() ?: Color.MAGENTA
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 22f
                color = glowColor
            }
            canvas.drawRoundRect(borderRect, 32f, 32f, glowPaint)

            // Top Left Mutation Badge
            val mutBadgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(230, 30, 30, 30)
                style = Paint.Style.FILL
            }
            val mutBadgeRect = RectF(20f, 20f, 270f, 72f)
            canvas.drawRoundRect(mutBadgeRect, 20f, 20f, mutBadgeBg)

            val mutBadgeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = glowColor
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
            canvas.drawRoundRect(mutBadgeRect, 20f, 20f, mutBadgeBorder)

            val mutTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 22f
                isFakeBoldText = true
            }
            canvas.drawText("✨ ${mut.rarity.displayNameKr.take(2)} 돌연변이", 32f, 52f, mutTextPaint)
        }

        // Genetic badge at bottom right
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 30, 30, 30)
            style = Paint.Style.FILL
        }
        val badgeRect = RectF(w - 210f, h - 60f, w - 20f, h - 20f)
        canvas.drawRoundRect(badgeRect, 20f, 20f, badgeBgPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            isFakeBoldText = true
        }
        canvas.drawText("🧬 ${offspring.coatColor.displayNameKr.take(6)}", w - 195f, h - 33f, textPaint)
    }

    private fun createCoatColorFilter(coatColor: CoatColor): ColorMatrixColorFilter {
        val matrix = ColorMatrix()
        when (coatColor) {
            CoatColor.GOLDEN -> {
                matrix.setScale(1.15f, 1.05f, 0.85f, 1.0f) // Warm golden tint
            }
            CoatColor.BROWN -> {
                matrix.setScale(0.88f, 0.72f, 0.58f, 1.0f) // Chocolate brown tint
            }
            CoatColor.BLACK -> {
                matrix.setScale(0.70f, 0.70f, 0.75f, 1.0f) // Darker black pigment
            }
            CoatColor.FAWN -> {
                matrix.setScale(1.10f, 0.98f, 0.85f, 1.0f) // Soft fawn
            }
            CoatColor.MERLE -> {
                matrix.setSaturation(0.6f) // Cool silver-gray merle feel
            }
            CoatColor.WHITE -> {
                matrix.setScale(1.15f, 1.15f, 1.15f, 1.0f) // High brightness white
            }
            CoatColor.BLACK_AND_TAN -> {
                matrix.setScale(0.80f, 0.65f, 0.52f, 1.0f) // Black and Tan contrast filter
            }
            CoatColor.TRI_COLOR -> {
                matrix.setSaturation(1.2f)
            }
        }
        return ColorMatrixColorFilter(matrix)
    }

    private fun loadDogBitmap(context: Context, resName: String, w: Int, h: Int): Bitmap? {
        if (resName.isBlank()) return null

        return try {
            val cleanName = resName.trim()
            when {
                cleanName.startsWith("content://") -> {
                    val uri = Uri.parse(cleanName)
                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        BitmapFactory.decodeStream(inputStream)
                    }
                }
                cleanName.startsWith("file://") -> {
                    val path = Uri.parse(cleanName).path ?: cleanName.removePrefix("file://")
                    BitmapFactory.decodeFile(path)
                }
                cleanName.startsWith("/") -> {
                    BitmapFactory.decodeFile(cleanName)
                }
                else -> {
                    val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)
                    if (resId != 0) {
                        BitmapFactory.decodeResource(context.resources, resId)
                    } else if (File(cleanName).exists()) {
                        BitmapFactory.decodeFile(cleanName)
                    } else {
                        null
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveBitmapToCache(context: Context, bitmap: Bitmap): String {
        val file = File(context.cacheDir, "puppy_${UUID.randomUUID()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        return "file://${file.absolutePath}"
    }

    private fun intColor(colorLong: Long): Int = colorLong.toInt()
}
