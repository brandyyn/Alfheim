package alfheim.client.render.block

import alfheim.api.lib.LibRenderIDs
import alfheim.common.block.BlockTable
import alfheim.common.block.WorldWrapper
import alfheim.common.block.tile.TileDoubleCamo
import net.minecraft.client.renderer.RenderBlocks

object RenderBlockTable: RenderBlockDoubleCamo(LibRenderIDs.idTable) {
	
	override fun renderBlock(rb: RenderBlocks, x: Int, y: Int, z: Int, meta: Int, tile: TileDoubleCamo): Boolean {
		val offset = 0.001f
		
		val standFree = rb.blockAccess.getBlock(x + 1, y, z) is BlockTable &&
		                rb.blockAccess.getBlock(x - 1, y, z) is BlockTable ||
		                rb.blockAccess.getBlock(x, y, z + 1) is BlockTable &&
		                rb.blockAccess.getBlock(x, y, z - 1) is BlockTable
		
		var did = false

		val oldWorld = rb.blockAccess
		val wrapper = WorldWrapper(rb.blockAccess)
		rb.blockAccess = wrapper
		
		if (!standFree) {
			wrapper.setOverride(x, y, z, tile.blockBottom, tile.blockBottomMeta)
			did = renderIfPossiblePreservingBounds(x, y, z, tile.blockBottom, tile.blockBottomMeta) {
				it.setBlockBounds(6f / 16, 0f, 6f / 16, 10f / 16, 0.75f + offset, 10f / 16)
				rb.setRenderBoundsFromBlock(it)
				rb.renderStandardBlock(it, x, y, z)
			}
		}
		
		wrapper.setOverride(x, y, z, tile.blockTop, tile.blockTopMeta)
		did = did or renderIfPossiblePreservingBounds(x, y, z, tile.blockTop, tile.blockTopMeta) {
			it.setBlockBounds(offset, 0.75f, offset, 1 - offset, 1f, 1 - offset)
			rb.setRenderBoundsFromBlock(it)
			rb.renderStandardBlock(it, x, y, z)
		}
		
		rb.blockAccess = oldWorld
		
		return did
	}
}
