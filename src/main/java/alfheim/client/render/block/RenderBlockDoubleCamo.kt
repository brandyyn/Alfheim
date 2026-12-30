package alfheim.client.render.block

import alexsocol.asjlib.*
import alfheim.common.block.tile.TileDoubleCamo
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler
import net.minecraft.block.Block
import net.minecraft.client.renderer.*
import net.minecraft.world.*
import net.minecraftforge.client.ForgeHooksClient

abstract class RenderBlockDoubleCamo(val id: Int): ISimpleBlockRenderingHandler {
	
	override fun renderWorldBlock(world: IBlockAccess, x: Int, y: Int, z: Int, block: Block, modelId: Int, rb: RenderBlocks): Boolean {
		val tile = world.getTileEntity(x, y, z) as? TileDoubleCamo ?: return false
		
		return try {
			renderBlock(rb, x, y, z, world.getBlockMetadata(x, y, z), tile)
		} catch (_: Throwable) {
			false
		}
	}
	
	override fun renderInventoryBlock(block: Block, meta: Int, modelID: Int, rb: RenderBlocks) = Unit
	
	fun renderIfPossiblePreservingBounds(x: Int, y: Int, z: Int, block: Block, meta: Int, render: (Block) -> Boolean): Boolean {
		if (!block.canRenderInPass(ForgeHooksClient.getWorldRenderPass())) return false
		
		val i = block.blockBoundsMinX
		val j = block.blockBoundsMinY
		val k = block.blockBoundsMinZ
		val l = block.blockBoundsMaxX
		val m = block.blockBoundsMaxY
		val n = block.blockBoundsMaxZ
		
		val result = render(block)
		
		block.setBlockBounds(i, j, k, l, m, n)
		
		return result
	}
	
	protected fun Block.setBlockBounds(minX: Double, minY: Double, minZ: Double, maxX: Double, maxY: Double, maxZ: Double) {
		setBlockBounds(minX.F, minY.F, minZ.F, maxX.F, maxY.F, maxZ.F)
	}
	
	abstract fun renderBlock(rb: RenderBlocks, x: Int, y: Int, z: Int, meta: Int, tile: TileDoubleCamo): Boolean
	override fun shouldRender3DInInventory(modelId: Int) = false
	override fun getRenderId() = id
}
