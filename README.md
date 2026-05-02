# ShortVideoFeed — Android (Jetpack Compose)

A vertical short video feed built with Jetpack Compose, ExoPlayer/Media3 and Clean Architecture.

---

## Setup

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 26+

### Steps

1. **Clone the repo**
   ```bash
   git clone https://github.com/your-username/ShortVideoFeed.git
   cd ShortVideoFeed
   ```

2. **Run**
   - Open in Android Studio → sync Gradle → Run on emulator or device (API 26+).

---

## Architecture

### Overview

Clean Architecture + MVVM, feature-first package structure.

```
app/
└── src/main/java/com.shortvideo/
    ├── core/
    │   ├── data/local/       ← Room DB, LikeEntity, LikeDao
    │   ├── di/               ← Hilt modules (Network, DB, Player, Repository)
    │   ├── network/          ← Retrofit + OkHttp setup
    │   ├── ui/theme/         ← MaterialTheme (dark, TikTok-style)
    │   └── utils/            ← VideoPlayerManager (ExoPlayer pool)
    ├── features/
    │   ├── feed/
    │   │   ├── data/
    │   │   │   ├── remote/dto/   ← Pexels DTOs + VideoMapper
    │   │   │   └── repository/   ← VideoRepositoryImpl
    │   │   ├── domain/
    │   │   │   ├── model/        ← Video, Creator
    │   │   │   ├── repository/   ← VideoRepository (interface)
    │   │   │   └── usecase/      ← GetVideosUseCase, ToggleLikeUseCase
    │   │   └── presentation/
    │   │       ├── state/        ← FeedUiState
    │   │       ├── viewmodel/    ← FeedViewModel
    │   │       └── ui/           ← FeedScreen, VideoFeedItem, VideoPlayerItem, ErrorScreen
    │   └── profile/
    │       ├── domain/model/     ← UserProfile
    │       ├── presentation/
    │       │   ├── state/        ← ProfileUiState
    │       │   ├── viewmodel/    ← ProfileViewModel
    │       │   └── ui/           ← ProfileScreen
    └── navigation/               ← AppNavGraph, NavHostViewModel, Routes
```

### Data Flow

```
UI (Compose) → ViewModel → UseCase → Repository → RemoteDataSource / LocalDataSource
                  ↑                       ↓
              StateFlow              Room / Retrofit
```

### Key Design Decisions

| Concern | Choice | Rationale |
|---|---|---|
| UI | Jetpack Compose | Modern, declarative, excellent animation support |
| Architecture | MVVM + Clean | Clear separation, testable |
| Video playback | Media3 ExoPlayer | Industry standard, excellent buffering |
| DI | Hilt | First-class Android DI, integrates with ViewModel |
| Networking | Retrofit + OkHttp | Battle-tested, clean interface |
| Local persistence | Room | Type-safe SQLite, Flow support |
| Image loading | Coil | Kotlin-first, Compose-compatible |
| Serialization | KotlinX Serialization | Kotlin-first, fast |
| State | StateFlow | Coroutine-native, lifecycle-safe |

---

## Video Feed Performance

### Player Pool Strategy

`VideoPlayerManager` maintains a **pool of 5 ExoPlayer instances** rather than creating one per video or keeping 200 active:

- When a video becomes visible → get a player from the pool (or evict LRU)
- When a video scrolls away → pause, clear media, return player to pool
- `VerticalPager` with `beyondViewportPageCount = 1` pre-loads one video ahead for smooth transitions
- Prevents OOM: never more than 5 players initialised at once

### Paging

`GetVideosUseCase` fetches videos across multiple Pexels pages (max 80/request) to reach 200 total. Pages are fetched sequentially; partial results are returned if a later page fails.

---

## Like Persistence

Likes are stored in **Room** (`LikeEntity`) and updated with an **optimistic UI pattern**:

1. ViewModel updates local state immediately (no flicker waiting for DB)
2. `ToggleLikeUseCase` writes to Room via `LikeDao.upsert`
3. If the DB write fails, ViewModel reverts the optimistic update

---

## Unit Tests

| Test File | What it covers |
|---|---|
| `VideoMapperTest` | DTO → Domain mapping: quality selection, username formatting, JSON deserialization |
| `FeedViewModelTest` | Loading/Success/Error states, optimistic like toggle, revert on failure, retry |
| `GetVideosUseCaseTest` | Pagination logic, partial result handling, single-page fetch |

Run tests:
```bash
./gradlew :app:testDebugUnitTest
```

---

## Tradeoffs & Known Limitations

### Tradeoffs
- **Single module** — in a production app this would be split into `:core:*` and `:feature:*` Gradle modules for build parallelism and strict dependency enforcement. Kept monolithic here for clarity and speed.
- **Pexels API has no user-specific endpoint** — the Profile screen uses a shuffled subset of the feed videos as "the user's uploads". In a real app, a backend would return videos per user.
- **No pagination in the feed UI** — all 200 videos are fetched up front. A production app would use Paging 3 with remote mediator for infinite scroll with network+DB backing.
- **Mock like counts** — initial like counts are derived from video ID (deterministic seed). A real backend would provide these.
- **Player pool size = 5** — balances memory against pre-loading smoothness. Could be made dynamic based on available memory.

### Known Limitations
- ExoPlayer pre-buffering may cause higher mobile data usage on slow connections
- No offline cache for video metadata (only likes are persisted locally)

---

## What I'd Improve With More Time

1. **Paging 3 + Room remote mediator** — proper infinite scroll with local caching of video metadata
2. **Gradle module split** — `:core:network`, `:core:database`, `:feature:feed`, `:feature:profile` with convention plugins
3. **Player pre-warming with HLS** — detect network speed and serve adaptive quality
4. **Animated like button** — particle burst animation on like (Compose Canvas)
5. **Double-tap to like** — TikTok-style gesture on the video
6. **Volume toggle** — mute/unmute with AudioManager integration
7. **Crashlytics + Analytics** — playback failure tracking, session duration per video
8. **Espresso / Compose UI tests** — end-to-end feed scroll and like interaction tests
9. **CI/CD** — GitHub Actions: build + test + lint on every PR
