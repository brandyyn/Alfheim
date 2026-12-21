package alfheim.common.core.handler

import alexsocol.patcher.handler.GameRulesHandler
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.TickEvent

object EventHandlerWinter {
	
	// don't touch rainingStrength: WorldServer syncs only the changes it makes itself
	@SubscribeEvent
	fun onWorldTick(e: TickEvent.WorldTickEvent) {
		if (!WRATH_OF_THE_WINTER || !AlfheimConfigHandler.winterRain) return
		if (e.phase != TickEvent.Phase.END || e.world.provider.dimensionId != 0) return
		if (!e.world.gameRules.getGameRuleBooleanValue(GameRulesHandler.GR_DO_WEATHER_CYCLE)) return
		
		val info = e.world.worldInfo
		if (info.isRaining) {
			if (info.rainTime == 0) info.rainTime = e.world.rand.nextInt(12000) + 24000 // just started
		} else if (info.rainTime > 30000)
			info.rainTime = e.world.rand.nextInt(12000) + 18000
	}
}