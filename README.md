# Vers mes 18 ans — build 100 % GitHub Actions

Projet Android avec interface WebView locale, compteur d'âge, barre de progression, temps vécu, bouton PayPal, bannière AdMob et annonce récompensée.

## Important : pas besoin d'Android Studio

Le code est compilé par GitHub Actions dans le cloud. Tu as uniquement besoin d'un dépôt GitHub et d'un navigateur pour envoyer les fichiers, lancer le workflow et télécharger l'APK.

## Étape 1 — Créer le dépôt

1. Sur GitHub, crée un dépôt vide nommé `versmes18ans-android`.
2. Télécharge et décompresse le ZIP du projet sur ton appareil.
3. Dans le dépôt GitHub, utilise **Add file > Upload files** et dépose tous les fichiers et dossiers du projet, pas le ZIP.
4. Vérifie que le fichier `.github/workflows/android.yml` est bien présent, puis clique sur **Commit changes**.

Si l'interface Web GitHub ne permet pas de déposer un dossier masqué, crée le workflow avec **Add file > Create new file** et saisis le chemin `.github/workflows/android.yml`, puis colle le contenu du fichier fourni.

## Étape 2 — Lancer la compilation

1. Ouvre l'onglet **Actions** du dépôt.
2. Sélectionne **Build Android APK**.
3. Clique sur **Run workflow**, puis confirme.
4. Attends la fin du job. La première compilation peut prendre quelques minutes.
5. Ouvre l'exécution réussie et télécharge l'artefact `vers-mes-18-ans-debug-apk`.
6. Décompresse l'archive de l'artefact : elle contient `app-debug.apk`.

Un commit sur la branche `main` ou `master` déclenche aussi le workflow automatiquement.

## Étape 3 — Identifiants AdMob

Par défaut, le projet utilise les identifiants de test Google. Ils ne génèrent pas de revenus.

Dans AdMob, crée l'application Android et les deux blocs d'annonces, puis copie leurs identifiants. Attention à ne pas confondre l'App ID (avec `~`) et les IDs de blocs d'annonces (avec `/`).

Dans GitHub, va dans :
**Settings > Secrets and variables > Actions > Variables > New repository variable**

Crée ces variables avec les valeurs exactes données par AdMob :

- `ADMOB_APP_ID`
- `ADMOB_BANNER_ID`
- `ADMOB_REWARDED_ID`

Relance ensuite le workflow. Si les variables ne sont pas définies, les valeurs de test restent utilisées.

Les IDs AdMob sont des identifiants publics, visibles dans l'application. Ne place jamais de clé secrète, mot de passe ou jeton privé dans l'APK.

## Étape 4 — Tester l'APK

Installe l'APK sur un appareil Android. Vérifie :
- le démarrage de l'application ;
- la date/heure de naissance et le compteur ;
- la progression vers 18 ans et le temps vécu ;
- le bouton PayPal ;
- la bannière de test ;
- la publicité récompensée (elle peut nécessiter quelques secondes pour se charger).

Les annonces peuvent rester absentes temporairement en cas de réseau, de configuration ou de remplissage publicitaire. Pour le premier essai, garde les IDs de test.

## À connaître

- Cet automatisme génère un APK **debug** pour test, pas un paquet de publication final signé.
- Une publication Google Play demande une version release signée, une fiche de confidentialité et le respect des règles AdMob/consentement applicables.
- N'effectue jamais de clics artificiels sur des annonces réelles.
- Le bouton récompensé est un soutien facultatif ; il ne débloque aucune fonction payante.
- La compilation complète n'a pas été exécutée dans cet environnement de création. Le premier résultat réel sera celui du workflow GitHub Actions.
