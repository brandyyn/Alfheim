package alfheim.common.core.handler

import alexsocol.patcher.handler.GameRulesHandler
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.TickEvent

object EventHandlerWinter {
	
	private const val MAX_CLEAR_TIME = 30000
	
	/**
	 * Makes rain more frequent and longer by adjusting vanilla rain timer.
	 *
	 * Vanilla starts, fades, saves and syncs the rain itself: setting rainingStrength
	 * here would hide the change from WorldServer.updateWeather and clients won't be notified
	 */
	@SubscribeEvent
	fun onWorldTick(e: TickEvent.WorldTickEvent) {
		if (!WRATH_OF_THE_WINTER || !AlfheimConfigHandler.winterRain || e.phase != TickEvent.Phase.END) return
		
		val world = e.world
		if (world.provider.dimensionId != 0) return // other dimensions use overworld's weather
		
		val info = world.worldInfo
		val raining = info.isRaining
		
		// while raining timer is only 0 right after the rain has started naturally
		if (if (raining) info.rainTime > 0 else info.rainTime <= MAX_CLEAR_TIME) return
		if (!world.gameRules.getGameRuleBooleanValue(GameRulesHandler.GR_DO_WEATHER_CYCLE)) return
		
		info.rainTime = world.rand.nextInt(12000) + if (raining) 24000 else 18000
	}
}
