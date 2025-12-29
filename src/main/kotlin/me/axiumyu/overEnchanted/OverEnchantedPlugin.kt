package me.axiumyu.overEnchanted

import me.axiumyu.overEnchanted.items.RuneGrindstoneListener
import me.axiumyu.overEnchanted.items.RuneSmeltListener
import me.axiumyu.overEnchanted.loot.CoreMobDropListener
import me.axiumyu.overEnchanted.loot.LootConfig
import me.axiumyu.overEnchanted.loot.LootInsertListener
import me.axiumyu.overEnchanted.menu.OEMenuListener
import me.axiumyu.overEnchanted.recipes.Recipes
import me.axiumyu.overEnchanted.table.CreateTableListener
import me.axiumyu.overEnchanted.table.OverEnchantedTableBlockListener
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin

class OverEnchantedPlugin : JavaPlugin(), Listener {

    companion object {
        val plugin: OverEnchantedPlugin by lazy { getPlugin(OverEnchantedPlugin::class.java) }
    }

    override fun onEnable() {
        saveDefaultConfig()

        // 配方 + 概率配置
        Recipes.register()
        LootConfig.reload()

        listOf(
            this,
            RuneSmeltListener,
            RuneGrindstoneListener,
            LootInsertListener,
            CoreMobDropListener,
            CreateTableListener,
            OEMenuListener,
            OverEnchantedTableBlockListener
        ).forEach {
            server.pluginManager.registerEvents(it, this)
        }

        logger.info("OverEnchanted enabled")
    }
}