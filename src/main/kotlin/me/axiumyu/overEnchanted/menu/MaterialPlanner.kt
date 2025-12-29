package me.axiumyu.overEnchanted.menu

import me.axiumyu.overEnchanted.OverEnchantedPlugin.Companion.plugin
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import java.util.concurrent.ThreadLocalRandom
import kotlin.math.max

object MaterialPlanner {

    fun buildPlan(ench: Enchantment, level: Int, greenCount: Int): RequirementPlan {

        val anvil = ench.anvilCost // Paper: getAnvilCost()

        val lapisA = anvil * 2
        val lapisB = level + ThreadLocalRandom.current().nextInt(1, 4) // [1,4)
        val lapis = max(lapisA, lapisB)

        val rareList = plugin.config.getStringList("materials.rare")
            .mapNotNull { runCatching { Material.valueOf(it) }.getOrNull() }
            .filter { it.isItem }

        val commonList = plugin.config.getStringList("materials.common")
            .mapNotNull { runCatching { Material.valueOf(it) }.getOrNull() }
            .filter { it.isItem }

        val rareType = if (rareList.isNotEmpty()) rareList.random() else Material.DRAGON_EGG
        val rareQty = ThreadLocalRandom.current().nextInt(1, 4)

        val pickCount = ThreadLocalRandom.current().nextInt(9, 15) // 9..14
        val pickedCommons = commonList.shuffled().take(pickCount)

        val baseMin = 1 + (level / 3)
        val baseMax = anvil * 3 + (level / 3)

        val shift = greenCount * 2
        val commons = pickedCommons.map { mat ->
            val low = (baseMin + shift).coerceAtLeast(1)
            val high = (baseMax + shift).coerceAtLeast(low + 1)
            val qty = ThreadLocalRandom.current().nextInt(low, high + 1) // inclusive
            MaterialRequirement(mat, qty)
        }

        return RequirementPlan(
            lapisBlocks = lapis,
            rare = MaterialRequirement(rareType, rareQty),
            commons = commons
        )
    }
}