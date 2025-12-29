package me.axiumyu.overEnchanted.loot

import me.axiumyu.overEnchanted.items.OEItems
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.world.LootGenerateEvent
import java.util.concurrent.ThreadLocalRandom

/**
 * 容器战利品（箱子/结构等）插入核心。
 */
object LootInsertListener : Listener {

    @EventHandler
    fun onLoot(e: LootGenerateEvent) {
        val chance = LootConfig.chestChance(e.lootTable.key.toString())
        if (chance <= 0.0) return
        if (ThreadLocalRandom.current().nextDouble() >= chance) return

        // 用 setLoot 确保插入生效
        val newLoot = ArrayList(e.loot)
        newLoot.add(OEItems.makeCore())
        e.setLoot(newLoot)
    }
}