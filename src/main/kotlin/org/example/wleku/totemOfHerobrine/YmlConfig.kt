package org.example.wleku.totemOfHerobrine

import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import java.io.File

class YmlConfig(private val plugin: TotemOfHerobrine) {
    private val file = File(plugin.dataFolder, "stats.yml")
    private lateinit var config: YamlConfiguration

    // Загрузка конфигурации
    fun load() {
        if (!plugin.dataFolder.exists()) {
            plugin.dataFolder.mkdirs()
        }

        if (!file.exists()) {
            file.createNewFile()
        }

        config = YamlConfiguration.loadConfiguration(file)

        config.options().copyDefaults(true)

        save()
    }

    // Сохранение конфигурации
    fun save() {
        config.save(file)
    }

    // Получение числа
    fun getNumber(): Int {
        return config.getInt("number")
    }

    // Получение количества изменений числа
    fun getChanges(): Int {
        return config.getInt("changes")
    }

    // Изменение числа
    fun setNumber(value: Int) {
        val oldValue = getNumber()

        if (oldValue == value) return

        config.set("number", value)
        config.set("changes", getChanges() + 1)

        save()
    }

    // Добавление OP-использования
    fun addOpUse(player: Player) {
        val uuid = player.uniqueId.toString()
        val path = "players.$uuid"

        config.set("$path.name", player.name)
        config.set("$path.usesOp", getOpUses(player) + 1)

        save()
    }

    // Добавление обычного использования
    fun addPoorUse(player: Player) {
        val uuid = player.uniqueId.toString()
        val path = "players.$uuid"

        config.set("$path.name", player.name)
        config.set("$path.usesPoor", getPoorUses(player) + 1)

        save()
    }

    // Получение OP-использований
    fun getOpUses(player: Player): Int {
        val uuid = player.uniqueId.toString()
        return config.getInt("players.$uuid.usesOp")
    }

    // Получение обычных использований
    fun getPoorUses(player: Player): Int {
        val uuid = player.uniqueId.toString()
        return config.getInt("players.$uuid.usesPoor")
    }

    // Получение ника игрока по UUID
    fun getPlayerName(uuid: String): String {
        return config.getString("players.$uuid.name") ?: "Unknown"
    }
}