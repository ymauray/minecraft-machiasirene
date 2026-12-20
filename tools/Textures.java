import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Dessine toutes les textures du mod, sans partir d'aucune image du jeu : les cinq sirènes (128 × 64),
 * les objets (16 × 16), la flèche en vol, le médaillon porté et l'icône. Le découpage suit {@code SirenModel} (texOffs de chaque boîte).
 *
 * Usage : java tools/Textures.java src/main/resources/assets/machiasirene [docs]
 * Avec le second argument, écrit aussi l'icône en 512 × 512 dans ce dossier (icon-512.png).
 */
public class Textures {
	/** Nom, cheveux, queue, peau. Les noms sont ceux de SirenVariant. */
	record Look(String name, int hair, int tail, int skin) {}

	static final Look[] LOOKS = {
			new Look("black", 0x33303f, 0x3574d6, 0xf6cfb2),
			new Look("pink", 0xf288bd, 0x8e62d9, 0xdca274),
			new Look("kelp", 0x3f9d62, 0x1fb8a8, 0x9fd6d8),
			new Look("coral", 0xf0654e, 0xe3a52f, 0x9a623f),
			new Look("blond", 0xf2c650, 0xec6fa5, 0x65402c),
	};
	static final int PEARL = 0xfff3e2;
	static final int GOLD = 0xffd45e;
	/** Pixel transparent. */
	static final int NONE = -1;

	enum Face { TOP, BOTTOM, SIDE, FRONT, BACK }

	/** La couleur d'un pixel (i, j) d'une face de w × h pixels, ou NONE. */
	interface Painter {
		int color(Face face, int i, int j, int w, int h);
	}

	public static void main(String[] args) throws Exception {
		File assets = new File(args[0]);
		for (Look look : LOOKS) {
			write(siren(look), new File(assets, "textures/entity/siren/" + look.name() + ".png"));
		}
		write(egg(), new File(assets, "textures/item/siren_spawn_egg.png"));
		write(sprite(ROCK_ARROW), new File(assets, "textures/item/rock_arrow.png"));
		write(sprite(OLD_SHOE), new File(assets, "textures/item/old_shoe.png"));
		write(sprite(SIREN_SCALE), new File(assets, "textures/item/siren_scale.png"));
		write(sprite(MEDALLION), new File(assets, "textures/item/siren_medallion.png"));
		write(flyingArrow(), new File(assets, "textures/entity/rock_arrow.png"));
		write(wornMedallion(), new File(assets, "textures/entity/equipment/humanoid/siren_medallion.png"));
		write(wornMedallion(), new File(assets, "textures/entity/equipment/humanoid_baby/siren_medallion.png"));
		BufferedImage portrait = portrait(siren(LOOKS[2]));
		write(scale(portrait, 8), new File(assets, "icon.png"));
		if (args.length > 1) {
			write(scale(portrait, 32), new File(args[1], "icon-512.png"));
		}
	}

	// ---------------------------------------------------------------- sirène

