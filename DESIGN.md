# Ressources graphiques EasyLingo

- `colors.xml` définit le vert principal `#16845B`, le vert secondaire `#14543D` et le fond `#F5FAF7`. Utilisez les ressources préfixées `easylingo_` dans les nouveaux écrans.
- `themes.xml` fournit `Theme.EasyLingo.Entry`, un thème Material 3 clair. Appliquez-le dans le manifeste aux activités qui reprennent cette palette.
- `styles.xml` regroupe les styles d’écran défilant, de titres, de cartes, de champs et de boutons. Les espacements, la taille tactile minimale et le rayon des coins sont définis dans `dimens.xml`.
- `drawable/` fournit le livre vectoriel `ic_easylingo_book`, son fond `bg_easylingo_logo` et le fond de carte blanche `bg_easylingo_card`.

La future `com.example.easylingo.ChoixNiveauActivity` recevra deux chaînes via `getIntent().getStringExtra(...)`. Utilisez `ChoixLangueActivity.EXTRA_EMAIL` pour l’adresse e-mail et `ChoixLangueActivity.EXTRA_LANGUAGE` pour le code de langue (`en`, `fr`, `es` ou `de`). Déclarez cette activité dans le manifeste lors de son intégration.
