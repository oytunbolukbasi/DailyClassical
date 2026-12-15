# DailyClassical

One great work a day, with a listening guide you follow while the music plays.
Native apps for iOS (SwiftUI, Liquid Glass) and Android (Kotlin, Jetpack Compose), in English, Turkish and German.

| Folder | What lives there |
| --- | --- |
| `ios/` | SwiftUI app, widget and notification extension (XcodeGen, `ios/project.yml`) |
| `android/` | Compose app; on the `feature/android` branch until the first production release |
| `backend/` | API, admin panel, landing page and legal pages (Node, TypeScript, Hono, Drizzle) on Railway, with Neon Postgres |
| `content/` | Piece guides (`en|tr|de/pieces/*.md`), glossary, composers, paintings, quiz, composer stories, schedule, research notes |
| `design/` | App icon, SVG icon set, store assets, landing page design |
| `marketing/` | Instagram and campaign sources |
| `project-knowledge/` | Documentation: `project_information.md` (product, stack, infrastructure, commands, content guide, stores, design), `content_status.md` (catalogue, release plan), `backlog.md` (open work, decisions, release history) |

Quick start:

- **Backend:** `cd backend && npm install && npm run content:build && npm run dev`
- **iOS:** `cd ios && xcodegen generate`, then open `DailyClassical.xcodeproj`
- **Android:** `cd android && ./gradlew :app:assembleDebug`

Details are in `project-knowledge/project_information.md`. Working rules for coding agents are in `CLAUDE.md`.
