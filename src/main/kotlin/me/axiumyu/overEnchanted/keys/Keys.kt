package me.axiumyu.overEnchanted.keys

import org.bukkit.NamespacedKey

object Keys {
    // 命名空间固定为 "overenchant"（不依赖插件实例）
    val runeLevel = NamespacedKey("overenchant", "rune_level")
    val itemType = NamespacedKey("overenchant", "item_type") // "RUNE" | "CORE" | "TABLE"
}