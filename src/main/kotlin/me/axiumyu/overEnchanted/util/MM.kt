package me.axiumyu.overEnchanted.util

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage

object MM {
    private val mm = MiniMessage.miniMessage()

    /**
     * 统一取消斜体：自动在最前面加上 <!i>
     */
    fun c(text: String): Component {
        val t = if (text.startsWith("<!i>")) text else "<!i>$text"
        return mm.deserialize(t)
    }
}