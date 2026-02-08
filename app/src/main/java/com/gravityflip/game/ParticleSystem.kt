package com.gravityflip.game

data class Particle(
    var x: Float,
    var y: Float,
    var velocityX: Float,
    var velocityY: Float,
    var color: Int,
    var size: Float,
    var lifetime: Float,
    var alpha: Float = 1f
)

class ParticleSystem {
    
    val particles = mutableListOf<Particle>()
    private val maxParticles = 200
    
    fun spawn(
        x: Float,
        y: Float,
        velocityX: Float,
        velocityY: Float,
        color: Int,
        size: Float,
        lifetime: Float
    ) {
        if (particles.size >= maxParticles) {
            // Remove oldest particle
            particles.removeAt(0)
        }
        
        particles.add(Particle(
            x = x,
            y = y,
            velocityX = velocityX,
            velocityY = velocityY,
            color = color,
            size = size,
            lifetime = lifetime,
            alpha = 1f
        ))
    }
    
    fun update(delta: Float) {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val particle = iterator.next()
            
            // Move
            particle.x += particle.velocityX * delta
            particle.y += particle.velocityY * delta
            
            // Apply drag
            particle.velocityX *= 0.98f
            particle.velocityY *= 0.98f
            
            // Fade out
            particle.lifetime -= delta
            particle.alpha = (particle.lifetime / 0.5f).coerceIn(0f, 1f)
            
            // Shrink
            particle.size *= 0.995f
            
            // Remove dead particles
            if (particle.lifetime <= 0 || particle.size < 0.5f) {
                iterator.remove()
            }
        }
    }
    
    fun clear() {
        particles.clear()
    }
}
