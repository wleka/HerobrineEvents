package org.example.wleku.totemOfHerobrine

import org.bukkit.NamespacedKey
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerSwapHandItemsEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerInteractEntityEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType

class TestTotemListener(
    private val plugin: TotemOfHerobrine
) : Listener {

    private val key = NamespacedKey(plugin, "herobrine_test_totem")

    // Проверка: является ли предмет тестовым тотемом
    fun isTestTotem(item: ItemStack?): Boolean {
        if (item == null || item.type == Material.AIR) return false

        return item.itemMeta
            .persistentDataContainer
            .has(key, PersistentDataType.BYTE)
    }

    // Удаление тестовых тотемов из инвентаря
    fun removeTestTotems(player: Player) {
        player.inventory.contents.forEachIndexed { slot, item ->
            if (isTestTotem(item)) {
                player.inventory.setItem(slot, null)
            }
        }

        if (isTestTotem(player.inventory.itemInOffHand)) {
            player.inventory.setItemInOffHand(null)
        }
    }

    // Запрещаем перемещение предмета в инвентаре
    @EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return

        val clickedItem = event.currentItem
        val cursor = event.cursor

        val hotbarItem = if (event.hotbarButton in 0..8) {
            player.inventory.getItem(event.hotbarButton)
        } else null

        if (
            isTestTotem(clickedItem) ||
            isTestTotem(cursor) ||
            isTestTotem(hotbarItem)
        ) {
            event.isCancelled = true
        }
    }

    // Запрещаем перетаскивание предмета
    @EventHandler
    fun onInventoryDrag(event: InventoryDragEvent) {
        if (
            isTestTotem(event.oldCursor) ||
            event.newItems.values.any { isTestTotem(it) }
        ) {
            event.isCancelled = true
        }
    }

    // Запрещаем выбрасывать предмет
    @EventHandler
    fun onDrop(event: PlayerDropItemEvent) {
        if (isTestTotem(event.itemDrop.itemStack)) {
            event.isCancelled = true
        }
    }

    // Запрещаем перекладывать предмет во вторую руку
    @EventHandler
    fun onSwapHands(event: PlayerSwapHandItemsEvent) {
        if (
            isTestTotem(event.mainHandItem) ||
            isTestTotem(event.offHandItem)
        ) {
            event.isCancelled = true
        }
    }

    // Запрещаем использовать тотем
    @EventHandler
    fun onInteract(event: PlayerInteractEvent) {
        if (
            isTestTotem(event.item) ||
            isTestTotem(event.player.inventory.itemInOffHand)
        ) {
            event.isCancelled = true
        }
    }

    // Запрещаем взаимодействие с сущностями
    @EventHandler
    fun onInteractEntity(event: PlayerInteractEntityEvent) {
        if (
            isTestTotem(event.player.inventory.itemInMainHand) ||
            isTestTotem(event.player.inventory.itemInOffHand)
        ) {
            event.isCancelled = true
        }
    }

    // Удаляем тестовый тотем при выходе игрока
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        removeTestTotems(event.player)
    }

    // Не позволяем тестовому тотему выпадать после смерти
    @EventHandler
    fun onDeath(event: PlayerDeathEvent) {
        event.drops.removeIf { isTestTotem(it) }
    }
}
