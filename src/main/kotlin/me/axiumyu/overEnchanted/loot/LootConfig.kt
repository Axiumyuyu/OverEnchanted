package me.axiumyu.overEnchanted.loot

import me.axiumyu.overEnchanted.OverEnchantedPlugin
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.entity.EntityType

/**
 * 读取你给的新格式：
 *
 * default: 0.1
 * entities:
 *   EVOKER: 0.75
 * loottable-ratelist:
 *   'minecraft:chest/ancient_city': 0.6
 */
object LootConfig {

    private var defaultChestChance: Double = 0.0
    private var loottableChance: Map<String, Double> = emptyMap()
    private var entityChance: Map<EntityType, Double> = emptyMap()

    fun reload() {
        val cfg = OverEnchantedPlugin.plugin.config

        defaultChestChance = cfg.getDouble("default", 0.1).coerceIn(0.0, 1.0)

        loottableChance = readDoubleMap(cfg.getConfigurationSection("loottable-ratelist"))
            .mapValues { (_, v) -> v.coerceIn(0.0, 1.0) }

        entityChance = readDoubleMap(cfg.getConfigurationSection("entities"))
            .mapNotNull { (k, v) ->
                val type = runCatching { EntityType.valueOf(k.uppercase()) }.getOrNull() ?: return@mapNotNull null
                type to v.coerceIn(0.0, 1.0)
            }
            .toMap()
    }

    /**
     * 容器战利品：若 ratelist 有匹配 key 则用覆盖值，否则用 default。
     * key 直接用 NamespacedKey 的 toString()（如 minecraft:chests/ancient_city）。
     */
    fun chestChance(tableKeyString: String?): Double {
        if (tableKeyString == null) return defaultChestChance
        return loottableChance[tableKeyString] ?: defaultChestChance
    }

    /** 生物掉落：不在列表内则返回 0.0（代表不掉）。 */
    fun mobChance(type: EntityType): Double = entityChance[type] ?: 0.0

    private fun readDoubleMap(sec: ConfigurationSection?): Map<String, Double> {
        if (sec == null) return emptyMap()
        val out = HashMap<String, Double>()
        for (k in sec.getKeys(false)) {
            // YAML 里你写的是 number，这里统一按 double 读
            out[k] = sec.getDouble(k)
        }
        return out
    }
}