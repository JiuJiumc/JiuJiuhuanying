package net.insprill.cjm.placeholder

import net.insprill.cjm.compatibility.Dependency
import net.luckperms.api.LuckPermsProvider
import net.luckperms.api.LuckPerms
import net.milkbowl.vault.chat.Chat
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** 在玩家事件所属线程读取已加载元数据；不按名称解析离线玩家，不等待数据库。 */
internal object CachedChatMetadata {
    fun read(player: Player, prefix: Boolean): String {
        if (!Dependency.VAULT.isIntegrationActive) return ""
        val chat = Dependency.VAULT.registeredServiceProvider as? Chat ?: return ""
        // 仅替换 LuckPerms 的 Vault 实现；其他聊天提供者继续使用其自身数据。
        if (chat.name.equals("LuckPerms", ignoreCase = true) &&
            Bukkit.getPluginManager().isPluginEnabled("LuckPerms")) {
            return readLuckPerms(LuckPermsProvider.get(), player, prefix)
        }
        // 强制选择 OfflinePlayer 重载，避免 Vault 的 Player 重载转为按名称查询。
        val offline: OfflinePlayer = player
        return (if (prefix) chat.getPlayerPrefix(player.world.name, offline)
                else chat.getPlayerSuffix(player.world.name, offline)) ?: ""
    }

    internal fun readLuckPerms(api: LuckPerms, player: Player, prefix: Boolean): String {
        val user = api.userManager.getUser(player.uniqueId) ?: return ""
        val options = api.contextManager.getQueryOptions(player)
        val meta = user.cachedData.getMetaData(options)
        return (if (prefix) meta.prefix else meta.suffix) ?: ""
    }
}
