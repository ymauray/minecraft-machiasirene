package fr.machiasirene;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;

/** Le rendu de la flèche de roche : le modèle des flèches du jeu, avec sa propre texture. */
public class RockArrowRenderer extends ArrowRenderer<RockArrow, ArrowRenderState> {
	private static final Identifier TEXTURE = Machiasirene.id("textures/entity/rock_arrow.png");

	public RockArrowRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected Identifier getTextureLocation(ArrowRenderState state) {
		return TEXTURE;
	}

	@Override
	public ArrowRenderState createRenderState() {
		return new ArrowRenderState();
	}
}
