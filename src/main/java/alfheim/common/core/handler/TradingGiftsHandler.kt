package alfheim.common.core.handler

import alexsocol.asjlib.*
import alfheim.common.block.tile.TileTradePortal
import alfheim.common.world.data.CustomWorldData.Companion.customData
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import cpw.mods.fml.common.gameevent.TickEvent
import net.minecraft.item.ItemStack
import net.minecraft.nbt.*
import net.minecraft.server.MinecraftServer
import vazkii.botania.common.block.tile.TileAlfPortal
import java.util.*

object TradingGiftsHandler {
	
	init {
		eventForge().eventFML()
	}
	
	fun addAlfheimGift(stack: ItemStack, random: Random) {
		addGift(stack, random, TAG_ALFHEIM)
	}
	
	fun addMidgardGift(stack: ItemStack, random: Random) {
		addGift(stack, random, TAG_MIDGARD)
	}
	
	private fun addGift(stack: ItemStack, random: Random, tag: String) {
		applyToPerWorldGiftsList(tag) {
			val giftTag = NBTTagCompound()
			Gift(stack, ASJUtilities.randInBounds(6000, 36000, random)).writeToNBT(giftTag)
			appendTag(giftTag)
		}
	}
	
	private fun applyToPerWorldGiftsList(tag: String, doYourShit: NBTTagList.() -> Unit) {
		val nbtData = MinecraftServer.getServer().worldServerForDimension(0).customData.nbtData
		val gifts = nbtData.getCompoundTag(TAG_GIFTS) as NBTTagCompound
		val listOfGiftsInWorld = gifts.getTagList(tag, 10)
		
		listOfGiftsInWorld.doYourShit()
		
		gifts.setTag(tag, listOfGiftsInWorld)
		nbtData.setTag(TAG_GIFTS, gifts)
	}
	
	private val GIFT_TAGS = arrayOf(TAG_ALFHEIM, TAG_MIDGARD)
	
	private fun getGiftsList(tag: String): NBTTagList? {
		val nbtData = MinecraftServer.getServer().worldServerForDimension(0).customData.nbtData
		if (!nbtData.hasKey(TAG_GIFTS, 10)) return null
		val gifts = nbtData.getCompoundTag(TAG_GIFTS)
		if (!gifts.hasKey(tag, 9)) return null
		val list = gifts.getTagList(tag, 10)
		return if (list.tagCount() > 0) list else null
	}
	
	@SubscribeEvent
	fun onServerTick(event: TickEvent.ServerTickEvent) {
		if (event.phase != TickEvent.Phase.END) return
		
		val nbtData = MinecraftServer.getServer().worldServerForDimension(0).customData.nbtData
		if (!nbtData.hasKey(TAG_GIFTS, 10)) return
		val gifts = nbtData.getCompoundTag(TAG_GIFTS)
		
		for (tag in GIFT_TAGS) {
			if (!gifts.hasKey(tag, 9)) continue
			val list = gifts.getTagList(tag, 10)
			for (i in 0 until list.tagCount()) {
				val giftTag = list.getCompoundTagAt(i)
				giftTag.setInteger(Gift.TAG_LIFESPAN, giftTag.getInteger(Gift.TAG_LIFESPAN) - 1)
			}
		}
	}
	
	@SubscribeEvent
	fun onWorldTick(event: TickEvent.WorldTickEvent) {
		if (event.phase != TickEvent.Phase.START) return
		
		val world = event.world
		val dim = world.provider.dimensionId
		val tag = when (dim) {
			AlfheimConfigHandler.dimensionIDAlfheim -> TAG_ALFHEIM
			0                                       -> TAG_MIDGARD
			else                                    -> return
		}
		
		val list = getGiftsList(tag) ?: return
		var hasReady = false
		for (i in 0 until list.tagCount()) {
			if (list.getCompoundTagAt(i).getInteger(Gift.TAG_LIFESPAN) <= 0) {
				hasReady = true
				break
			}
		}
		if (!hasReady) return
		
		val portals: List<Any> = when (dim) {
			AlfheimConfigHandler.dimensionIDAlfheim -> world.loadedTileEntityList.filterIsInstance<TileTradePortal>().filter { it.ticksOpen > 60 }
			0                                       -> world.loadedTileEntityList.filterIsInstance<TileAlfPortal>().filter { it.ticksOpen > 60 }
			else                                    -> return
		}
		if (portals.isEmpty()) return
		
		list.tagList.iterator().onEach { giftTag ->
			val gift = Gift.readFromNBT(giftTag as NBTTagCompound)
			if (gift.lifespan > 0) return@onEach
			
			when (val portal = portals.random(world.rand)) {
				is TileTradePortal -> portal.spawnItem(gift.stack)
				is TileAlfPortal   -> portal.spawnItem(gift.stack)
				else               -> return@onEach
			}
			remove()
		}
	}
	
	const val TAG_GIFTS = "gifts"
	const val TAG_ALFHEIM = "alfheim"
	const val TAG_MIDGARD = "midgard"
	
	data class Gift(val stack: ItemStack, var lifespan: Int) {
		
		fun writeToNBT(nbt: NBTTagCompound): NBTTagCompound {
			val stackNBT = NBTTagCompound()
			stack.writeToNBT(stackNBT)
			nbt.setTag(TAG_STACK, stackNBT)
			nbt.setInteger(TAG_LIFESPAN, lifespan)
			return nbt
		}
		
		companion object {
			const val TAG_LIFESPAN = "lifespan"
			const val TAG_STACK = "stack"
			
			fun readFromNBT(nbt: NBTTagCompound) = Gift(ItemStack.loadItemStackFromNBT(nbt.getCompoundTag(TAG_STACK)), nbt.getInteger(TAG_LIFESPAN))
		}
	}
}