	static BufferedImage siren(Look look) {
		BufferedImage img = new BufferedImage(128, 64, BufferedImage.TYPE_INT_ARGB);
		Painter skin = (f, i, j, w, h) -> shade(look.skin(), (noise(i * 7 + j * 13) - 0.5) * 0.07);
		Painter hair = (f, i, j, w, h) -> shade(look.hair(), (i % 3 == 0 ? -0.16 : i % 3 == 1 ? 0.1 : 0) + (noise(i + j * 5) - 0.5) * 0.08);
		Painter sleeve = scales(look.tail(), 0.3);
		Painter fin = (f, i, j, w, h) -> shade(look.tail(), 0.28 + (i % 2 != 0 ? 0.18 : -0.08) + (double) j / h * 0.2);

		box(img, 0, 0, 8, 8, 8, (f, i, j, w, h) -> f == Face.FRONT ? face(look, skin, i, j) : skin.color(f, i, j, w, h));
		box(img, 46, 12, 2, 2, 0, (f, i, j, w, h) -> j == 0 ? 0x7d2436 : 0xe98088); // bouche ouverte
		box(img, 46, 0, 9, 2, 9, hair);
		box(img, 82, 0, 9, 9, 2, hair);
		box(img, 32, 0, 1, 10, 6, hair);
		box(img, 52, 12, 4, 2, 1, hair);
		box(img, 64, 12, 2, 1, 1, hair);
		box(img, 0, 16, 9, 8, 2, hair);
		box(img, 22, 16, 7, 6, 2, (f, i, j, w, h) ->
				(f == Face.FRONT || f == Face.BACK) && j == h - 1 && i % 3 == 2 ? NONE : hair.color(f, i, j, w, h));
		// Diadème de perles, coquillage et étoile de mer.
		box(img, 72, 12, 9, 1, 1, (f, i, j, w, h) -> i % 2 != 0 ? PEARL : GOLD);
		box(img, 112, 22, 5, 3, 1, (f, i, j, w, h) ->
				(f == Face.FRONT || f == Face.BACK) && j != 1 && (i == 0 || i == 4) ? NONE : i % 2 != 0 ? 0xff9d88 : 0xffd9cf);
		box(img, 22, 30, 1, 3, 3, (f, i, j, w, h) -> f == Face.SIDE && i != 1 && j != 1 ? NONE : 0xffb02e);
		// Haut en écailles montant jusqu'au cou, pendentif et ceinture de perles.
		box(img, 104, 0, 8, 10, 4, (f, i, j, w, h) -> {
			if (f == Face.TOP || j == 0 && (f == Face.FRONT || f == Face.BACK) && i > 1 && i < 6) {
				return skin.color(f, i, j, w, h);
			}
			if (j == h - 1 && f != Face.BOTTOM) {
				return i % 2 != 0 ? PEARL : GOLD;
			}
			return j == 1 && f == Face.FRONT && (i == 3 || i == 4) ? GOLD : sleeve.color(f, i, j, w, h);
		});
		box(img, 40, 16, 3, 11, 3, (f, i, j, w, h) -> f == Face.TOP || f != Face.BOTTOM && j < 3 ? sleeve.color(f, i, j, w, h)
				: f != Face.BOTTOM && j == 8 ? (i % 2 != 0 ? PEARL : GOLD) : skin.color(f, i, j, w, h));
		// La queue, de plus en plus sombre, et ses nageoires.
		box(img, 52, 16, 8, 5, 5, scales(look.tail(), 0));
		box(img, 78, 16, 6, 5, 4, scales(look.tail(), -0.04));
		box(img, 98, 16, 4, 5, 3, scales(look.tail(), -0.08));
		box(img, 112, 16, 2, 3, 2, scales(look.tail(), -0.12));
		box(img, 0, 30, 1, 5, 4, fin);
		box(img, 10, 30, 5, 10, 1, (f, i, j, w, h) ->
				(f == Face.FRONT || f == Face.BACK) && (j == h - 1 && i % 2 == 0 || j == 0 && (i == 0 || i == 4)) ? NONE : fin.color(f, i, j, w, h));
		return img;
	}

	/** Le visage : grands yeux verts, joues roses et bouche fermée. */
	static int face(Look look, Painter skin, int i, int j) {
		if (j == 3 && (i == 1 || i == 6)) {
			return shade(look.skin(), -0.3);
		}
		if ((j == 4 || j == 5) && (i == 1 || i == 6)) {
			return j == 4 ? 0xffffff : 0xeafcff;
		}
		if ((j == 4 || j == 5) && (i == 2 || i == 5)) {
			return j == 4 ? 0x12444f : 0x2b9aa6;
		}
		if (j == 6 && (i == 0 || i == 7)) {
			return 0xf79a95;
		}
		return j == 6 && (i == 3 || i == 4) ? 0xd9606a : skin.color(Face.FRONT, i, j, 8, 8);
	}

	/** Des écailles en damier décalé, éclaircies de {@code offset}. */
	static Painter scales(int color, double offset) {
		return (f, i, j, w, h) -> shade(color, offset + ((i + (j >> 1)) % 2 != 0 ? (j % 2 != 0 ? 0.2 : 0.06) : (j % 2 != 0 ? -0.06 : -0.18)));
	}

	// ---------------------------------------------------------------- objets

	/** Les couleurs des dessins ci-dessous, une lettre chacune ; le point est transparent. */
	static final Map<Character, Integer> PALETTE = Map.ofEntries(
			Map.entry('k', 0x3c3c42), Map.entry('g', 0x6f6f76), Map.entry('G', 0x8f8f96), Map.entry('w', 0xb9b9c0),   // roche
			Map.entry('b', 0x5a3d1e), Map.entry('B', 0x8a6233),                                                       // bâton
			Map.entry('d', 0x2e1d12), Map.entry('m', 0x59391f), Map.entry('M', 0x7a5230), Map.entry('L', 0x9b7148),   // cuir
			Map.entry('y', 0xcdbb8a), Map.entry('v', 0x5f7d3a),                                                       // lacet, algue
			Map.entry('t', 0x0f5f63), Map.entry('T', 0x1fb8a8), Map.entry('c', 0x6fe0cf), Map.entry('C', 0xd4fff5),   // écaille
			Map.entry('p', 0xec6fa5), Map.entry('s', 0xd8d2c4), Map.entry('S', 0xf5f1e6),                             // reflet, ficelle
			Map.entry('o', 0xb9832a), Map.entry('O', GOLD));

