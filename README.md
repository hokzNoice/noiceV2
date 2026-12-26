# NC Cosmetics (Fabric, Minecraft 1.21.11)

## Obtenir le fichier .jar
**Sans rien installer (GitHub)**
1. Crée un dépôt GitHub et envoie tout le contenu de ce dossier, y compris le dossier caché `.github`.
2. Onglet **Actions**, attends la coche verte, puis télécharge l’artefact `nc-cosmetics`.

**Sur ton PC** : installe Java 21 et Gradle 9.2.1, puis lance `gradle build`. Le jar est dans `build/libs/` (prends celui sans `-sources`).

## Installer
Fabric Loader 0.18.1 ou plus + Fabric API, puis le jar dans le dossier `mods`.
Touche **Maj droite** : menu. Active « Cape » dans Options > Personnalisation de l’apparence.
Vue 3e personne (F5) pour voir ailes, auréole et couronne.

## Publier sur Modrinth / CurseForge
Loader : Fabric. Version : 1.21.11. Côté : client. Dépendance requise : Fabric API.

## Limites de la v1
Cape et effets visibles uniquement par toi. Ailes, auréole et couronne en 3D.
Reflet galaxie sur les objets et armures enchantés. Ciels simples (couleur et étoiles). Pas d’animations d’épée.
