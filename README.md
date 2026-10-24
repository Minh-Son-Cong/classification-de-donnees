##SAÉ 3.02 – Classification##

1. Présentation du projet

Ce projet consiste à développer une application permettant de charger et d'afficher des données à partir de fichiers CSV. Le but est de pouvoir visualiser ces données sous forme de nuages de points et de classer de nouvelles données dans une catégorie.

L'application est développée dans le cadre de la SAÉ 3.02 du BUT Informatique, en deuxième année.

2. Fonctionnalités du projet

L'application permet de :

- Charger un jeu de données depuis un fichier CSV.

- Afficher les données sous forme de nuage de points.

- Choisir les attributs utilisés pour les axes du graphique.

- Ouvrir plusieurs vues du nuage de points avec des axes différents.

- Distinguer les catégories grâce à des couleurs et des formes différentes.

- Cliquer sur un point pour afficher les informations de la donnée.

- Ajouter un nouveau point en saisissant ses valeurs.

- Attribuer une catégorie aléatoire au nouveau point et l'afficher sur le graphique.

- Charger un autre jeu de données sans conserver les points ajoutés précédemment.

3. Fonctionnement du projet

Au lancement de l'application, l'utilisateur charge un fichier CSV contenant les données à étudier. L'application récupère les attributs et les catégories, puis affiche les données dans un nuage de points.

Les axes du graphique correspondent au départ aux deux premiers attributs du fichier. L'utilisateur peut ensuite choisir d'autres attributs pour modifier la projection. Il peut également ouvrir plusieurs vues afin de visualiser les données de différentes manières.

Chaque catégorie est représentée par une couleur et une forme particulière. Lorsqu'un utilisateur clique sur un point, les valeurs de ses attributs ainsi que sa catégorie sont affichées.

L'utilisateur peut aussi ajouter une nouvelle donnée en saisissant les valeurs de ses attributs. Pour le premier jalon, une catégorie lui est attribuée aléatoirement. Le nouveau point apparaît ensuite sur les différentes vues du graphique, avec une apparence permettant de le distinguer des données initiales.

Enfin, l'utilisateur peut charger un autre fichier CSV pour travailler sur un nouveau jeu de données.

4. Répartition des tâches

Les tâches ont été réparties entre les membres du groupe de la manière suivante :

Modèle (Model) : Charles et Yeltaz

Tests : Adeyemi

Contrôleur (Controller) : Mihn

Vues (View) : Ade, Mihn et Yeltaz.