	static final String ROCK_ARROW = """
			...........kkkk.
			..........kGwwk.
			.........kgGGwk.
			.........kgggGk.
			.........bkggk..
			........bBbkk...
			.......bBb......
			......bBb.......
			.....bBb........
			....bBb.........
			.kkbBb..........
			kGkBb...........
			kwGkk...........
			kGwGk...........
			.kkk............
			................""";
	static final String OLD_SHOE = """
			................
			..dddddd........
			.dLMMMMMd.......
			.dLMmmmMd.......
			.dMMMMyMd.......
			.dLMMyMMd.......
			.dMMMMyMd.......
			.dLMMyMMdd......
			.dMMMMyMMMddd...
			.dLMMMMyMMMMLdd.
			.dMmmMMMMvMMMd..
			.dMmMMMMvMMMd.d.
			.dMMMMMMMvMMMMLd
			.ddddddddddddddd
			.gkgkgkgkgkgkgk.
			................""";
	static final String SIREN_SCALE = """
			................
			......tttt......
			....ttTTTTtt....
			...tTTccccTTt...
			..tTcccCCcccTt..
			..tTcCCCcccTTt..
			..tTccCccTcpTt..
			..tTTccccTppTt..
			..tTcTccTcpTTt..
			...tTcTTccTTt...
			...tTTccTcTTt...
			....tTTccTTt....
			.....tTTTTt.....
			......tTTt......
			.......tt.......
			................""";
	static final String MEDALLION = """
			....ssSSSSss....
			...s........s...
			..s..........s..
			..S..........S..
			..S..........S..
			..s..........s..
			...s........s...
			....sS....Ss....
			.....oOOOOo.....
			....oOTccTOo....
			....oTcCCcTo....
			....oTcCcpTo....
			....oTTcpTTo....
			....oOTTTTOo....
			.....oOTTOo.....
			......oooo......""";

	/** Un objet dessiné lettre par lettre avec la palette. */
	static BufferedImage sprite(String drawing) {
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		String[] rows = drawing.split("\n");
		for (int j = 0; j < 16; j++) {
			for (int i = 0; i < 16; i++) {
				if (rows[j].charAt(i) != '.') {
					set(img, i, j, PALETTE.get(rows[j].charAt(i)));
				}
			}
		}
		return img;
	}

	/** La flèche en vol (32 × 32) : le fût et ses ailettes de pierre, la pointe à droite, puis l'arrière vu de face. */
	static BufferedImage flyingArrow() {
		BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
		String[] side = {"www..........kk.", "gGw.........kGGk", "kbBBBBBBBBBBgGGw", "gGw.........kggk", "www..........kk."};
		for (int j = 0; j < 5; j++) {
			for (int i = 0; i < 16; i++) {
				if (side[j].charAt(i) != '.') {
					int color = PALETTE.get(side[j].charAt(i));
					set(img, i, j, color);
					set(img, 31 - i, j, color);
				}
			}
			for (int x = 0; x <= 5; x += 5) { // une croix de pierre
				set(img, x + 2, 5 + j, j == 2 ? 0x5a3d1e : 0x8f8f96);
				set(img, x + j, 7, j == 2 ? 0x5a3d1e : 0x8f8f96);
			}
		}
		return img;
	}

	/** Le médaillon porté (64 × 32) : une ficelle autour du cou et l'écaille sur la poitrine, le reste transparent. */
	static BufferedImage wornMedallion() {
		BufferedImage img = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
		String[] front = {"S......S", ".s....s.", "..S..S..", "..oOOo..", "..OCcO..", "..oTpo..", "...oo..."};
		for (int j = 0; j < front.length; j++) {
			for (int i = 0; i < 8; i++) {
				if (front[j].charAt(i) != '.') {
					set(img, 20 + i, 20 + j, PALETTE.get(front[j].charAt(i)));
				}
			}
		}
		for (int j = 0; j < 4; j++) { // sur les épaules
			set(img, 20, 16 + j, 0xd8d2c4);
			set(img, 27, 16 + j, 0xd8d2c4);
		}
		for (int i = 0; i < 8; i++) { // dans la nuque
			set(img, 32 + i, 20, i % 2 == 0 ? 0xd8d2c4 : 0xf5f1e6);
		}
		return img;
	}

