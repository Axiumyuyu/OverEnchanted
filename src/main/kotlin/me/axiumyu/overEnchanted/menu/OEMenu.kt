package me.axiumyu.overEnchanted.menu

import me.axiumyu.overEnchanted.OverEnchantedPlugin
import me.axiumyu.overEnchanted.OverEnchantedPlugin.Companion.plugin
import me.axiumyu.overEnchanted.items.OEItems
import me.axiumyu.overEnchanted.util.EnchantUtil
import me.axiumyu.overEnchanted.util.MM
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack
import java.util.UUID

private const val LAYOUT = """
###ABC###
#_#___#_#
#R##I##S#
_________
_________
####O####
"""

object OESlots {
    const val A = 3
    const val B = 4
    const val C = 5
    const val R = 19
    const val I = 22
    const val S = 25
    const val O = 49

    const val ITEM = 10
    val RUNES = intArrayOf(12, 13, 14)
    const val CORE = 16
    val MATERIALS = (27..44).toList().toIntArray()
}

enum class EnchantSource { ITEM, RUNE_1, RUNE_2, RUNE_3 }

data class EnchantEntry(
    val enchant: Enchantment,
    val level: Int,
    val source: EnchantSource
)

data class MaterialRequirement(
    val type: Material,
    val amount: Int
)

data class RequirementPlan(
    val lapisBlocks: Int,
    val rare: MaterialRequirement,
    val commons: List<MaterialRequirement>
)

class OEMenuHolder(var view: OEMenuView?) : InventoryHolder {
    override fun getInventory(): Inventory = view!!.inv
}

