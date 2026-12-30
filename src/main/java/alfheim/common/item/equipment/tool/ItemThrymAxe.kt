package alfheim.common.item.equipment.tool

import alexsocol.asjlib.PotionEffectU
import alexsocol.patcher.handler.PlayerReachDistanceHandler
import alfheim.api.*
import alfheim.client.core.helper.IconHelper
import alfheim.common.core.handler.AlfheimConfigHandler
import alfheim.common.core.util.AlfheimTab
import alfheim.common.item.equipment.bauble.ItemPendant
import alfheim.common.potion.PotionEternity
import com.google.common.collect.Multimap
import cpw.mods.fml.common.registry.GameRegistry
import net.minecraft.client.renderer.texture.IIconRegister
import net.minecraft.entity.*
import net.minecraft.entity.ai.attributes.AttributeModifier
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.*
import java.util.*

class ItemThrymAxe: ItemSword(AlfheimAPI.THRYM) {
	
	init {
		creativeTab = AlfheimTab
		maxDamage = 0
		unlocalizedName = "ThrymAxe"
	}
	
	override fun onLeftClickEntity(stack: ItemStack, player: EntityPlayer, target: Entity): Boolean {
		leftClickEntity(player, target)
		return false
	}
	
	fun leftClickEntity(attacker: EntityLivingBase, target: Entity) {
		if (!target.canAttackWithItem()) return
		if (target.hitByEntity(attacker)) return
		
		if (target !is EntityLivingBase) return
		if (target is EntityPlayer && ItemPendant.canProtect(target, ItemPendant.Companion.EnumPrimalWorldType.NIFLHEIM, 300)) return
		
		target.addPotionEffect(PotionEffectU(AlfheimConfigHandler.potionIDEternity, 300, PotionEternity.ATTACK))
	}
	
	override fun setUnlocalizedName(name: String): Item {
		GameRegistry.registerItem(this, name)
		return super.setUnlocalizedName(name)
	}
	
	override fun getItemStackDisplayName(stack: ItemStack) = super.getItemStackDisplayName(stack).replace("&".toRegex(), "\u00a7")
	
	override fun getUnlocalizedNameInefficiently(stack: ItemStack) = super.getUnlocalizedNameInefficiently(stack).replace("item\\.".toRegex(), "item.${ModInfo.MODID}:")
	
	override fun registerIcons(reg: IIconRegister) {
		itemIcon = IconHelper.forItem(reg, this)
	}
	
	override fun getAttributeModifiers(stack: ItemStack?): Multimap<*, *> {
		val modifiers = super.getAttributeModifiers(stack)
		modifiers.put(PlayerReachDistanceHandler.reachDistance.attributeUnlocalizedName, AttributeModifier(UUID.fromString("b7814d08-3eb2-4b55-b5f9-61bd3b0d4251"), "Weapon modifier", 3.0, 0))
		return modifiers
	}
}
