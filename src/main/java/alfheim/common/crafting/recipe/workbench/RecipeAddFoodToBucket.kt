package alfheim.common.crafting.recipe.workbench

import alexsocol.asjlib.get
import alfheim.common.item.AlfheimItems
import alfheim.common.item.ItemFoodBucket
import net.minecraft.inventory.InventoryCrafting
import net.minecraft.item.ItemFood
import net.minecraft.item.ItemStack
import net.minecraft.item.crafting.IRecipe
import net.minecraft.world.World

object RecipeAddFoodToBucket: IRecipe {
	
	override fun matches(inv: InventoryCrafting, world: World?): Boolean {
		var hasBucket = false
		var hasFood = false
		
		repeat(inv.sizeInventory) {
			val at = inv[it] ?: return@repeat
			
			when (at.item) {
				AlfheimItems.foodBucket -> {
					if (hasBucket) return false
					hasBucket = true
				}
				is ItemFood             -> hasFood = true
				else                    -> return false
			}
		}
		
		return hasBucket && hasFood
	}
	
	override fun getCraftingResult(inv: InventoryCrafting): ItemStack {
		val bucketSlot = (0 until inv.sizeInventory).find { inv[it]?.item == AlfheimItems.foodBucket }!!
		val bucket = inv[bucketSlot]!!.copy()
		
		repeat(inv.sizeInventory) {
			if (it == bucketSlot) return@repeat
			val stack = inv[it]
			val food = stack?.item as? ItemFood ?: return@repeat
			
			ItemFoodBucket.addStatsToStack(bucket, food.func_150905_g(stack), food.func_150906_h(stack))
		}
		
		return bucket
	}
	
	override fun getRecipeSize() = 9
	
	override fun getRecipeOutput() = ItemStack(AlfheimItems.foodBucket)
}