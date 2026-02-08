package com.gravityflip.game

class Obstacle(
    var x: Float,
    var y: Float,
    var width: Float,
    var height: Float
) {
    var passed = false
    
    fun update(delta: Float, speed: Float) {
        x -= speed * delta
    }
}
