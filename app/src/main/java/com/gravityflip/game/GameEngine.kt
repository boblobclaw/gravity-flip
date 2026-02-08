package com.gravityflip.game

import android.content.Context
import android.graphics.Color
import kotlin.math.abs
import kotlin.random.Random

enum class GameState {
    READY,
    PLAYING,
    GAME_OVER
}

enum class GameEvent {
    FLIP,
    SCORE,
    NEAR_MISS,
    DEATH
}

class GameEngine(private val context: Context) {
    
    var state = GameState.READY
        private set
    
    var score = 0
        private set
    
    var gameSpeed = 1f
        private set
    
    lateinit var player: Player
        private set
    
    val obstacles = mutableListOf<Obstacle>()
    val particleSystem = ParticleSystem()
    
    private var screenWidth = 0
    private var screenHeight = 0
    var boundarySize = 0f
        private set
    
    private var obstacleSpawnTimer = 0f
    private var obstacleSpawnInterval = 1.5f
    private var lastScoreObstacle: Obstacle? = null
    
    // Difficulty progression
    private var difficultyTimer = 0f
    private val difficultyInterval = 5f // Increase difficulty every 5 seconds
    
    // Near miss detection
    private val nearMissThreshold = 30f
    private var nearMissTriggered = false
    
    fun init(width: Int, height: Int) {
        screenWidth = width
        screenHeight = height
        boundarySize = height * 0.1f
        
        player = Player(
            x = width * 0.2f,
            y = height / 2f,
            size = width * 0.04f,
            gravity = height * 2f,
            maxVelocity = height * 1.5f
        )
        
        reset()
    }
    
    private fun reset() {
        obstacles.clear()
        particleSystem.clear()
        score = 0
        gameSpeed = 1f
        obstacleSpawnTimer = 0f
        obstacleSpawnInterval = 1.5f
        difficultyTimer = 0f
        nearMissTriggered = false
        lastScoreObstacle = null
        
        player.reset(screenHeight / 2f)
    }
    
    fun onTap() {
        when (state) {
            GameState.READY -> {
                state = GameState.PLAYING
            }
            GameState.PLAYING -> {
                player.flip()
            }
            GameState.GAME_OVER -> {
                reset()
                state = GameState.READY
            }
        }
    }
    
    fun update(delta: Float): List<GameEvent> {
        val events = mutableListOf<GameEvent>()
        
        if (state != GameState.PLAYING) {
            // Still update particles in menu
            particleSystem.update(delta)
            
            // Idle animation particles
            if (state == GameState.READY && Random.nextFloat() < 0.02f) {
                spawnIdleParticles()
            }
            return events
        }
        
        // Update difficulty
        difficultyTimer += delta
        if (difficultyTimer >= difficultyInterval) {
            difficultyTimer = 0f
            increaseDifficulty()
        }
        
        // Check if flip happened this frame
        val wasFlipped = player.gravityFlipped
        
        // Update player
        player.update(delta, boundarySize, screenHeight - boundarySize)
        
        // Emit flip event
        if (player.gravityFlipped != wasFlipped) {
            events.add(GameEvent.FLIP)
            spawnFlipParticles()
        }
        
        // Spawn obstacles
        obstacleSpawnTimer += delta
        if (obstacleSpawnTimer >= obstacleSpawnInterval / gameSpeed) {
            obstacleSpawnTimer = 0f
            spawnObstacle()
        }
        
        // Update obstacles
        val baseSpeed = screenWidth * 0.4f
        obstacles.forEach { obstacle ->
            obstacle.update(delta, baseSpeed * gameSpeed)
        }
        
        // Remove off-screen obstacles
        obstacles.removeAll { it.x + it.width < 0 }
        
        // Update particles
        particleSystem.update(delta)
        
        // Collision detection
        nearMissTriggered = false
        obstacles.forEach { obstacle ->
            // Check collision
            if (checkCollision(player, obstacle)) {
                events.add(GameEvent.DEATH)
                spawnDeathParticles()
                state = GameState.GAME_OVER
                return events
            }
            
            // Check near miss
            if (checkNearMiss(player, obstacle) && !nearMissTriggered) {
                nearMissTriggered = true
                events.add(GameEvent.NEAR_MISS)
            }
            
            // Check score
            if (obstacle !== lastScoreObstacle && 
                player.x > obstacle.x + obstacle.width / 2 &&
                player.x < obstacle.x + obstacle.width / 2 + baseSpeed * gameSpeed * delta * 2) {
                lastScoreObstacle = obstacle
                score++
                events.add(GameEvent.SCORE)
                spawnScoreParticles()
            }
        }
        
        return events
    }
    
