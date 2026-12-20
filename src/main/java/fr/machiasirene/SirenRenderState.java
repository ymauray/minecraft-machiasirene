package fr.machiasirene;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Ce qu'il faut savoir d'une sirène pour la dessiner : son apparence et sa pose de chant. */
public class SirenRenderState extends LivingEntityRenderState {
	public SirenVariant variant = SirenVariant.BLACK;
	/** De 0 (elle nage) à 1 (elle chante). */
	public float singAmount;
}
