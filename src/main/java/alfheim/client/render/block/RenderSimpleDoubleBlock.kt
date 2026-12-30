package alfheim.client.render.block

import alfheim.api.lib.LibRenderIDs
import alfheim.common.block.*
import alfheim.common.block.tile.TileDoubleCamo
import net.minecraft.client.renderer.RenderBlocks
import net.minecraftforge.client.ForgeHooksClient

object RenderSimpleDoubleBlock: RenderBlockDoubleCamo(LibRenderIDs.idSimpleDoubleBlock) {
	
	override fun renderBlock(rb: RenderBlocks, x: Int, y: Int, z: Int, meta: Int, tile: TileDoubleCamo): Boolean {
		val block = (tile.blockType ?: tile.getBlockType()) as BlockDoubleCamo
		
		BlockDoubleCamoSimple.skipSides.let { it.indices.forEach { side -> it[side] = !block.shouldSideBeRendered(rb.blockAccess, x, y, z, side) } }
		BlockDoubleCamoSimple.currentTopSide = block.topSide(if (tile.worldObj != null) tile.getBlockMetadata() else tile.blockMetadata)
		
		var did = false
		rb.setRenderBoundsFromBlock(block)
		
		val oldWorld = rb.blockAccess
		val wrapper = WorldWrapper(rb.blockAccess)
		rb.blockAccess = wrapper
		
		BlockDoubleCamoSimple.renderingTop = false
		wrapper.setOverride(x, y, z, tile.blockBottom, tile.blockBottomMeta)
		if (tile.blockBottom.canRenderInPass(ForgeHooksClient.getWorldRenderPass()))
			did = rb.renderStandardBlock(tile.blockBottom, x, y, z)
		
		BlockDoubleCamoSimple.renderingTop = true
		wrapper.setOverride(x, y, z, tile.blockTop, tile.blockTopMeta)
		if (tile.blockTop.canRenderInPass(ForgeHooksClient.getWorldRenderPass()))
			did = did or rb.renderStandardBlock(tile.blockTop, x, y, z)
		
		BlockDoubleCamoSimple.skipSides.fill(false)
		BlockDoubleCamoSimple.renderingTop = null
		rb.blockAccess = oldWorld
		
		return did
	}
}