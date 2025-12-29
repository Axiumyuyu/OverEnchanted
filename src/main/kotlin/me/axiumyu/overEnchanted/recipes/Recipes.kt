package me.axiumyu.overEnchanted.recipes

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.BlastingRecipe
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice

object Recipes {

    private val runeKey = NamespacedKey("overenchant", "rune_from_enchanted_book")

    fun register() {
        // 输出只是占位，真正符文在 FurnaceSmeltEvent 里生成并写入附魔
        val placeholder = ItemStack(Material.AMETHYST_SHARD)
        val input = RecipeChoice.MaterialChoice(Material.ENCHANTED_BOOK)

        val recipe = BlastingRecipe(
            runeKey,
            placeholder,
            input,
            0.0f,
            300
        )

        Bukkit.addRecipe(recipe)
    }
}