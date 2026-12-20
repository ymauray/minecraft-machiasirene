package fr.machiasirene;

import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

/**
 * Les cinq sirènes. Chacune a sa texture, {@code textures/entity/siren/<nom>.png}, dessinée par
 * {@code tools/Textures.java}. Une sauvegarde retient le nom : ne pas renommer une variante.
 */
public enum SirenVariant {
	/** Cheveux noirs, queue bleue, peau claire. */
	BLACK("black"),
	/** Cheveux roses, queue violette, peau dorée. */
	PINK("pink"),
	/** Cheveux vert algue, queue turquoise, peau bleutée. */
	KELP("kelp"),
	/** Cheveux corail, queue dorée, peau brune. */
	CORAL("coral"),
	/** Cheveux blonds, queue rose, peau foncée. */
	BLOND("blond");

	private final String name;
	private final Identifier texture;

	SirenVariant(String name) {
		this.name = name;
		this.texture = Machiasirene.id("textures/entity/siren/" + name + ".png");
	}

	/** Le nom enregistré dans la sauvegarde. */
	public String getName() {
		return name;
	}

	public Identifier getTexture() {
		return texture;
	}

	/** La variante de ce rang (donnée reçue du serveur), ou la première si le rang est inconnu. */
	static SirenVariant byOrdinal(int ordinal) {
		return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : BLACK;
	}

	/** La variante de ce nom (sauvegarde, commande), ou la première si le nom est inconnu. */
	static SirenVariant byName(String name) {
		for (SirenVariant variant : values()) {
			if (variant.name.equals(name)) {
				return variant;
			}
		}
		return BLACK;
	}

	/** Une variante au hasard, toutes aussi fréquentes. */
	static SirenVariant random(RandomSource random) {
		return values()[random.nextInt(values().length)];
	}
}
