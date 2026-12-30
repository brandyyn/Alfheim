package alfheim.common.core.asm.hook

import alfheim.common.block.BlockDoubleCamoSimple
import gloomyfolken.hooklib.asm.Hook
import gloomyfolken.hooklib.asm.ReturnCondition
import net.minecraft.block.Block
import net.minecraft.client.renderer.RenderBlocks
import net.minecraft.util.IIcon

object BlockDoubleCamoSimpleHacks {

	@JvmStatic
	@Hook(returnCondition = ReturnCondition.ON_TRUE)
	fun renderFaceYNeg(rb: RenderBlocks, block: Block?, x: Double, y: Double, z: Double, icon: IIcon?): Boolean {
		val render = BlockDoubleCamoSimple.renderingTop ?: return false
		if (BlockDoubleCamoSimple.skipSides[1]) return true
		
		when (render) {
			true  -> if (BlockDoubleCamoSimple.currentTopSide != 0) return true
			false -> if (BlockDoubleCamoSimple.currentTopSide == 0) return true
		}
		
		return false
	}

	@JvmStatic
	@Hook(returnCondition = ReturnCondition.ON_TRUE)
	fun renderFaceYPos(rb: RenderBlocks, block: Block?, x: Double, y: Double, z: Double, icon: IIcon?): Boolean {
		val render = BlockDoubleCamoSimple.renderingTop ?: return false
		if (BlockDoubleCamoSimple.skipSides[0]) return true
		
		when (render) {
			true  -> if (BlockDoubleCamoSimple.currentTopSide != 1) return true
			false -> if (BlockDoubleCamoSimple.currentTopSide == 1) return true
		}
		
		return false
	}

	@JvmStatic
	@Hook(returnCondition = ReturnCondition.ON_TRUE)
	fun renderFaceZNeg(rb: RenderBlocks, block: Block?, x: Double, y: Double, z: Double, icon: IIcon?): Boolean {
		val render = BlockDoubleCamoSimple.renderingTop ?: return false
		if (BlockDoubleCamoSimple.skipSides[3]) return true
		
		when (render) {
			true  -> if (BlockDoubleCamoSimple.currentTopSide != 2) return true
			false -> if (BlockDoubleCamoSimple.currentTopSide == 2) return true
		}
		
		return false
	}

	@JvmStatic
	@Hook(returnCondition = ReturnCondition.ON_TRUE)
	fun renderFaceZPos(rb: RenderBlocks, block: Block?, x: Double, y: Double, z: Double, icon: IIcon?): Boolean {
		val render = BlockDoubleCamoSimple.renderingTop ?: return false
		if (BlockDoubleCamoSimple.skipSides[2]) return true
		
		when (render) {
			true  -> if (BlockDoubleCamoSimple.currentTopSide != 3) return true
			false -> if (BlockDoubleCamoSimple.currentTopSide == 3) return true
		}
		
		return false
	}

	@JvmStatic
	@Hook(returnCondition = ReturnCondition.ON_TRUE)
	fun renderFaceXNeg(rb: RenderBlocks, block: Block?, x: Double, y: Double, z: Double, icon: IIcon?): Boolean {
		val render = BlockDoubleCamoSimple.renderingTop ?: return false
		if (BlockDoubleCamoSimple.skipSides[5]) return true
		
		when (render) {
			true  -> if (BlockDoubleCamoSimple.currentTopSide != 4) return true
			false -> if (BlockDoubleCamoSimple.currentTopSide == 4) return true
		}
		
		return false
	}

	@JvmStatic
	@Hook(returnCondition = ReturnCondition.ON_TRUE)
	fun renderFaceXPos(rb: RenderBlocks, block: Block?, x: Double, y: Double, z: Double, icon: IIcon?): Boolean {
		val render = BlockDoubleCamoSimple.renderingTop ?: return false
		if (BlockDoubleCamoSimple.skipSides[4]) return true
		
		when (render) {
			true  -> if (BlockDoubleCamoSimple.currentTopSide != 5) return true
			false -> if (BlockDoubleCamoSimple.currentTopSide == 5) return true
		}
		
		return false
	}
}