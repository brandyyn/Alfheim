package alfheim.common.lexicon.page

import alexsocol.asjlib.F
import alexsocol.asjlib.render.ASJRenderHelper
import cpw.mods.fml.relauncher.*
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Gui
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11.glColor4f
import vazkii.botania.api.internal.IGuiLexiconEntry
import vazkii.botania.api.lexicon.LexiconPage
import vazkii.botania.common.lexicon.page.PageText

class PageImageSized(unlocalizedName: String, resource: String, val w: Int, val h: Int): LexiconPage(unlocalizedName) {
	
	var resource = ResourceLocation(resource)
	
	@SideOnly(Side.CLIENT)
	override fun renderScreen(gui: IGuiLexiconEntry, mx: Int, my: Int) {
		ASJRenderHelper.setBlend()
		glColor4f(1f, 1f, 1f, 1f)
		Minecraft.getMinecraft().renderEngine.bindTexture(resource)
		Gui.func_146110_a(gui.left + 16, gui.top + 16, 0f, 0f, w, h, w.F, h.F)
		ASJRenderHelper.discard()
		PageText.renderText(gui.left + 16, gui.top + gui.height - 40, gui.width - 30, gui.height, getUnlocalizedName())
	}
}