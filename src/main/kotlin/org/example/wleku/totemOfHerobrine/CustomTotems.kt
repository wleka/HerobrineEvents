package org.example.wleku.totemOfHerobrine

import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType

class CustomTotems(private val plugin: TotemOfHerobrine) {

    val herobrineKey = NamespacedKey(plugin, "herobrine_totem")
    val poorKey = NamespacedKey(plugin, "poor_totem")

    fun HerobrineTotem(): ItemStack {
        val item = ItemStack(Material.TOTEM_OF_UNDYING)
        val meta = item.itemMeta!!

        meta.setDisplayName("§r§dTotem of Herobrine")
        meta.lore = listOf(
            "§r§7Никто не должен §сзнать §7про него."
        )

        meta.persistentDataContainer.set(herobrineKey, PersistentDataType.BYTE, 1.toByte())
        item.itemMeta = meta

        return item
    }

    fun PoorTotem(): ItemStack {
        val item = ItemStack(Material.TOTEM_OF_UNDYING)
        val meta = item.itemMeta!!

        meta.setDisplayName("§r§7§lTotem of Herobrine?")
        meta.lore = listOf(
            "§r§8Ничего не жди лучшего. Это не настоящий тотем херобрина."
        )

        meta.persistentDataContainer.set(poorKey, PersistentDataType.BYTE, 1.toByte())
        item.itemMeta = meta

        return item
    }

    fun isHerobineTotem(item: ItemStack?): Boolean {
        if (item == null || item.type != Material.TOTEM_OF_UNDYING) return false
        val meta = item.itemMeta ?: return false
        return meta.persistentDataContainer.has(herobrineKey, PersistentDataType.BYTE)
    }

    fun isPoorTotem(item: ItemStack?): Boolean {
        if (item == null || item.type != Material.TOTEM_OF_UNDYING) return false
        val meta = item.itemMeta ?: return false
        return meta.persistentDataContainer.has(poorKey, PersistentDataType.BYTE)
    }
}