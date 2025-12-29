package me.axiumyu.overEnchanted.items

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.FurnaceSmeltEvent
import org.bukkit.inventory.meta.EnchantmentStorageMeta

/**
 * 原版无法直接高炉熔炼附魔书。
 * 我们在 onEnable 注册了 BlastingRecipe 后，才会触发该事件。
 */
object RuneSmeltListener : Listener {

    @EventHandler
    fun onSmelt(e: FurnaceSmeltEvent) {
        if (e.block.type != Material.BLAST_FURNACE) return

        val src = e.source
        if (src.type != Material.ENCHANTED_BOOK) return

        val meta = src.itemMeta as? EnchantmentStorageMeta ?: return
        val enchants = meta.storedEnchants.toMap()
        if (enchants.isEmpty()) return

        val runeLevel = enchants.size.coerceAtMost(3)
        e.result = OEItems.makeRune(runeLevel, enchants)
    }
}