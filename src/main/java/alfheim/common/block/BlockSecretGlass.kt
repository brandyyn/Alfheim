package alfheim.common.block

import alfheim.api.lib.LibRenderIDs
import alfheim.common.block.tile.TileSecretGlass
import net.minecraft.block.BlockPistonBase
import net.minecraft.block.material.Material
import net.minecraft.entity.EntityLivingBase
import net.minecraft.item.ItemStack
import net.minecraft.world.*
import net.minecraftforge.common.util.ForgeDirection

class BlockSecretGlass: BlockDoubleCamoSimple(Material.glass) {
	
	init {
		setBlockName("SecretGlass")
		setLightOpacity(255)
		setStepSound(soundTypeGlass)
	}
	
	override fun onBlockPlacedBy(world: World, x: Int, y: Int, z: Int, placer: EntityLivingBase, stack: ItemStack) {
		super.onBlockPlacedBy(world, x, y, z, placer, stack)
		world.setBlockMetadataWithNotify(x, y, z, BlockPistonBase.determineOrientation(world, x, y, z, placer), 2)
	}
	
	override fun isSideSolid(world: IBlockAccess?, x: Int, y: Int, z: Int, side: ForgeDirection?) = true
	override fun topSide(meta: Int) = meta
	override fun getRenderType() = LibRenderIDs.idSimpleDoubleBlock
	override fun createNewTileEntity(world: World?, meta: Int) = TileSecretGlass()
}
