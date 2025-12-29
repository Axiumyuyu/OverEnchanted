package me.axiumyu.overEnchanted.table

import me.axiumyu.overEnchanted.items.OEItems
import me.axiumyu.overEnchanted.keys.Keys
import me.axiumyu.overEnchanted.menu.OEMenu
import me.axiumyu.overEnchanted.util.MM
import org.bukkit.Material
import org.bukkit.block.TileState
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.persistence.PersistentDataType

object OverEnchantedTableBlockListener : Listener {

    @EventHandler
    fun onPlace(e: BlockPlaceEvent) {
        val placed = e.blockPlaced
        if (placed.type != Material.ENCHANTING_TABLE) return

        val item = e.itemInHand
        if (!OEItems.isType(item, OEItems.TYPE_TABLE)) return

        val state = placed.state as? TileState ?: return
        val itemPdc = item.itemMeta.persistentDataContainer
        val type = itemPdc.get(Keys.itemType, PersistentDataType.STRING) ?: return

        state.persistentDataContainer.set(Keys.itemType, PersistentDataType.STRING, type)
        state.update(true, false)
    }

    @EventHandler
    fun onRightClick(e: PlayerInteractEvent) {
        if (e.hand != EquipmentSlot.HAND) return
        if (e.action != Action.RIGHT_CLICK_BLOCK) return

        val block = e.clickedBlock ?: return
        if (block.type != Material.ENCHANTING_TABLE) return

        val state = block.state as? TileState ?: return
        val type = state.persistentDataContainer.get(Keys.itemType, PersistentDataType.STRING)
        if (type != OEItems.TYPE_TABLE) return

        val p = e.player
        if (p.location.y >= -64.0) {
            p.sendMessage(MM.c("<red>需要在深层（Y < -64）使用 <aqua>超限附魔台</aqua></red>"))
            return
        }

        e.isCancelled = true
        OEMenu.open(p)
        p.sendMessage(MM.c("<aqua>已打开 <bold>超限附魔台</bold></aqua>"))
    }
}
