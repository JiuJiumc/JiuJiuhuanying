package net.insprill.cjm.placeholder

import net.luckperms.api.LuckPerms
import net.luckperms.api.model.user.User
import net.luckperms.api.model.user.UserManager
import net.luckperms.api.context.ContextManager
import net.luckperms.api.cacheddata.CachedDataManager
import net.luckperms.api.cacheddata.CachedMetaData
import net.luckperms.api.query.QueryOptions
import org.bukkit.entity.Player
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.mockito.Mockito.*
import java.util.UUID

class CachedChatMetadataTest {
    @Test fun missingUserDoesNotLoadDatabaseOrResolveName() {
        val api = mock(LuckPerms::class.java)
        val users = mock(UserManager::class.java)
        val player = mock(Player::class.java)
        val id = UUID.randomUUID()
        `when`(api.userManager).thenReturn(users)
        `when`(player.uniqueId).thenReturn(id)
        assertEquals("", CachedChatMetadata.readLuckPerms(api, player, true))
        verify(users).getUser(id)
        verifyNoMoreInteractions(users)
        verify(player).uniqueId
        verifyNoMoreInteractions(player)
    }

    @Test fun prefixAndSuffixUseLoadedCacheAndPlayerContext() {
        val api = mock(LuckPerms::class.java)
        val users = mock(UserManager::class.java)
        val contexts = mock(ContextManager::class.java)
        val player = mock(Player::class.java)
        val user = mock(User::class.java)
        val cache = mock(CachedDataManager::class.java)
        val meta = mock(CachedMetaData::class.java)
        val options = mock(QueryOptions::class.java)
        val id = UUID.randomUUID()
        `when`(api.userManager).thenReturn(users)
        `when`(api.contextManager).thenReturn(contexts)
        `when`(player.uniqueId).thenReturn(id)
        `when`(users.getUser(id)).thenReturn(user)
        `when`(contexts.getQueryOptions(player)).thenReturn(options)
        `when`(user.queryOptions).thenReturn(options)
        `when`(user.cachedData).thenReturn(cache)
        `when`(cache.getMetaData(options)).thenReturn(meta)
        `when`(meta.prefix).thenReturn("啾啾团子")
        `when`(meta.suffix).thenReturn("星光钓手")
        assertEquals("啾啾团子", CachedChatMetadata.readLuckPerms(api, player, true))
        assertEquals("星光钓手", CachedChatMetadata.readLuckPerms(api, player, false))
        verify(users, times(2)).getUser(id)
        verifyNoMoreInteractions(users)
        `when`(meta.prefix).thenReturn(null)
        assertEquals("", CachedChatMetadata.readLuckPerms(api, player, true))
    }
}
