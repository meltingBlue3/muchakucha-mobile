package com.muchakucha.app.domain.model

data class Label(
    val id: Int,
    val groupId: Int,
    val name: String,
    val color: String,
    val createdAt: String,
    val updatedAt: String
)

data class LabelWithStats(
    val id: Int,
    val groupId: Int,
    val name: String,
    val color: String,
    val createdAt: String,
    val updatedAt: String,
    val eventCount: Int,
    val taskCount: Int
)

// 预设的标签颜色
object LabelColors {
    val RED = "#EF4444"
    val ORANGE = "#F97316"
    val YELLOW = "#F59E0B"
    val GREEN = "#10B981"
    val CYAN = "#06B6D4"
    val BLUE = "#3B82F6"
    val PURPLE = "#8B5CF6"
    val PINK = "#EC4899"
    
    val PRESET_COLORS = listOf(
        RED, ORANGE, YELLOW, GREEN,
        CYAN, BLUE, PURPLE, PINK
    )
}

