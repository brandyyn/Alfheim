package alfheim.client.render.item

import alexsocol.asjlib.meta
import alfheim.api.lib.LibRenderIDs
import alfheim.common.block.tile.TileSecretGlass
import net.minecraft.item.ItemStack
import net.minecraftforge.client.IItemRenderer

object RenderItemSecretGlass: RenderItemDoubleCamo(LibRenderIDs.idSimpleDoubleBlock, { TileSecretGlass() }) {
	
	override fun renderItem(type: IItemRenderer.ItemRenderType?, stack: ItemStack, vararg data: Any?) {
		val prevMeta = stack.meta
		stack.meta = 3
		super.renderItem(type, stack, *data)
		stack.meta = prevMeta
	}
}