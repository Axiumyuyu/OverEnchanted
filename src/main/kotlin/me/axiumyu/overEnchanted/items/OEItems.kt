package me.axiumyu.overEnchanted.items

import me.axiumyu.overEnchanted.keys.Keys
import me.axiumyu.overEnchanted.util.EnchantUtil
import me.axiumyu.overEnchanted.util.MM
import me.axiumyu.overEnchanted.util.MM.c
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType

object OEItems {
    const val TYPE_RUNE = "RUNE"
    const val TYPE_CORE = "CORE"
    const val TYPE_TABLE = "TABLE"

    fun isType(stack: ItemStack?, type: String): Boolean {
        if (stack == null || stack.type == Material.AIR) return false
        val meta = stack.itemMeta ?: return false
        val pdc = meta.persistentDataContainer
        return pdc.get(Keys.itemType, PersistentDataType.STRING) == type
    }

    // makeCore(): 在 editMeta 内强制 glint
    fun makeCore(): ItemStack = ItemStack(Material.CHARCOAL).apply {
        editMeta {
            it.setEnchantmentGlintOverride(true)
            it.isUnbreakable = true
            it.customName(c("<gold>超限魔法核心</gold>"))
            it.lore(
                listOf(
                    c("<!i><yellow>超限附魔台的基本消耗材料，<gray>传闻需要在极其特殊的位置才能发挥魔力"),
                    c("<gray>还有传闻其需要借助来自下界之星的神秘力量"),
                    c("<gray>提示：揭开那永远沉眠于地下的，禁忌虚妄圣所的秘密")
                )
            )
            it.persistentDataContainer.set(Keys.itemType, PersistentDataType.STRING, TYPE_CORE)
        }
    }


    // makeRune(): 不再隐藏附魔、不再用 lore 列出附魔；lore 只写等级；仍强制 glint
    fun makeRune(runeLevel: Int, enchants: Map<Enchantment, Int>): ItemStack =
        ItemStack(Material.AMETHYST_SHARD).apply {
            editMeta {
                it.setEnchantmentGlintOverride(true)
                it.isUnbreakable = true
                it.customName(MM.c("<light_purple>魔法符文</light_purple> <gray>(Lv.$runeLevel)</gray>"))

                // 直接原生显示附魔（不隐藏、不用 lore 展示）
                enchants.forEach { (ench, lvl) -> it.addEnchant(ench, lvl, true) }

                it.persistentDataContainer.set(Keys.itemType, PersistentDataType.STRING, TYPE_RUNE)
                it.persistentDataContainer.set(Keys.runeLevel, PersistentDataType.INTEGER, runeLevel)

                it.lore(listOf(
                    c("<gray>符文等级：<white>$runeLevel</white></gray>")
                ))
            }
        }


    // makePurifiedRune(): 不需要区分“净化”文案；lore 只写等级；仍强制 glint
    fun makePurifiedRune(from: ItemStack, runeLevel: Int): ItemStack = from.clone().apply {
        editMeta {
            it.setEnchantmentGlintOverride(true)
            it.isUnbreakable = true

            // 清空附魔（但保留 glint：依赖 glint override）
            it.enchants.keys.toList().forEach { ench -> it.removeEnchant(ench) }

            it.customName(c("<light_purple>魔法符文</light_purple> <gray>(Lv.$runeLevel)</gray>"))
            it.persistentDataContainer.set(Keys.itemType, PersistentDataType.STRING, TYPE_RUNE)
            it.persistentDataContainer.set(Keys.runeLevel, PersistentDataType.INTEGER, runeLevel)

            it.lore(listOf(
                c("<gray>符文等级：<white>$runeLevel</white></gray>")
            ))
        }
    }


    // makeOverEnchantedTable(): 强制 glint
    fun makeOverEnchantedTable(): ItemStack = ItemStack(Material.ENCHANTING_TABLE).apply {
        editMeta {
            it.setEnchantmentGlintOverride(true)
            it.customName(c("<aqua>超限附魔台</aqua>"))
            it.isUnbreakable = true
            it.lore(
                listOf(
                    c("<gray>放置后右键打开超限附魔界面</gray>"),
                    c("<gray>需要：<light_purple>魔法符文</light_purple> + <gold>超限魔法核心</gold> + <yellow>材料</yellow></gray>"),
                    Component.empty(),
                    c("<gray>- ${EnchantUtil.randomAlphabet()} -</gray>")
                )
            )
            it.persistentDataContainer.set(Keys.itemType, PersistentDataType.STRING, TYPE_TABLE)
        }
    }


    fun runeLevel(stack: ItemStack?): Int {
        if (!isType(stack, TYPE_RUNE)) return 0
        val meta = stack!!.itemMeta
        return meta.persistentDataContainer.get(Keys.runeLevel, PersistentDataType.INTEGER) ?: 0
    }

}