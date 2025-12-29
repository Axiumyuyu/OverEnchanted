package me.axiumyu.overEnchanted.loot

import me.axiumyu.overEnchanted.items.OEItems
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDeathEvent
import java.util.concurrent.ThreadLocalRandom

/**
 * 生物被玩家击杀后掉落核心：仅对配置 entities 列表生效。
 */
object CoreMobDropListener : Listener {

    @EventHandler
    fun onDeath(e: EntityDeathEvent) {
        // 仅玩家击杀
        e.entity.killer ?: return

        val chance = LootConfig.mobChance(e.entityType)
        if (chance <= 0.0) return

        if (ThreadLocalRandom.current().nextDouble() >= chance) return
        e.drops.add(OEItems.makeCore())
    }
}