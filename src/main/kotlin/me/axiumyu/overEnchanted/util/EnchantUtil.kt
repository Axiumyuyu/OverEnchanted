package me.axiumyu.overEnchanted.util

import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import kotlin.random.Random

object EnchantUtil {

    @JvmStatic
    fun getAllEnchants(stack: ItemStack?): Map<Enchantment, Int> {
        if (stack == null || stack.type == Material.AIR) return emptyMap()
        val meta = stack.itemMeta ?: return emptyMap()
        return if (meta is EnchantmentStorageMeta) meta.storedEnchants.toMap() else meta.enchants.toMap()
    }

    @JvmStatic
    fun setEnchant(stack: ItemStack, ench: Enchantment, level: Int) {
        stack.editMeta { meta ->
            if (meta is EnchantmentStorageMeta) {
                meta.addStoredEnchant(ench, level, true)
            } else {
                meta.addEnchant(ench, level, true)
            }
        }
    }

    @JvmStatic
    fun isConflictWithExisting(targetEnchants: Map<Enchantment, Int>, selected: Enchantment): Boolean {
        return targetEnchants.keys.any { it != selected && (it.conflictsWith(selected) || selected.conflictsWith(it)) }
    }

    @JvmStatic
    fun isWrongItemType(target: ItemStack, selected: Enchantment): Boolean {
        return !selected.canEnchantItem(target)
    }

    @JvmField
    val standardGalacticAlphabet = mapOf(
        'A' to 'ᔑ', 'B' to 'ʖ', 'C' to 'ᓵ', 'D' to '↸', 'E' to 'ᒷ',
        'F' to '⎓', 'G' to '⊣', 'H' to '⍑', 'I' to '╎', 'J' to '⋮',
        'K' to 'ꖌ', 'L' to 'ꖎ', 'M' to 'ᒲ', 'N' to 'リ', 'O' to "𝙹",
        'P' to "!¡", 'Q' to 'ᑑ', 'R' to '∷', 'S' to 'ᓭ', 'T' to 'ℸ',
        'U' to '⚍', 'V' to '⍊', 'W' to '∴', 'X' to "̇/", 'Y' to "||",
        'Z' to '⨅'
    )

    @JvmStatic
    fun randomAlphabet(
        minLength: Int = 8,
        maxLength: Int = 16
    ): String {
        // 验证参数
//        require(minLength in 1..20) { "最小长度必须在1-20之间" }
//        require(maxLength in minLength..20) { "最大长度必须大于等于最小长度且不超过20" }

        // 生成随机长度
        val length = Random.nextInt(minLength, maxLength + 1)

        // 生成随机字符串
        return buildString {
            repeat(length) {
                // 随机选择一个英文字母
                val randomChar = ('A'..'Z').random()
                // 转换为标准银河字母并追加
                append(standardGalacticAlphabet[randomChar])
            }
        }
    }
}