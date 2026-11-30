# Veylora Mobile — credits and asset register

## Project-created assets

- The Veylora Mobile application code, Compose layouts, theme tokens and launcher foreground vector are maintained as Veylora project work in this repository. The current launcher foreground is a simple vector mark, not a copied third-party app logo.
- The film/TV JSON catalogue contains titles and search phrases only. It is not a collection of film posters, show artwork or official brand assets.

## Shared material and services

- **Veylora TV / Home Deck:** the mobile app shares the Veylora visual identity and starter title catalogue with the separate Veylora TV project. It does not bundle the Home Deck launcher code or its app-tile artwork.
- **Wallhaven:** named as the wallpaper catalogue provider in the shared JSON data, but the current mobile app does not download or display Wallhaven images. Wallhaven is not the creator of individual images hosted on its service.
- **Third-party film and television titles:** names are used as catalogue search terms for identification and organisation. They are not claims of ownership, affiliation or endorsement, and no film/show artwork is included in the current mobile asset set.

## Dependencies

The app uses Android/Jetpack Compose libraries declared in `app/build.gradle.kts`. Their respective authors and licences are maintained by their upstream projects and dependency metadata. Before distribution, generate and retain a complete dependency licence report for the exact release dependency graph.

## Release gate

Before distributing a release:
1. Inventory all shipped artwork, fonts, icons, code libraries and binaries.
2. Record the creator, source URL, exact licence/permission and required credit for each third-party item.
3. Include required notices and licence texts in the repository and app distribution.
4. Replace or remove anything whose provenance or permitted use cannot be verified.
5. Re-run this review whenever assets or dependencies change.

This is a working register, not a legal opinion or a claim that all dependency licences have been independently audited.
