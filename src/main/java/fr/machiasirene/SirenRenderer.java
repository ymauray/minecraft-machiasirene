package fr.machiasirene;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Le rendu de la sirène : son modèle et la texture de sa variante. */
public class SirenRenderer extends MobRenderer<Siren, SirenRenderState, SirenModel> {
	public SirenRenderer(EntityRendererProvider.Context context) {
		super(context, new SirenModel(context.bakeLayer(SirenModel.LAYER)), 0.4F);
	}

	@Override
	public SirenRenderState createRenderState() {
		return new SirenRenderState();
	}

	@Override
	public void extractRenderState(Siren siren, SirenRenderState state, float partialTick) {
		super.extractRenderState(siren, state, partialTick);
		state.variant = siren.getVariant();
		state.singAmount = siren.getSingAmount(partialTick);
	}

	@Override
	public Identifier getTextureLocation(SirenRenderState state) {
		return state.variant.getTexture();
	}
}
