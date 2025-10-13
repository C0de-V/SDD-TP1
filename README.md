# Application de gestion de ventes de chaussettes


## 1. Utilisation de Maven
### Maven:
Maven est un outil qui permet de gérer et de automatiser différentes étapes lors 
de la construction d'un logiciel. Il permet la compilation, l'exécution des test,l'assemblage des ficiers
et le déploiement du produit final


### Commandes Maven utiles

* Il faut se situer dans le répertoire du projet

**1. Compiler le projet :**

```bash
mvn clean compile
```

**2. Construire un projet :**
```bash
mvn package
```

**3. Exécuter les test  dans un projet (Pour le coup, on n'en a pas dans Hautlesbas) :**
```bash
mvn test
```

**4. Effacer les fichiers compilés (pour recompiler par la suite) :**
```bash
mvn clean
```




## 2. Exécution des services
L'application expose les services suivants sur `http://localhost:8000` :

### Ventes:

GET /ventes : liste toutes les ventes.

GET /ventes?id={id} : récupère la vente correspondant à l'identifiant.

GET /ventes?date={yyyy-MM-dd} : récupère les ventes correspondant à la date.

POST /ventes : crée une nouvelle vente

DELETE /ventes?id={id} : annule une vente existante.

---
## Jeu de test:


### Créer une nouvelle vente:

**POST** `
http://localhost:8000/ventes`


**Body:**
```json
{
"identifiant": 1,
"dateVente": "2025-10-13",
"chaussettes": [
{
"identifiant": 1,
"couleur": "rouge",
"taille": "M",
"typeTissu": "coton",
"prix": 5.0
},
{
"identifiant": 2,
"couleur": "bleu",
"taille": "L",
"typeTissu": "laine",
"prix": 7.0
}
]
}
```

### Récupérer toutes les vente:

**GET** `
http://localhost:8000/ventes`



### Récupérer une vente grâce à une id:

**GET** `
http://localhost:8000/ventes?id=1`


### Récupérer une vente grâce à une date:

**GET** `
http://localhost:8000/ventes?date=2025-10-13`


### Supprimer une vente:

**DELETE** `
http://localhost:8000/ventes?id=1`

---

### Inventaire de chaussette:

### Ajouter une chaussette a l'inventaire:

**POST** `
http://localhost:8000/inventaire`


**Body:**
```json
{
  "identifiant": 1,
  "couleur": "rose",
  "taille": "M",
  "typeTissu": "coton",
  "prix": 7
}
```


### Modifier une chaussette existante dans l'inventaire:

**PUT** `
http://localhost:8000/inventaire?id=1`


**Body:**
```json
{
  "couleur": "rouge",
  "taille": "L",
  "typeTissu": "coton",
  "prix": 8
}
```


### Récupérer toutes les chaussettes dans l'inventaire:

**GET** `
http://localhost:8000/inventaire`


### Récupérer une chaussette par couleur:

**GET** `
http://localhost:8000/inventaire?couleur=rouge`

### Récupérer une chaussette par couleur:

**GET** `
http://localhost:8000/inventaire?taille=L`

### Récupérer une chaussette par couleur et par taille:

**GET** `
http://localhost:8000/inventaire?couleur=rouge&taille=L`

### Supprimer une chaussette par identifiant:

**DELETE** `
http://localhost:8000/inventaire?id=1`