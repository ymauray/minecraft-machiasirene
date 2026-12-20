# Fiche Modrinth

Tout ce qu'il faut recopier pour créer la page du mod. La description est dans [modrinth.md](modrinth.md).

## Avant de soumettre

- [ ] Jouer en survie quelques heures : les sirènes ne sont ni trop rares ni trop envahissantes.
- [ ] Jouer sur un serveur dédié, à deux joueurs ou plus.
- [ ] Écouter le chant en situation : volume, durée, répétition.
- [ ] Voir une sirène nager et la toucher à l'arc.
- [ ] Si le jeu a changé de version entre-temps, porter le mod et publier une nouvelle version.

## Projet

| Champ | Valeur |
| --- | --- |
| Nom | Machiasirène |
| Adresse | `machiasirene` (à vérifier : elle peut être prise) |
| Résumé | Wicked sirens haunt the sea: when one sings, you have two seconds to flee before she drags you to the bottom. Fight back with rock arrows. |
| Icône | `docs/icon-512.png` |
| Catégories | Mobs, Adventure, Equipment |
| Environnement | client et serveur, obligatoire des deux côtés |
| Licence | CC0-1.0 |
| Code source | https://github.com/ymauray/minecraft-machiasirene |
| Tickets | https://github.com/ymauray/minecraft-machiasirene/issues |
| Monétisation | désactivée |
| Contenu généré par IA | oui, type Code : « Vibe coded with Claude » |

## Galerie

| Image | Titre | Description |
| --- | --- | --- |
| `docs/galerie/sirenes.jpg` (image principale) | The five sirens | Five sisters, one crown each, no mercy. |
| `docs/galerie/chant.jpg` | The song | Two seconds left to flee! |
| `docs/galerie/medaillon.jpg` | The medallion | Made from a siren scale, good for ten dives. |

Pour les refaire : `MACHIASIRENE_GALERIE=1 ./gradlew runClientGameTest`, puis les reprendre dans `build/run/clientGameTest/screenshots/`.

## Première version

| Champ | Valeur |
| --- | --- |
| Fichier | `machiasirene-1.1.0+26.4.jar` de la [release](https://github.com/ymauray/minecraft-machiasirene/releases/tag/v1.1.0), pas le `-sources` |
| Numéro | `1.1.0+26.4` |
| Canal | Release |
| Minecraft | 26.4 et 26.4.1 |
| Chargeur | Fabric |
| Dépendance | Fabric API, obligatoire |

Journal : First release on Modrinth: five sirens and their song, rock arrows, old shoes, siren scales and the water breathing medallion.
