# Machiasirène

Mod Fabric pour Minecraft 26.4 qui ajoute des sirènes machiavéliques. Si l'une d'elles chante, fuyez !

![Les cinq sirènes](docs/sirenes.png)

## Les sirènes

Elles apparaissent là où vivent les poulpes : dans l'eau, près de la surface. Il n'y en a jamais deux à moins de 64 blocs l'une de l'autre.

1. Si une sirène vous voit à **10 blocs** ou moins, elle se met à chanter et vous êtes ralenti.
2. Vous avez **2 secondes** pour vous éloigner à plus de 10 blocs, ou vous cacher derrière un mur.
3. Sinon, vous êtes charmé : vous voilà **au fond de l'eau**, juste sous elle. Attention à la noyade !
4. Une sirène qui vous a charmé ne peut plus le refaire pendant **10 minutes**.

Rien ne protège de leur chant. Elles ignorent les joueurs en mode créatif. On peut les tuer, mais elles ne laissent aucun butin.

| Sirène | Cheveux | Queue | Peau |
| --- | --- | --- | --- |
| `black` | noirs | bleue | claire |
| `pink` | roses | violette | dorée |
| `kelp` | vert algue | turquoise | bleutée |
| `coral` | corail | dorée | brune |
| `blond` | blonds | rose | foncée |

L'apparence est tirée au hasard. Pour en choisir une : `/summon machiasirene:siren ~ ~ ~ {machiasirene_variant:"kelp"}`. Un œuf d'apparition se trouve dans l'inventaire créatif. Une sirène placée à moins de 64 blocs d'une autre disparaît aussitôt.

## Bon à savoir

- Le verre arrête son regard, comme un mur.
- La lenteur de Minecraft n'agit qu'à pied : elle ne ralentit ni la nage ni les bateaux.

## Installation

Il faut **Fabric Loader 0.20** ou plus récent et **Fabric API**, pour Minecraft **26.4**. Le mod ajoute une créature : il s'installe sur le client et, en multijoueur, aussi sur le serveur.

## Compilation

Il faut Java 25.

```sh
./gradlew build               # le jar est dans build/libs/
./gradlew runClientGameTest   # vérifie les règles dans un vrai jeu et prend des captures d'écran
```

## Textures et chant

Tout est créé par programme, sans partir d'aucun fichier du jeu : les textures par `tools/Textures.java`, le chant par `tools/Song.java`. La commande à lancer est en tête de chaque fichier.

## Licence

[CC0 1.0](LICENSE).