	/** Un œuf turquoise à écailles, avec une petite nageoire rose. */
	static BufferedImage egg() {
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		int[] half = {0, 2, 3, 4, 4, 5, 5, 6, 6, 6, 6, 5, 4, 3, 0, 0}; // demi-largeur de chaque ligne
		for (int j = 1; j < 14; j++) {
			for (int i = 8 - half[j]; i < 8 + half[j]; i++) {
				boolean edge = i == 8 - half[j] || i == 7 + half[j] || j == 1 || j == 13;
				boolean fin = j >= 6 && j <= 10 && Math.abs(i - 7.5) < (j - 5) && (i + j) % 3 != 0;
				int color = fin ? shade(0xec6fa5, (10 - j) * 0.08) : shade(0x1fb8a8, (i + (j >> 1)) % 2 != 0 ? 0.18 : -0.05);
				set(img, i, j + 1, edge ? shade(color, -0.35) : color);
			}
		}
		return img;
	}

	/** L'icône : le visage de la sirène, ses cheveux et son diadème, sur fond de lagon. */
	static BufferedImage portrait(BufferedImage siren) {
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		for (int j = 0; j < 16; j++) {
			for (int i = 0; i < 16; i++) {
				set(img, i, j, shade(0x2fb6c4, 0.3 - j * 0.05));
			}
		}
		for (int j = 4; j < 16; j++) {
			for (int i = 3; i < 13; i++) {
				img.setRGB(i, j, siren.getRGB(84 + (i - 3) % 9, 2 + (j - 4) % 9));
			}
		}
		copy(siren, 8, 8, img, 4, 6, 8, 8);
		copy(siren, 53, 13, img, 4, 6, 4, 2);
		copy(siren, 65, 13, img, 10, 6, 2, 1);
		copy(siren, 73, 13, img, 4, 4, 8, 1);
		copy(siren, 113, 23, img, 6, 1, 5, 3);
		copy(siren, 108, 4, img, 4, 14, 8, 2);
		return img;
	}

	// ---------------------------------------------------------------- outils

	/** Peint les six faces d'une boîte, à la disposition habituelle des modèles du jeu. */
	static void box(BufferedImage img, int u, int v, int w, int h, int d, Painter painter) {
		face(img, u + d, v, w, d, Face.TOP, painter);
		face(img, u + d + w, v, w, d, Face.BOTTOM, painter);
		face(img, u, v + d, d, h, Face.SIDE, painter);
		face(img, u + d, v + d, w, h, Face.FRONT, painter);
		face(img, u + d + w, v + d, d, h, Face.SIDE, painter);
		face(img, u + 2 * d + w, v + d, w, h, Face.BACK, painter);
	}

	static void face(BufferedImage img, int x, int y, int w, int h, Face face, Painter painter) {
		for (int j = 0; j < h; j++) {
			for (int i = 0; i < w; i++) {
				int color = painter.color(face, i, j, w, h);
				if (color != NONE) {
					set(img, x + i, y + j, color);
				}
			}
		}
	}

	static void set(BufferedImage img, int x, int y, int rgb) {
		img.setRGB(x, y, 0xff000000 | rgb);
	}

	/** Recopie un morceau d'image, sans ses pixels transparents. */
	static void copy(BufferedImage from, int u, int v, BufferedImage to, int x, int y, int w, int h) {
		for (int j = 0; j < h; j++) {
			for (int i = 0; i < w; i++) {
				if (from.getRGB(u + i, v + j) >>> 24 != 0) {
					to.setRGB(x + i, y + j, from.getRGB(u + i, v + j));
				}
			}
		}
	}

	/** Éclaircit (positif) ou assombrit (négatif) une couleur. */
	static int shade(int rgb, double amount) {
		int result = 0;
		for (int shift = 16; shift >= 0; shift -= 8) {
			int c = rgb >> shift & 255;
			result |= Math.clamp(Math.round(amount > 0 ? c + (255 - c) * amount : c * (1 + amount)), 0, 255) << shift;
		}
		return result;
	}

	/** Un bruit de 0 à 1, toujours le même pour une même graine. */
	static double noise(double seed) {
		double x = Math.sin(seed * 127.1 + 11.7) * 43758.5;
		return x - Math.floor(x);
	}

	static BufferedImage scale(BufferedImage img, int factor) {
		BufferedImage out = new BufferedImage(img.getWidth() * factor, img.getHeight() * factor, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < out.getHeight(); y++) {
			for (int x = 0; x < out.getWidth(); x++) {
				out.setRGB(x, y, img.getRGB(x / factor, y / factor));
			}
		}
		return out;
	}

	static void write(BufferedImage img, File file) throws Exception {
		file.getParentFile().mkdirs();
		ImageIO.write(img, "png", file);
	}
}
