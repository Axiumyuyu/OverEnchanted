package me.axiumyu.overEnchanted.table

import me.axiumyu.overEnchanted.items.OEItems
import me.axiumyu.overEnchanted.util.MM
import org.bukkit.Material
import org.bukkit.block.Beacon
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot

object CreateTableListener : Listener {

    @EventHandler
    fun onRightClickBeacon(e: PlayerInteractEvent) {
        if (e.hand != EquipmentSlot.HAND) return
        if (e.action != Action.RIGHT_CLICK_BLOCK) return
        val clicked = e.clickedBlock ?: return
        if (clicked.type != Material.BEACON) return

        val player = e.player
        if (!player.isSneaking) return

        val inHand = player.inventory.itemInMainHand
        if (inHand.type != Material.ENCHANTING_TABLE) return

        val state = clicked.state as? Beacon ?: return
        if (state.primaryEffect == null || state.tier < 4) {
            player.sendMessage(MM.c("<red>需要：激活的满级信标（tier >= 4）</red>"))
            return
        }

        inHand.amount = (inHand.amount - 1).coerceAtLeast(0)
        player.inventory.setItemInMainHand(if (inHand.amount <= 0) null else inHand)

        player.inventory.addItem(OEItems.makeOverEnchantedTable())
        player.sendMessage(MM.c("<aqua>你获得了：<bold>超限附魔台</bold></aqua>"))
        e.isCancelled = true
    }
}