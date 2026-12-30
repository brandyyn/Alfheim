package alfheim.common.item

import alexsocol.asjlib.ItemNBTHelper
import alexsocol.asjlib.meta
import alexsocol.asjlib.playSoundAtEntity
import alfheim.client.core.helper.IconHelper
import net.minecraft.client.renderer.texture.IIconRegister
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.*
import net.minecraft.util.IIcon
import net.minecraft.world.World
import kotlin.math.min

class ItemFoodBucket: ItemMod("FoodBucket") {
	
	lateinit var iconFull: IIcon
	
	init {
		maxStackSize = 1
	}
	
	override fun registerIcons(reg: IIconRegister) {
		super.registerIcons(reg)
		iconFull = IconHelper.forItem(reg, this, "Full")
	}
	
	override fun getIconFromDamage(meta: Int) = if (meta == 0) itemIcon!! else iconFull
	
	override fun onItemRightClick(stack: ItemStack, world: World?, player: EntityPlayer): ItemStack {
		if (stack.meta > 0 && player.canEat(false))
			player.setItemInUse(stack, getMaxItemUseDuration(stack))
		
		return stack
	}
	
	override fun getMaxItemUseDuration(stack: ItemStack) = if (stack.meta > 0) 32 else 0
	
	override fun getItemUseAction(stack: ItemStack) = if (stack.meta > 0) EnumAction.eat else EnumAction.none
	
	override fun onEaten(stack: ItemStack, world: World, player: EntityPlayer): ItemStack {
		val stats = player.foodStats
		val prevFood = stats.foodLevel
		val prevSat = stats.foodSaturationLevel
		
		val foodNeeded = min(stack.food, 20 - prevFood)
		val satNeeded = min(stack.sat, if (foodNeeded > 0) (prevFood + foodNeeded - prevSat) / (2F * foodNeeded) else 0f)
		
		stats.addStats(foodNeeded, satNeeded)
		
		stack.food -= stats.foodLevel - prevFood
		stack.sat -= (stats.foodSaturationLevel - prevSat) / 2f / foodNeeded
		
		player.playSoundAtEntity("random.burp", 0.5f, player.rand.nextFloat() * 0.1f + 0.9f)
		if (stack.food == 0) stack.meta = 0
		
		return stack
	}
	
	companion object {
		
		private var ItemStack.food
			get() = ItemNBTHelper.getInt(this, "food", 0)
			set(value) = ItemNBTHelper.setInt(this, "food", value)
		
		private var ItemStack.sat
			get() = ItemNBTHelper.getFloat(this, "sat", 0f)
			set(value) = ItemNBTHelper.setFloat(this, "sat", value)
		
		fun addStatsToStack(stack: ItemStack, food: Int, sat: Float) {
			stack.food += food
			stack.sat += sat
		}
	}
}
