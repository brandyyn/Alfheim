package alfheim.common.core.handler

import alexsocol.patcher.handler.GameRulesHandler
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.TickEvent
import net.minecraft.network.play.server.S2BPacketChangeGameState
import net.minecraft.world.WorldServer

object EventHandlerWinter {
	
	var nextRainPerDim = HashMap<Int, Int>()
	
	@SubscribeEvent
	fun onWorldTick(e: TickEvent.WorldTickEvent) {
		val world = e.world as? WorldServer ?: return
		if (!WRATH_OF_THE_WINTER || e.phase != TickEvent.Phase.START || world.worldInfo.isRaining) return
		if (!world.gameRules.getGameRuleBooleanValue(GameRulesHandler.GR_DO_WEATHER_CYCLE)) return
		
		val dimId = world.provider.dimensionId
		val nextRain = nextRainPerDim.compute(dimId) { k, v -> (v ?: 1) - 1 }!!
		if (nextRain > 0) return
		
		world.rainingStrength = 1f
		world.worldInfo.isRaining = true
		world.worldInfo.rainTime = world.rand.nextInt(12000) + 24000
		
		world.func_73046_m().configurationManager.sendPacketToAllPlayersInDimension(S2BPacketChangeGameState(1, 0f), world.provider.dimensionId)
		world.func_73046_m().configurationManager.sendPacketToAllPlayersInDimension(S2BPacketChangeGameState(7, world.rainingStrength), world.provider.dimensionId)
		
		nextRainPerDim[dimId] = world.rand.nextInt(12000) + 18000
	}
}