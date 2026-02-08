package com.gravityflip.game

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.abs
import kotlin.math.sin

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {
    
    private var gameThread: Thread? = null
    private var isPlaying = false
    private var isPaused = false
    
    private lateinit var canvas: Canvas
    private val paint = Paint()
    private val textPaint = Paint()
    
    private val gameEngine = GameEngine(context)
    private val soundManager = SoundManager(context)
    private val scoreManager = ScoreManager(context)
    
    // Screen dimensions
    private var screenWidth = 0
    private var screenHeight = 0
    
    // Colors
    private val bgColor = Color.parseColor("#1a1a2e")
    private val floorColor = Color.parseColor("#16213e")
    private val playerColor = Color.parseColor("#00ff88")
    private val obstacleColor = Color.parseColor("#ff4757")
    private val uiColor = Color.parseColor("#ffffff")
    private val accentColor = Color.parseColor("#ffd93d")
    
    // Animation
    private var animTime = 0f
    private var screenShake = 0f
    private var flashAlpha = 0f
    
    init {
        holder.addCallback(this)
        
        textPaint.apply {
            color = uiColor
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        
        paint.isAntiAlias = true
    }
    
    override fun surfaceCreated(holder: SurfaceHolder) {
        screenWidth = width
        screenHeight = height
        gameEngine.init(screenWidth, screenHeight)
        resume()
    }
    
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        screenWidth = width
        screenHeight = height
        gameEngine.init(screenWidth, screenHeight)
    }
    
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        pause()
    }
    
    fun resume() {
        isPlaying = true
        gameThread = Thread(this)
        gameThread?.start()
    }
    
    fun pause() {
        isPlaying = false
        try {
            gameThread?.join()
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
    }
    
    override fun run() {
        var lastTime = System.nanoTime()
        val targetFPS = 60
        val targetTime = 1000000000L / targetFPS
        
        while (isPlaying) {
            val now = System.nanoTime()
            val delta = (now - lastTime) / 1000000000f
            lastTime = now
            
            if (!isPaused) {
                update(delta)
            }
            draw()
            
            val elapsed = System.nanoTime() - now
            val sleepTime = (targetTime - elapsed) / 1000000
            if (sleepTime > 0) {
                try {
                    Thread.sleep(sleepTime)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    private fun update(delta: Float) {
        animTime += delta
        
        // Decay screen effects
        screenShake *= 0.9f
        flashAlpha *= 0.85f
        
        val events = gameEngine.update(delta)
        
        // Handle game events
        events.forEach { event ->
            when (event) {
                GameEvent.FLIP -> {
                    soundManager.playFlip()
                    screenShake = 5f
                }
                GameEvent.SCORE -> {
                    soundManager.playScore()
                    flashAlpha = 0.3f
                }
                GameEvent.NEAR_MISS -> {
                    soundManager.playNearMiss()
                    screenShake = 8f
                }
                GameEvent.DEATH -> {
                    soundManager.playDeath()
                    screenShake = 20f
                    flashAlpha = 0.8f
                    scoreManager.submitScore(gameEngine.score)
                }
            }
        }
    }
    
    private fun draw() {
        if (holder.surface.isValid) {
            canvas = holder.lockCanvas()
            
            // Apply screen shake
            canvas.save()
            if (screenShake > 0.5f) {
                val shakeX = (Math.random() * screenShake - screenShake / 2).toFloat()
                val shakeY = (Math.random() * screenShake - screenShake / 2).toFloat()
                canvas.translate(shakeX, shakeY)
            }
            
            // Background with subtle gradient
            drawBackground()
            
            // Floor and ceiling
            drawBounds()
            
            // Obstacles
            drawObstacles()
            
            // Player
            drawPlayer()
            
            // Particles
            drawParticles()
            
            // Flash effect
            if (flashAlpha > 0.01f) {
                paint.color = Color.argb((flashAlpha * 255).toInt(), 255, 255, 255)
                canvas.drawRect(0f, 0f, screenWidth.toFloat(), screenHeight.toFloat(), paint)
            }
            
            canvas.restore()
            
            // UI (not affected by shake)
            drawUI()
            
            holder.unlockCanvasAndPost(canvas)
        }
    }
    
    private fun drawBackground() {
        canvas.drawColor(bgColor)
        
        // Animated background lines
        paint.color = Color.argb(30, 255, 255, 255)
        paint.strokeWidth = 2f
        val lineSpacing = 50f
        val offset = (animTime * 100) % lineSpacing
        
        var x = -offset
        while (x < screenWidth + lineSpacing) {
            canvas.drawLine(x, 0f, x + screenHeight * 0.3f, screenHeight.toFloat(), paint)
            x += lineSpacing
        }
    }
    
    private fun drawBounds() {
        val boundHeight = gameEngine.boundarySize
        
        // Floor with glow
        paint.shader = LinearGradient(
            0f, screenHeight - boundHeight,
            0f, screenHeight.toFloat(),
            intArrayOf(Color.parseColor("#16213e"), Color.parseColor("#0f0f23")),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, screenHeight - boundHeight, screenWidth.toFloat(), screenHeight.toFloat(), paint)
        
        // Floor top edge glow
        paint.shader = null
        paint.color = Color.argb(100, 0, 255, 136)
        paint.strokeWidth = 3f
        canvas.drawLine(0f, screenHeight - boundHeight, screenWidth.toFloat(), screenHeight - boundHeight, paint)
        
        // Ceiling
        paint.shader = LinearGradient(
            0f, 0f,
            0f, boundHeight,
            intArrayOf(Color.parseColor("#0f0f23"), Color.parseColor("#16213e")),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, screenWidth.toFloat(), boundHeight, paint)
        
        // Ceiling bottom edge glow
        paint.shader = null
        paint.color = Color.argb(100, 0, 255, 136)
        canvas.drawLine(0f, boundHeight, screenWidth.toFloat(), boundHeight, paint)
    }
    
    private fun drawObstacles() {
        gameEngine.obstacles.forEach { obstacle ->
            // Shadow
            paint.color = Color.argb(50, 0, 0, 0)
            canvas.drawRoundRect(
                obstacle.x + 5, obstacle.y + 5,
                obstacle.x + obstacle.width + 5, obstacle.y + obstacle.height + 5,
                8f, 8f, paint
            )
            
            // Main obstacle with gradient
            val obstacleGradient = LinearGradient(
                obstacle.x, obstacle.y,
                obstacle.x + obstacle.width, obstacle.y + obstacle.height,
                intArrayOf(Color.parseColor("#ff4757"), Color.parseColor("#ff6b81")),
                null, Shader.TileMode.CLAMP
            )
            paint.shader = obstacleGradient
            canvas.drawRoundRect(
                obstacle.x, obstacle.y,
                obstacle.x + obstacle.width, obstacle.y + obstacle.height,
                8f, 8f, paint
            )
            
            // Highlight
            paint.shader = null
            paint.color = Color.argb(80, 255, 255, 255)
            canvas.drawRoundRect(
                obstacle.x + 4, obstacle.y + 4,
                obstacle.x + obstacle.width - 4, obstacle.y + 8,
                4f, 4f, paint
            )
        }
    }
    
    private fun drawPlayer() {
        val player = gameEngine.player
        
        // Trail effect
        paint.shader = null
        for (i in player.trail.indices) {
            val alpha = (255 * (i + 1) / player.trail.size * 0.3f).toInt()
            paint.color = Color.argb(alpha, 0, 255, 136)
            val pos = player.trail[i]
            val trailSize = player.size * (0.3f + 0.7f * (i + 1) / player.trail.size)
            canvas.drawCircle(pos.first, pos.second, trailSize / 2, paint)
        }
        
        // Glow effect
        paint.color = Color.argb(60, 0, 255, 136)
        canvas.drawCircle(player.x, player.y, player.size * 1.5f, paint)
        
        paint.color = Color.argb(100, 0, 255, 136)
        canvas.drawCircle(player.x, player.y, player.size * 1.2f, paint)
        
        // Player body - pulsing effect
        val pulse = 1f + sin(animTime * 8) * 0.05f
        val gradient = RadialGradient(
            player.x, player.y, player.size * pulse,
            intArrayOf(Color.parseColor("#00ff88"), Color.parseColor("#00cc6a")),
            null, Shader.TileMode.CLAMP
        )
        paint.shader = gradient
        canvas.drawCircle(player.x, player.y, player.size * pulse, paint)
        
        // Inner highlight
        paint.shader = null
        paint.color = Color.argb(180, 255, 255, 255)
        canvas.drawCircle(player.x - player.size * 0.25f, player.y - player.size * 0.25f, player.size * 0.3f, paint)
        
        // Eyes (directional based on gravity)
        paint.color = Color.parseColor("#1a1a2e")
        val eyeOffset = if (player.gravityFlipped) -player.size * 0.2f else player.size * 0.2f
        canvas.drawCircle(player.x - player.size * 0.25f, player.y + eyeOffset, player.size * 0.15f, paint)
        canvas.drawCircle(player.x + player.size * 0.25f, player.y + eyeOffset, player.size * 0.15f, paint)
    }
    
    private fun drawParticles() {
        paint.shader = null
        gameEngine.particleSystem.particles.forEach { particle ->
            paint.color = Color.argb(
                (particle.alpha * 255).toInt(),
                Color.red(particle.color),
                Color.green(particle.color),
                Color.blue(particle.color)
            )
            canvas.drawCircle(particle.x, particle.y, particle.size, paint)
        }
    }
    
    private fun drawUI() {
        when (gameEngine.state) {
            GameState.READY -> {
                // Title
                textPaint.textSize = screenWidth * 0.12f
                textPaint.color = accentColor
                canvas.drawText("GRAVITY", screenWidth / 2f, screenHeight * 0.35f, textPaint)
                textPaint.color = playerColor
                canvas.drawText("FLIP", screenWidth / 2f, screenHeight * 0.35f + textPaint.textSize, textPaint)
                
                // Tap instruction (pulsing)
                val alpha = ((sin(animTime * 4) + 1) / 2 * 155 + 100).toInt()
                textPaint.textSize = screenWidth * 0.05f
                textPaint.color = Color.argb(alpha, 255, 255, 255)
                canvas.drawText("TAP TO START", screenWidth / 2f, screenHeight * 0.65f, textPaint)
                
                // High score
                val highScore = scoreManager.getHighScore()
                if (highScore > 0) {
                    textPaint.textSize = screenWidth * 0.04f
                    textPaint.color = Color.argb(150, 255, 255, 255)
                    canvas.drawText("HIGH SCORE: $highScore", screenWidth / 2f, screenHeight * 0.75f, textPaint)
                }
                
                // Instructions
                textPaint.textSize = screenWidth * 0.035f
                textPaint.color = Color.argb(100, 255, 255, 255)
                canvas.drawText("TAP TO FLIP GRAVITY", screenWidth / 2f, screenHeight * 0.85f, textPaint)
                canvas.drawText("DODGE THE OBSTACLES", screenWidth / 2f, screenHeight * 0.89f, textPaint)
            }
            
            GameState.PLAYING -> {
                // Current score (top left with style)
                textPaint.textSize = screenWidth * 0.08f
                textPaint.color = uiColor
                textPaint.textAlign = Paint.Align.LEFT
                
                // Score shadow
                textPaint.color = Color.argb(100, 0, 0, 0)
                canvas.drawText("${gameEngine.score}", 52f, gameEngine.boundarySize + 70f, textPaint)
                
                textPaint.color = uiColor
                canvas.drawText("${gameEngine.score}", 50f, gameEngine.boundarySize + 68f, textPaint)
                
                textPaint.textAlign = Paint.Align.CENTER
                
                // Speed indicator
                textPaint.textSize = screenWidth * 0.025f
                textPaint.color = Color.argb(150, 255, 215, 61)
                val speedLevel = ((gameEngine.gameSpeed - 1f) * 10).toInt()
                if (speedLevel > 0) {
                    textPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText("SPEED +$speedLevel", screenWidth - 30f, gameEngine.boundarySize + 50f, textPaint)
                    textPaint.textAlign = Paint.Align.CENTER
                }
            }
            
            GameState.GAME_OVER -> {
                // Darken background
                paint.color = Color.argb(150, 0, 0, 0)
                canvas.drawRect(0f, 0f, screenWidth.toFloat(), screenHeight.toFloat(), paint)
                
                // Game over text
                textPaint.textSize = screenWidth * 0.1f
                textPaint.color = obstacleColor
                canvas.drawText("GAME OVER", screenWidth / 2f, screenHeight * 0.35f, textPaint)
                
                // Final score
                textPaint.textSize = screenWidth * 0.15f
                textPaint.color = accentColor
                canvas.drawText("${gameEngine.score}", screenWidth / 2f, screenHeight * 0.5f, textPaint)
                
                textPaint.textSize = screenWidth * 0.04f
                textPaint.color = Color.argb(150, 255, 255, 255)
                canvas.drawText("SCORE", screenWidth / 2f, screenHeight * 0.54f, textPaint)
                
                // High score
                val highScore = scoreManager.getHighScore()
                textPaint.textSize = screenWidth * 0.05f
                if (gameEngine.score >= highScore && gameEngine.score > 0) {
                    textPaint.color = accentColor
                    canvas.drawText("★ NEW HIGH SCORE! ★", screenWidth / 2f, screenHeight * 0.65f, textPaint)
                } else {
                    textPaint.color = Color.argb(200, 255, 255, 255)
                    canvas.drawText("HIGH SCORE: $highScore", screenWidth / 2f, screenHeight * 0.65f, textPaint)
                }
                
                // Retry instruction
                val alpha = ((sin(animTime * 4) + 1) / 2 * 155 + 100).toInt()
                textPaint.textSize = screenWidth * 0.045f
                textPaint.color = Color.argb(alpha, 255, 255, 255)
                canvas.drawText("TAP TO RETRY", screenWidth / 2f, screenHeight * 0.8f, textPaint)
            }
        }
    }
    
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                gameEngine.onTap()
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
