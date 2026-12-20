# Machiasirène

[![CI](https://github.com/ymauray/minecraft-machiasirene/actions/workflows/ci.yml/badge.svg)](https://github.com/ymauray/minecraft-machiasirene/actions/workflows/ci.yml)
[![Licence : CC0 1.0](https://img.shields.io/badge/licence-CC0%201.0-blue)](LICENSE)

Mod Fabric pour Minecraft 26.4 qui ajoute des sirènes machiavéliques. Si l'une d'elles chante, fuyez !

![Les cinq sirènes](docs/galerie/sirenes.jpg)

## Les sirènes

Elles apparaissent là où vivent les poulpes : dans l'eau, près de la surface. Il n'y en a jamais deux à moins de 64 blocs l'une de l'autre.

1. Si une sirène vous voit à **10 blocs** ou moins, elle se met à chanter et vous êtes ralenti.
2. Vous avez **2 secondes** pour vous éloigner à plus de 10 blocs, ou vous cacher derrière un mur.
3. Sinon, vous êtes charmé : vous voilà **au fond de l'eau**, juste sous elle. Attention à la noyade !
4. Une sirène qui vous a charmé ne peut plus le refaire pendant **10 minutes**.

Rien ne protège de leur chant. Elles ignorent les joueurs en mode créatif.

| Sirène | Cheveux | Queue | Peau |
| --- | --- | --- | --- |
| `black` | noirs | bleue | claire |
| `pink` | roses | violette | dorée |
| `kelp` | vert algue | turquoise | bleutée |
| `coral` | corail | dorée | brune |
| `blond` | blonds | rose | foncée |

L'apparence est tirée au hasard. Pour en choisir une : `/summon machiasirene:siren ~ ~ ~ {machiasirene_variant:"kelp"}`. Un œuf d'apparition se trouve dans l'inventaire créatif. Une sirène placée à moins de 64 blocs d'une autre disparaît aussitôt.

## Les vaincre

Seule une **flèche de roche** blesse une sirène : il en faut quatre. Épées, flèches ordinaires, lave ou noyade ne lui font rien. Ces flèches se tirent à l'arc, à l'arbalète ou au distributeur, et filent sous l'eau sans ralentir. Contre les autres créatures, ce sont des flèches ordinaires.

| Objet | Recette |
| --- | --- |
| 4 flèches de roche | Une roche en haut, à gauche et à droite de la grille, un bâton au centre et un en bas |
| Médaillon de respiration aquatique | Une ficelle au-dessus d'une écaille de sirène |

La roche s'obtient en cuisant des pierres au four.

Une sirène vaincue laisse une vieille chaussure, parfaitement inutile. Une fois sur dix, elle laisse à la place une **écaille de sirène**.

## Le médaillon

Il se porte à la place du plastron et permet de respirer sous l'eau. Il a **10 charges** et en perd une chaque fois que vous ressortez la tête de l'eau. Un plongeon de moins d'une seconde et demie, trop court pour perdre une bulle d'air, ne coûte rien. La dernière charge perdue, il se brise. Il n'empêche pas d'être charmé.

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

## Contribuer

Les contributions sont les bienvenues : voir [CONTRIBUTING.md](CONTRIBUTING.md). Pour une question ou une idée, passez par les [Discussions](https://github.com/ymauray/minecraft-machiasirene/discussions).

## Licence

[CC0 1.0](LICENSE).
