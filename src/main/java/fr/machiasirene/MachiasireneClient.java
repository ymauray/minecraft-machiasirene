package fr.machiasirene;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

/** Point d'entrée côté client : le modèle de la sirène, et le rendu de la sirène et de la flèche de roche. */
public class MachiasireneClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(SirenModel.LAYER, SirenModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Machiasirene.SIREN, SirenRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Machiasirene.ROCK_ARROW, RockArrowRenderer::new);
	}
}
