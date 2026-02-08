package com.gravityflip.game

class Player(
    var x: Float,
    var y: Float,
    var size: Float,
    private val gravity: Float,
    private val maxVelocity: Float
) {
    var velocityY = 0f
        private set
    
    var gravityFlipped = false
        private set
    
    // Trail for visual effect
    val trail = mutableListOf<Pair<Float, Float>>()
    private val maxTrailLength = 10
    
    private var initialY = y
    
    fun reset(centerY: Float) {
        y = centerY
        initialY = centerY
        velocityY = 0f
        gravityFlipped = false
        trail.clear()
    }
    
    fun flip() {
        gravityFlipped = !gravityFlipped
        // Give a little boost when flipping
        velocityY = if (gravityFlipped) -maxVelocity * 0.4f else maxVelocity * 0.4f
    }
    
    fun update(delta: Float, minY: Float, maxY: Float) {
        // Update trail
        trail.add(0, Pair(x, y))
        while (trail.size > maxTrailLength) {
            trail.removeAt(trail.size - 1)
        }
        
        // Apply gravity
        val currentGravity = if (gravityFlipped) -gravity else gravity
        velocityY += currentGravity * delta
        
        // Clamp velocity
        velocityY = velocityY.coerceIn(-maxVelocity, maxVelocity)
        
        // Move
        y += velocityY * delta
        
        // Bounce off boundaries with dampening
        if (y - size < minY) {
            y = minY + size
            velocityY = -velocityY * 0.3f
        }
        if (y + size > maxY) {
            y = maxY - size
            velocityY = -velocityY * 0.3f
        }
    }
}
