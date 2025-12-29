package me.axiumyu.overEnchanted.items

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.PrepareGrindstoneEvent

/**
 * 允许玩家用磨石移除符文附魔，但保留：符文标识符 + 符文等级。
 */
object RuneGrindstoneListener : Listener {

    @EventHandler
    fun onPrepare(e: PrepareGrindstoneEvent) {
        val inv = e.inventory
        val upper = inv.upperItem
        val lower = inv.lowerItem

        val rune = when {
            OEItems.isType(upper, OEItems.TYPE_RUNE) -> upper
            OEItems.isType(lower, OEItems.TYPE_RUNE) -> lower
            else -> null
        } ?: return

        val lvl = OEItems.runeLevel(rune)
        e.result = OEItems.makePurifiedRune(rune, lvl)
    }
}