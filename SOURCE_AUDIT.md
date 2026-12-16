# Source archive audit and porting notes

Input archive: `public (1).zip` supplied in the conversation.

The archive contains a website `public/` directory (55 ZIP entries including folders), not an Android project. It includes HTML, CSS, JavaScript modules, translations, manifest, service worker and `data/feeds.json`.

## Existing web capabilities found

- News providers: proxy Worker, GNews, NewsData, RSS2JSON and demo fallback.
- Feed catalog: 28 publisher feeds in Arabic, French and English.
- Editorial sections: Algeria, World, Arab world, Business, Sport, Technology, Science, Health and Culture.
- Data normalization, keyword classification, duplicate clustering and trending terms.
- Home, latest, category, search, saved, for-you, briefing, sources, settings, shared-story and Flow routes.
- Local storage for preferences, saved items, history, read IDs and affinity; IndexedDB for larger cached data.
- Optional Firebase account/saved-item synchronization.
- Optional Gemini AI actions, text-to-speech, browser notifications, PWA/offline pack, widgets, newsletter and AdSense.
- Arabic, French and English interface dictionaries.

## Native port status

| Area | Native status |
|---|---|
| Compose app shell and navigation | Implemented |
| KEFSI color identity and RTL/LTR | Implemented |
| Home, latest, category, search | Implemented |
| Story detail and original publisher link | Implemented |
| Saved stories and local database | Implemented |
| RSS source catalog and refresh | Implemented using RSS2JSON |
| Offline cache of fetched stories | Implemented |
| App language / feed language / dark theme | Implemented |
| Background refresh | Implemented (6-hour periodic work, network constrained) |
| Flow, AI, widgets, Firebase sync, push alerts, TTS, ads, newsletter | Not ported yet |

## Important differences

The website's advanced classification and duplicate-clustering algorithms are not fully replicated in the initial Kotlin repository. The first native version uses the source feed's forced category where present and a conservative keyword classifier otherwise. The original worker URL is blank in the supplied `config.js`; no backend endpoint or credentials were supplied. The native implementation does not claim to use that missing worker.
