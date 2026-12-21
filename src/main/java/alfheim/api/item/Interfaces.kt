package alfheim.api.item

import alexsocol.asjlib.get
import alfheim.AlfheimCore
import baubles.common.lib.PlayerHandler
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraftforge.event.entity.living.LivingEvent
import travellersgear.api.TravellersGearAPI
import vazkii.botania.common.item.equipment.bauble.ItemTravelBelt
import java.util.*

private inline fun <reified T> scanEquipmentForItems(entity: EntityLivingBase, apply: (T, ItemStack) -> Unit) {
	for (i in 0..4) {
		val stack = entity.getEquipmentInSlot(i) ?: continue
		val item = stack.item
		
		if (item !is T) continue
		apply(item as T, stack)
	}
	
	if (entity !is EntityPlayer) return
	
	val baubles = PlayerHandler.getPlayerBaubles(entity)
	for (i in 0 until baubles.sizeInventory) {
		val stack = baubles[i] ?: continue
		val item = stack.item
		
		if (item !is T) continue
		apply(item as T, stack)
	}
	
	if (!AlfheimCore.TravellersGearLoaded) return
	
	val travGear = TravellersGearAPI.getExtendedInventory(entity)
	var matched = false
	travGear.forEach { stack ->
		stack ?: return@forEach
		val item = stack.item
		
		if (item !is T) return@forEach
		apply(item as T, stack)
		matched = true
	}
	
	if (matched) TravellersGearAPI.setExtendedInventory(entity, travGear)
}

interface ISpeedUpItem {
	
	fun getSpeedUp(wearer: EntityLivingBase, stack: ItemStack): Float
	
	companion object {
		
		@SubscribeEvent
		fun updateSpeed(event: LivingEvent.LivingUpdateEvent) {
			val entity = event.entityLiving
			if (entity.moveForward <= 0f) return
			
			var speed = 0f
			scanEquipmentForItems<ISpeedUpItem>(entity) { item, stack -> speed += item.getSpeedUp(entity, stack) }
			if (speed == 0f) return
			
			entity.moveFlying(0f, 1f, speed)
		}
	}
}

interface IStepupItem {
	
	fun shouldHaveStepup(wearer: EntityLivingBase, stack: ItemStack): Boolean
	
	companion object {
		
		var playersWithStepup = HashSet<String>()
		private val mobsWithStepup = HashSet<UUID>()
		
		@SubscribeEvent
		fun updateStep(event: LivingEvent.LivingUpdateEvent) {
			val entity = event.entityLiving
			
			var shouldStepup = false
			scanEquipmentForItems<IStepupItem>(entity) { item, stack -> if (item.shouldHaveStepup(entity, stack)) shouldStepup = true }
			
			// both ids allocate
			if (entity is EntityPlayer) {
				if (shouldStepup || playersWithStepup.isNotEmpty())
					updateStep(entity, playersWithStepup, ItemTravelBelt.playerStr(entity), shouldStepup)
			} else if (shouldStepup || mobsWithStepup.isNotEmpty())
				updateStep(entity, mobsWithStepup, entity.uniqueID, shouldStepup)
		}
		
		private fun <T> updateStep(entity: EntityLivingBase, withStepup: HashSet<T>, id: T, shouldStepup: Boolean) {
			if (withStepup.contains(id)) {
				if (shouldStepup) {
					if (entity.isSneaking) entity.stepHeight = 0.50001f // Not 0.5F because that is the default
					else entity.stepHeight = 1f
				} else {
					entity.stepHeight = 0.5f
					withStepup.remove(id)
				}
			} else if (shouldStepup) {
				withStepup.add(id)
				entity.stepHeight = 1f
			}
		}
	}
}