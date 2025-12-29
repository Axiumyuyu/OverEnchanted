package me.axiumyu.overEnchanted.menu

import me.axiumyu.overEnchanted.OverEnchantedPlugin
import me.axiumyu.overEnchanted.items.OEItems
import me.axiumyu.overEnchanted.util.MM
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.inventory.Inventory

object OEMenuListener : Listener {

    private val plugin = OverEnchantedPlugin.plugin

    private fun getView(inv: Inventory): OEMenuView? {
        val holder = inv.holder as? OEMenuHolder ?: return null
        return holder.view
    }

    @EventHandler
    fun onClick(e: InventoryClickEvent) {
        val top = e.view.topInventory
        val view = getView(top) ?: return

        val player = e.whoClicked as? Player ?: return

        // 防止 shift-click 从玩家背包塞进 GUI 绕过校验
        if (e.clickedInventory != top) {
            if (e.isShiftClick) e.isCancelled = true
            return
        }

        val slot = e.slot

        if (slot == OESlots.R) {
            e.isCancelled = true
            if (e.click == ClickType.LEFT) view.nextEnchant(player)
            return
        }

        if (slot == OESlots.O) {
            e.isCancelled = true
            view.perform(player)
            return
        }

        if (slot in setOf(OESlots.A, OESlots.B, OESlots.C, OESlots.I, OESlots.S)) {
            e.isCancelled = true
            return
        }

        val current = top.getItem(slot)
        if (current != null && current.type == Material.BLACK_STAINED_GLASS_PANE) {
            e.isCancelled = true
            return
        }

        val allowed = slot == OESlots.ITEM || slot == OESlots.CORE || slot in OESlots.RUNES || slot in OESlots.MATERIALS
        if (!allowed) {
            e.isCancelled = true
            return
        }

        // ITEM 槽位：禁止附魔书
        if (slot == OESlots.ITEM) {
            val cursor = e.cursor
            val placing = cursor.type != Material.AIR
            if (placing && cursor.type == Material.ENCHANTED_BOOK) {
                e.isCancelled = true
                player.sendMessage(MM.c("<red>此槽位不可放入附魔书</red>"))
                return
            }
        }

        // 符文槽：仅允许符文
        if (slot in OESlots.RUNES) {
            val cursor = e.cursor
            val placing = cursor.type != Material.AIR
            if (placing && !OEItems.isType(cursor, OEItems.TYPE_RUNE)) {
                e.isCancelled = true
                player.sendMessage(MM.c("<red>这里只能放：<light_purple>魔法符文</light_purple></red>"))
                return
            }
        }

        // 核心槽：仅允许核心
        if (slot == OESlots.CORE) {
            val cursor = e.cursor
            val placing = cursor.type != Material.AIR
            if (placing && !OEItems.isType(cursor, OEItems.TYPE_CORE)) {
                e.isCancelled = true
                player.sendMessage(MM.c("<red>这里只能放：<gold>超限魔法核心</gold></red>"))
                return
            }
        }

        plugin.server.scheduler.runTask(plugin, Runnable { view.refreshAll(player) })
    }

    @EventHandler
    fun onDrag(e: InventoryDragEvent) {
        val top = e.view.topInventory
        val view = getView(top) ?: return
        val player = e.whoClicked as? Player ?: return

        if (e.rawSlots.any { it < top.size }) {
            plugin.server.scheduler.runTask(plugin, Runnable { view.refreshAll(player) })
        }
    }

    @EventHandler
    fun onClose(e: InventoryCloseEvent) {
        val top = e.inventory
        val view = getView(top) ?: return
        val player = e.player as? Player ?: return

        // 关键：关闭时返还所有投入物品（不让消失）
        view.refundAllInputs(player)
    }
}