    private fun spawnObstacle() {
        val minWidth = screenWidth * 0.08f
        val maxWidth = screenWidth * 0.15f
        val minHeight = screenHeight * 0.15f
        val maxHeight = screenHeight * 0.35f
        
        val width = Random.nextFloat() * (maxWidth - minWidth) + minWidth
        val height = Random.nextFloat() * (maxHeight - minHeight) + minHeight
        
        // Decide if obstacle comes from top or bottom (or both for harder difficulty)
        val playableHeight = screenHeight - boundarySize * 2
        val gapSize = playableHeight * (0.45f - gameSpeed * 0.02f).coerceAtLeast(0.3f)
        
        when {
            gameSpeed < 1.3f -> {
                // Single obstacle (top or bottom)
                val fromTop = Random.nextBoolean()
                if (fromTop) {
                    obstacles.add(Obstacle(
                        x = screenWidth.toFloat(),
                        y = boundarySize,
                        width = width,
                        height = height
                    ))
                } else {
                    obstacles.add(Obstacle(
                        x = screenWidth.toFloat(),
                        y = screenHeight - boundarySize - height,
                        width = width,
                        height = height
                    ))
                }
            }
            else -> {
                // Gap obstacles (top AND bottom with gap)
                val gapCenter = Random.nextFloat() * (playableHeight - gapSize) + boundarySize + gapSize / 2
                
                val topHeight = gapCenter - gapSize / 2 - boundarySize
                val bottomHeight = screenHeight - boundarySize - (gapCenter + gapSize / 2)
                
                if (topHeight > 20) {
                    obstacles.add(Obstacle(
                        x = screenWidth.toFloat(),
                        y = boundarySize,
                        width = width,
                        height = topHeight
                    ))
                }
                if (bottomHeight > 20) {
                    obstacles.add(Obstacle(
                        x = screenWidth.toFloat(),
                        y = gapCenter + gapSize / 2,
                        width = width,
                        height = bottomHeight
                    ))
                }
            }
        }
    }
    
    private fun increaseDifficulty() {
        gameSpeed = (gameSpeed + 0.05f).coerceAtMost(2.5f)
        obstacleSpawnInterval = (obstacleSpawnInterval - 0.05f).coerceAtLeast(0.6f)
    }
    
    private fun checkCollision(player: Player, obstacle: Obstacle): Boolean {
        val playerLeft = player.x - player.size
        val playerRight = player.x + player.size
        val playerTop = player.y - player.size
        val playerBottom = player.y + player.size
        
        val obstacleRight = obstacle.x + obstacle.width
        val obstacleBottom = obstacle.y + obstacle.height
        
        return playerRight > obstacle.x && 
               playerLeft < obstacleRight &&
               playerBottom > obstacle.y && 
               playerTop < obstacleBottom
    }
    
    private fun checkNearMiss(player: Player, obstacle: Obstacle): Boolean {
        val expandedLeft = obstacle.x - nearMissThreshold
        val expandedRight = obstacle.x + obstacle.width + nearMissThreshold
        val expandedTop = obstacle.y - nearMissThreshold
        val expandedBottom = obstacle.y + obstacle.height + nearMissThreshold
        
        val inExpandedZone = player.x > expandedLeft && 
                            player.x < expandedRight &&
                            player.y > expandedTop && 
                            player.y < expandedBottom
        
        return inExpandedZone && !checkCollision(player, obstacle)
    }
    
    private fun spawnFlipParticles() {
        val color = Color.parseColor("#00ff88")
        for (i in 0..15) {
            particleSystem.spawn(
                player.x, player.y,
                Random.nextFloat() * 400 - 200,
                Random.nextFloat() * 400 - 200,
                color,
                Random.nextFloat() * 6 + 4,
                Random.nextFloat() * 0.3f + 0.2f
            )
        }
    }
    
    private fun spawnDeathParticles() {
        val colors = listOf(
            Color.parseColor("#ff4757"),
            Color.parseColor("#ff6b81"),
            Color.parseColor("#ffd93d"),
            Color.parseColor("#ffffff")
        )
        for (i in 0..40) {
            particleSystem.spawn(
                player.x, player.y,
                Random.nextFloat() * 800 - 400,
                Random.nextFloat() * 800 - 400,
                colors.random(),
                Random.nextFloat() * 10 + 5,
                Random.nextFloat() * 0.5f + 0.3f
            )
        }
    }
    
    private fun spawnScoreParticles() {
        val color = Color.parseColor("#ffd93d")
        for (i in 0..8) {
            particleSystem.spawn(
                player.x + player.size * 2, player.y,
                Random.nextFloat() * 200 + 50,
                Random.nextFloat() * 200 - 100,
                color,
                Random.nextFloat() * 5 + 3,
                Random.nextFloat() * 0.2f + 0.15f
            )
        }
    }
    
    private fun spawnIdleParticles() {
        val x = Random.nextFloat() * screenWidth
        val y = Random.nextFloat() * (screenHeight - boundarySize * 2) + boundarySize
        particleSystem.spawn(
            x, y,
            Random.nextFloat() * 50 - 25,
            Random.nextFloat() * 50 - 25,
            Color.argb(100, 255, 255, 255),
            Random.nextFloat() * 3 + 1,
            Random.nextFloat() * 1f + 0.5f
        )
    }
}
