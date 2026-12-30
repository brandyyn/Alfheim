package alfheim.common.potion

import alexsocol.asjlib.onEach
import alfheim.common.core.handler.AlfheimConfigHandler
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import net.minecraft.potion.*
import net.minecraftforge.event.entity.living.LivingEvent

object PotionChampagne: PotionAlfheim(AlfheimConfigHandler.potionIDChampagne, "champagne", false, 0xFFFFE5)  {
	
	@SubscribeEvent
	fun apply(e: LivingEvent.LivingUpdateEvent) {
		val target = e.entityLiving
		if (!target.isPotionActive(id)) return
		
		target.activePotionEffects.iterator().onEach { it as PotionEffect
			if (!potionTypes[it.potionID].isBadEffect) return@onEach
			
			remove()
			target.onFinishedPotionEffect(it)
		}
	}
}
