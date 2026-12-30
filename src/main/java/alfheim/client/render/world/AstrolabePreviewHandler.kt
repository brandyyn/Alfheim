package alfheim.client.render.world

import alexsocol.asjlib.*
import alexsocol.asjlib.math.Vector3
import alexsocol.patcher.handler.PlayerReachDistanceHandler
import alfheim.common.item.ItemAstrolabe
import cpw.mods.fml.common.eventhandler.SubscribeEvent
import net.minecraft.block.Block
import net.minecraft.client.renderer.entity.RenderManager
import net.minecraft.client.renderer.texture.TextureMap
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.init.Blocks
import net.minecraft.item.ItemStack
import net.minecraft.util.MovingObjectPosition.MovingObjectType
import net.minecraftforge.client.event.RenderWorldLastEvent
import org.lwjgl.opengl.GL11.*
import vazkii.botania.common.item.equipment.tool.ToolCommons

object AstrolabePreviewHandler {
	
	@SubscribeEvent
	fun onWorldRenderLast(e: RenderWorldLastEvent) {
		val world = mc.theWorld
		val playerEntities = world.playerEntities
		for (i in 0 until playerEntities.size) {
			val player = playerEntities[i] as EntityPlayer
			val currentStack = player.heldItem
			if (currentStack?.item !is ItemAstrolabe || ItemAstrolabe.getBlock(currentStack) === Blocks.air)
				continue
			
			renderPlayerLook(player, currentStack)
		}
	}
	
	private fun renderPlayerLook(player: EntityPlayer, stack: ItemStack) {
		val mop = ToolCommons.raytraceFromEntity(player.worldObj, player, true, PlayerReachDistanceHandler.getReachDistance(player)) ?: return
		if (mop.typeOfHit !== MovingObjectType.BLOCK) return
		
		val coords = ItemAstrolabe.getBlocksToPlace(stack, player, mop.blockX, mop.blockY, mop.blockZ, mop.sideHit)
		if (!ItemAstrolabe.hasBlocks(stack, player, coords.size)) return
		
		val block = ItemAstrolabe.getBlock(stack) ?: return
		val meta = ItemAstrolabe.getBlockMeta(stack)
		
		glPushMatrix()
		glDisable(GL_CULL_FACE)
		glEnable(GL_BLEND)
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)
		
		glColor4f(1f, 1f, 1f, 0.4f)
		
		for (coord in coords)
			renderBlockAt(block, meta, coord)
		
		glColor4f(1f, 1f, 1f, 1f)
		glDisable(GL_BLEND)
		glEnable(GL_CULL_FACE)
		glPopMatrix()
	}
	
	private fun renderBlockAt(block: Block, meta: Int, pos: Vector3) {
		glPushMatrix()
		glDisable(GL_DEPTH_TEST)
		
		glTranslated(pos.x + 0.5 - RenderManager.renderPosX, pos.y + 0.5 - RenderManager.renderPosY, pos.z + 0.5 - RenderManager.renderPosZ)
		mc.renderEngine.bindTexture(TextureMap.locationBlocksTexture)
		
		renderBlocks.useInventoryTint = false
		renderBlocks.renderBlockAsItem(block, meta, 1f)
		
		glEnable(GL_DEPTH_TEST)
		glPopMatrix()
	}
}