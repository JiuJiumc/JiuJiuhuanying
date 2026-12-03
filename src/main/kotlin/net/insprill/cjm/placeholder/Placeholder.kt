package net.insprill.cjm.placeholder

import net.insprill.cjm.util.FastOfflinePlayers
import org.bukkit.entity.Player

enum class Placeholder(internal val stringName: String, internal val result: (Player) -> String) {
    DISPLAY_NAME("displayname", { it.customName ?: it.displayName }),
    NAME("name", { it.name }),
    PREFIX("prefix", { CachedChatMetadata.read(it, true) }),
    SUFFIX("suffix", { CachedChatMetadata.read(it, false) }),
    UNIQUE_JOINS("uniquejoins", { FastOfflinePlayers.count.toString() }),
    UUID("uuid", { it.uniqueId.toString() }),
}
