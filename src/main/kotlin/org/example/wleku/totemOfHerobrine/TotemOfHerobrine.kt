package org.example.wleku.totemOfHerobrine

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.attribute.Attribute
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType

class TotemOfHerobrine : JavaPlugin() {


    companion object{
        lateinit var instance: TotemOfHerobrine
            private set
        lateinit var statsManager: YmlConfig
            private set

        lateinit var customTotems: CustomTotems
    }

    override fun onEnable() {
        // Plugin startup logic
        instance = this

        statsManager = YmlConfig(this)
        statsManager.load()

        customTotems = CustomTotems(this)

        Bukkit.getPluginManager().registerEvents(onAsk(this), this)
        Bukkit.getPluginManager().registerEvents(TestTotemListener(this), this)

        getCommand("herobrine")?.apply {
            setExecutor(HerobrineCommand())
            tabCompleter = HerobrineTabComplete()
        }

        Bukkit.getScheduler().runTaskTimer(this, Runnable {
            for (player in Bukkit.getOnlinePlayers()) {
                val mainHand = player.inventory.itemInMainHand
                val offHand = player.inventory.itemInOffHand

                when {
                    customTotems.isHerobineTotem(mainHand) || customTotems.isHerobineTotem(offHand) || customTotems.isHerobineTestTotem(mainHand) || customTotems.isHerobineTestTotem(offHand) -> {
                        player.addPotionEffect(PotionEffect(PotionEffectType.SLOWNESS, 40, 2, true, false))
                        player.addPotionEffect(PotionEffect(PotionEffectType.GLOWING, 40, 1, true, false))
                        player.addPotionEffect(PotionEffect(PotionEffectType.REGENERATION, 40, 5, true, false))

                        player.getAttribute(Attribute.MAX_HEALTH)?.baseValue = 16.0
                    }

                    customTotems.isPoorTotem(mainHand) || customTotems.isPoorTotem(offHand) -> {
                        player.addPotionEffect(PotionEffect(PotionEffectType.SLOWNESS, 40, 2, true, false))
                        player.addPotionEffect(PotionEffect(PotionEffectType.GLOWING, 40, 1, true, false))

                        player.getAttribute(Attribute.MAX_HEALTH)?.baseValue = 8.0
                    }

                    else -> {
                        player.getAttribute(Attribute.MAX_HEALTH)?.baseValue = 20.0
                    }
                }
            }
        }, 0L, 20L)
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }
}