open class OEMenuView(
    val viewer: UUID,
    val inv: Inventory,
) {

    var selectedIndex: Int = 0
        private set

    private var cachedEntries: List<EnchantEntry> = emptyList()
    private var cachedPlanKey: String? = null
    private var cachedPlan: RequirementPlan? = null

    /**
     * 关闭界面时返还玩家放入的所有物品。
     * - 能进背包就进背包
     * - 背包满了就掉落在脚下
     */
    fun refundAllInputs(player: Player) {
        val inputSlots = buildList {
            add(OESlots.ITEM)
            addAll(OESlots.RUNES.toList())
            add(OESlots.CORE)
            addAll(OESlots.MATERIALS.toList())
        }

        for (slot in inputSlots) {
            val stack = inv.getItem(slot) ?: continue
            if (stack.type == Material.AIR) continue

            inv.setItem(slot, null)

            val left = player.inventory.addItem(stack)
            if (left.isNotEmpty()) {
                for (rest in left.values) {
                    player.world.dropItemNaturally(player.location, rest)
                }
            }
        }

        player.sendMessage(MM.c("<gray>已返还界面内的物品。</gray>"))
    }

    fun open(player: Player) {
        player.openInventory(inv)
        refreshAll(player)
    }

    fun refreshAll(player: Player) {
        renderBackground()

        val target = inv.getItem(OESlots.ITEM)
        cachedEntries = buildEnchantEntries(target)
        if (selectedIndex >= cachedEntries.size) selectedIndex = 0

        val selected = cachedEntries.getOrNull(selectedIndex)

        val restriction = if (target != null && target.type != Material.AIR && selected != null) {
            computeRestrictions(target, selected)
        } else {
            Restriction(exceedMax = false, conflict = false, wrongType = false)
        }

        renderABC(restriction)
        renderR()

        val plan = if (target != null && target.type != Material.AIR && selected != null) {
            ensurePlan(selected, restriction)
        } else null

        renderI(plan)
        renderS()
        renderO(plan)


    }

    fun nextEnchant(player: Player) {
        if (cachedEntries.isEmpty()) return
        selectedIndex = (selectedIndex + 1) % cachedEntries.size
        cachedPlanKey = null
        cachedPlan = null
        refreshAll(player)
    }

    fun currentSelected(): EnchantEntry? = cachedEntries.getOrNull(selectedIndex)

    // ---------- 背景 ----------

    private fun renderBackground() {
        val rows = 6
        val layout = LAYOUT.trimIndent().replace('_', ' ').lines()

        val filler = ItemStack(Material.BLACK_STAINED_GLASS_PANE).apply {
            editMeta { it.customName(Component.empty()) }
        }

        for (r in 0 until rows) {
            val row = layout[r]
            for (c in 0 until 9) {
                val ch = row[c]
                val slot = r * 9 + c
                if (ch == '#') {
                    if (inv.getItem(slot) == null) inv.setItem(slot, filler)
                }
            }
        }
    }

    // ---------- 附魔来源列表 ----------

    private fun buildEnchantEntries(target: ItemStack?): List<EnchantEntry> {
        val list = mutableListOf<EnchantEntry>()

        val itemEnchants = EnchantUtil.getAllEnchants(target)
        itemEnchants.forEach { (ench, lvl) ->
            list += EnchantEntry(ench, lvl, EnchantSource.ITEM)
        }

        // 符文附魔（磨石净化后可为空：为空则不会出现在列表里）
        val runeSlots = OESlots.RUNES
        for (i in runeSlots.indices) {
            val slot = runeSlots[i]
            val rune = inv.getItem(slot)
            if (!OEItems.isType(rune, OEItems.TYPE_RUNE)) continue
            val enchants = EnchantUtil.getAllEnchants(rune)
            if (enchants.isEmpty()) continue

            val src = when (i) {
                0 -> EnchantSource.RUNE_1
                1 -> EnchantSource.RUNE_2
                else -> EnchantSource.RUNE_3
            }
            enchants.forEach { (ench, lvl) ->
                list += EnchantEntry(ench, lvl, src)
            }
        }

        return list.sortedWith(compareBy({ it.enchant.key.namespace }, { it.enchant.key.key }, { it.source.ordinal }))
    }

    // ---------- ABC 检查 ----------

    data class Restriction(val exceedMax: Boolean, val conflict: Boolean, val wrongType: Boolean) {
        fun greenCount(): Int = listOf(exceedMax, conflict, wrongType).count { it }
    }

    private fun computeRestrictions(target: ItemStack, sel: EnchantEntry): Restriction {
        val targetEnchants = EnchantUtil.getAllEnchants(target)

        val resultLevel = when (sel.source) {
            EnchantSource.ITEM -> (targetEnchants[sel.enchant] ?: sel.level) + 1
            else -> sel.level
        }

        val exceedMax = resultLevel > sel.enchant.maxLevel
        val conflict = EnchantUtil.isConflictWithExisting(targetEnchants, sel.enchant)
        val wrongType = EnchantUtil.isWrongItemType(target, sel.enchant)

        return Restriction(exceedMax, conflict, wrongType)
    }

    private fun wool(ok: Boolean, name: String, lore: List<Component>): ItemStack {
        val mat = if (ok) Material.LIME_WOOL else Material.RED_WOOL
        return ItemStack(mat).apply {
            editMeta {
                it.customName(MM.c(name))
                it.lore(lore)
            }
        }
    }

    private fun renderABC(r: Restriction) {
        inv.setItem(
            OESlots.A,
            wool(
                r.exceedMax,
                "<yellow>A</yellow> <gray>将超出最大等级限制</gray>",
                listOf(MM.c("<gray>绿色：会超出</gray>"), MM.c("<gray>红色：不会超出</gray>"))
            )
        )

        inv.setItem(
            OESlots.B,
            wool(
                r.conflict,
                "<yellow>B</yellow> <gray>不可与现有附魔共存</gray>",
                listOf(MM.c("<gray>绿色：存在冲突</gray>"), MM.c("<gray>红色：无冲突</gray>"))
            )
        )

        inv.setItem(
            OESlots.C,
            wool(
                r.wrongType,
                "<yellow>C</yellow> <gray>不可应用在该装备上</gray>",
                listOf(MM.c("<gray>绿色：类型不适配</gray>"), MM.c("<gray>红色：可正常附魔</gray>"))
            )
        )
    }

    // ---------- R：附魔列表/选择 ----------

    private fun renderR() {
        val entries = cachedEntries
        if (entries.isEmpty()) {
            inv.setItem(OESlots.R, ItemStack(Material.BOOK).apply {
                editMeta {
                    it.customName(MM.c("<aqua>R</aqua> <gray>附魔列表</gray>"))
                    it.lore(
                        listOf(
                            MM.c("<gray>把物品/符文放入后，这里会列出可选附魔</gray>"),
                            MM.c("<gray>若物品与所有符文都没有任何附魔，则不可进行超限</gray>"),
                            MM.c("<gray>左键点击：循环切换选中附魔</gray>")
                        )
                    )
                }
            })
            return
        }

        val lore = mutableListOf<Component>()
        lore += MM.c("<gray>左键点击：循环切换选中附魔</gray>")
        lore += MM.c("<dark_gray>--------------------------------</dark_gray>")

        entries.forEachIndexed { idx, e ->
            val ns = e.enchant.key
            val src = when (e.source) {
                EnchantSource.ITEM -> "物品"
                EnchantSource.RUNE_1 -> "符文1"
                EnchantSource.RUNE_2 -> "符文2"
                EnchantSource.RUNE_3 -> "符文3"
            }
            val prefix = if (idx == selectedIndex) "<green>▶" else "<dark_gray>  "
            lore += MM.c("$prefix $ns <gray>Lv.${e.level}</gray> <dark_gray>($src)</dark_gray>")
        }

        inv.setItem(OESlots.R, ItemStack(Material.ENCHANTED_BOOK).apply {
            editMeta {
                it.customName(MM.c("<aqua>R</aqua> <gray>附魔列表</gray>"))
                it.lore(lore)
            }
        })
    }

    // ---------- S：核心需求提示 ----------

    private fun renderS() {
        var needCores = 1
//        val runeSummary = mutableListOf<String>()

        for (slot in OESlots.RUNES) {
            val item = inv.getItem(slot) ?: continue
            val lvl = OEItems.runeLevel(item)
            if (lvl > 0) {
                needCores += lvl * item.amount
//                runeSummary += "Lv.$lvl"
            }
        }

        val coreStack = inv.getItem(OESlots.CORE)
        val coreCount = if (OEItems.isType(coreStack, OEItems.TYPE_CORE)) coreStack!!.amount else 0

        val ok = coreCount >= needCores
        val lore = mutableListOf<Component>()
//        lore += MM.c("<gray>符文：<white>${if (runeSummary.isEmpty()) "无" else runeSummary.joinToString(", ")}</white></gray>")
        lore += MM.c("<gray>需要核心：<white>$needCores</white></gray>")
        lore += MM.c("<gray>当前核心：<white>$coreCount</white></gray>")
        lore += if (ok) MM.c("<green>满足核心最低需求</green>") else MM.c("<red>核心不足（至少需要 $needCores）</red>")

        inv.setItem(OESlots.S, ItemStack(Material.CHARCOAL).apply {
            editMeta {
                it.customName(MM.c("<aqua>S</aqua> <gray>核心需求</gray>"))
                it.lore(lore)
            }
        })
    }

    // ---------- I：材料需求计划 ----------

    private fun ensurePlan(sel: EnchantEntry, r: Restriction): RequirementPlan {
        val key = "${sel.enchant.key}:${sel.level}:${r.greenCount()}"
        if (cachedPlanKey == key && cachedPlan != null) return cachedPlan!!

        val plan = MaterialPlanner.buildPlan(sel.enchant, sel.level, r.greenCount())
        cachedPlanKey = key
        cachedPlan = plan
        return plan
    }

    private fun renderI(plan: RequirementPlan?) {
        if (plan == null) {
            inv.setItem(OESlots.I, ItemStack(Material.PAPER).apply {
                editMeta {
                    it.customName(MM.c("<aqua>I</aqua> <gray>材料需求</gray>"))
                    it.lore(listOf(MM.c("<gray>选择一个附魔后会生成材料需求</gray>"), MM.c("<gray>材料请放到下方空槽</gray>")))
                }
            })
            return
        }

        val provided = countProvidedMaterials()

        val reqs = buildList {
            add(MaterialRequirement(Material.LAPIS_BLOCK, plan.lapisBlocks))
            add(plan.rare)
            addAll(plan.commons)
        }

        val lore = mutableListOf<Component>()
        lore += MM.c("<gray>将材料放入下方空槽</gray>")
        lore += MM.c("<dark_gray>--------------------------------</dark_gray>")

        reqs.forEach { req ->
            val have = provided[req.type] ?: 0
            val ok = have >= req.amount
            val mark = if (ok) "<green>✔" else "<red>✘"
            lore += MM.c("$mark <lang:${req.type.translationKey()}> <gray>$have</gray><dark_gray>/</dark_gray><white>${req.amount}</white>")
        }

        inv.setItem(OESlots.I, ItemStack(Material.WRITABLE_BOOK).apply {
            editMeta {
                it.customName(MM.c("<aqua>I</aqua> <gray>材料需求</gray>"))
                it.lore(lore)
            }
        })
    }

    // ---------- O：成功率 + 结算按钮 ----------

    fun computeSuccess(plan: RequirementPlan?): Double {
        var chance = 0.0

        // 符文（无附魔也有效：只看 runeLevel）
        for (slot in OESlots.RUNES) {
            val item = inv.getItem(slot) ?: continue
            val lvl = OEItems.runeLevel(item)
            chance += when (lvl) {
                1 -> 2.5 * item.amount
                2 -> 5.0 * item.amount
                3 -> 7.5 * item.amount
                else -> 0.0
            }
        }

        val coreStack = inv.getItem(OESlots.CORE)
        val cores = if (OEItems.isType(coreStack, OEItems.TYPE_CORE)) coreStack!!.amount else 0
        chance += 2.5 * cores

        if (plan != null) {
            val provided = countProvidedMaterials()
            val reqs = buildList {
                add(MaterialRequirement(Material.LAPIS_BLOCK, plan.lapisBlocks))
                add(plan.rare)
                addAll(plan.commons)
            }
            reqs.forEach { req ->
                val have = provided[req.type] ?: 0
                if (have >= req.amount) chance += 2.0
            }
        }

        return chance.coerceAtMost(100.0)
    }

    fun requirementsMet(plan: RequirementPlan?): Boolean {
        // 没有任何可选附魔：直接禁止结算
        if (currentSelected() == null) return false

        var needCores = 1
        for (slot in OESlots.RUNES) {
            val item = inv.getItem(slot) ?: continue
            needCores += OEItems.runeLevel(item) * item.amount
        }

        val coreStack = inv.getItem(OESlots.CORE)
        val cores = if (OEItems.isType(coreStack, OEItems.TYPE_CORE)) coreStack!!.amount else 0
//        if (cores < needCores) return false

        val target = inv.getItem(OESlots.ITEM)
        if (target == null || target.type == Material.AIR) return false

        if (plan == null) return false
        val provided = countProvidedMaterials()
        val reqs = buildList {
            add(MaterialRequirement(Material.LAPIS_BLOCK, plan.lapisBlocks))
            add(plan.rare)
            addAll(plan.commons)
        }
        return reqs.all { (provided[it.type] ?: 0) >= it.amount } && cores >= needCores
    }

    private fun renderO(plan: RequirementPlan?) {
        val success = computeSuccess(plan)
        val met = requirementsMet(plan)

        val lore = mutableListOf<Component>()
        lore += MM.c("<gray>成功率：<white>${"%.1f".format(success)}%</white></gray>")
        lore += if (met) MM.c("<green>满足最低需求：可点击进行超限附魔</green>")
        else MM.c("<red>未满足最低需求：不可结算</red>")
        lore += MM.c("<gray>成功：消耗全部材料，应用超限结果</gray>")
        lore += MM.c("<gray>失败：保留原物品 + 一半核心，其余消耗</gray>")

        inv.setItem(OESlots.O, ItemStack(if (met) Material.LIME_CONCRETE else Material.RED_CONCRETE).apply {
            editMeta {
                it.customName(MM.c("<aqua>O</aqua> <gray>结算</gray>"))
                it.lore(lore)
            }
        })
    }

    private fun countProvidedMaterials(): Map<Material, Int> {
        val map = HashMap<Material, Int>()
        for (slot in OESlots.MATERIALS) {
            val it = inv.getItem(slot) ?: continue
            if (it.type == Material.AIR) continue
            map[it.type] = (map[it.type] ?: 0) + it.amount
        }
        return map
    }

    fun perform(player: Player) {
        val target = inv.getItem(OESlots.ITEM)
        val sel = currentSelected()
        if (target == null || target.type == Material.AIR || sel == null) {
            player.sendMessage(MM.c("<red>没有可选附魔：物品与所有符文都没有任何附魔</red>"))
            return
        }

        val restriction = computeRestrictions(target, sel)
        val plan = ensurePlan(sel, restriction)

        if (!requirementsMet(plan)) {
            player.sendMessage(MM.c("<red>材料/核心/符文不足，无法结算</red>"))
            return
        }

        val chance = computeSuccess(plan)
        val roll = java.util.concurrent.ThreadLocalRandom.current().nextDouble(0.0, 100.0)
        val success = roll < chance

        if (success) {
            val result = target.clone()
            val targetEnchants = EnchantUtil.getAllEnchants(result)

            when (sel.source) {
                EnchantSource.ITEM -> {
                    val cur = targetEnchants[sel.enchant] ?: sel.level
                    EnchantUtil.setEnchant(result, sel.enchant, cur + 1)
                }
                else -> {
                    val cur = targetEnchants[sel.enchant] ?: 0
                    EnchantUtil.setEnchant(result, sel.enchant, maxOf(cur, sel.level))
                }
            }

            inv.setItem(OESlots.ITEM, result)
            for (s in OESlots.RUNES) inv.setItem(s, null)
            inv.setItem(OESlots.CORE, null)
            for (s in OESlots.MATERIALS) inv.setItem(s, null)

            player.sendMessage(MM.c("<green>超限附魔成功！</green> <gray>(roll ${"%.1f".format(roll)} / ${"%.1f".format(chance)})</gray>"))
        } else {
            val coreStack = inv.getItem(OESlots.CORE)
            val cores = if (OEItems.isType(coreStack, OEItems.TYPE_CORE)) coreStack!!.amount else 0
            val left = cores / 2

            for (s in OESlots.RUNES) inv.setItem(s, null)
            for (s in OESlots.MATERIALS) inv.setItem(s, null)

            if (left <= 0) {
                inv.setItem(OESlots.CORE, null)
            } else {
                val kept = coreStack!!.clone().apply { amount = left }
                inv.setItem(OESlots.CORE, kept)
            }

            player.sendMessage(MM.c("<red>超限附魔失败……</red> <gray>(roll ${"%.1f".format(roll)} / ${"%.1f".format(chance)})</gray>"))
        }

        Bukkit.getScheduler().runTask(plugin, Runnable { refreshAll(player) })
    }
}

object OEMenu {
    fun open(player: Player): OEMenuView {
        val holder = OEMenuHolder(null)
        val inv = Bukkit.createInventory(holder, 54, MM.c("<aqua>超限附魔</aqua>"))
        val view = OEMenuView(player.uniqueId, inv)
        holder.view = view

        view.open(player)
        return view
    }
}