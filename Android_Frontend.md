# EESTO  Game --- Android Frontend

> Project scope: Native Android client for an original -style
> multiplayer game inspired by familiar Indian board-game mechanics. Use
> original branding, artwork, sounds, and UI assets. Do not copy another
> game's proprietary assets or identity.

## 1. Product Overview

Build a native Android game that supports:

-   Online multiplayer
-   Private rooms and friend invitations
-   Computer opponent
-   Local multiplayer on one device
-   Classic and Master rule modes (final rules to be defined)
-   Player profiles, match history, and leaderboards
-   Optional subscription for premium benefits

The Android app is the client. For online games, the Spring Boot server
is authoritative: the client requests actions and renders
server-confirmed game state.

## 2. Technology Stack

  Area                   Technology
  ---------------------- -------------------------------------------
  Language               Kotlin
  UI                     Jetpack Compose + Material 3
  Architecture           MVVM / feature-based modular architecture
  Async work             Kotlin Coroutines + Flow
  Dependency injection   Hilt
  Navigation             Navigation Compose
  Networking             Retrofit + OkHttp
  Live game events       OkHttp WebSocket
  Local storage          Room + DataStore
  Image loading          Coil
  Authentication         Backend JWT; optional Google sign-in
  Push notifications     Firebase Cloud Messaging
  Crash reporting        Firebase Crashlytics
  Analytics              Firebase Analytics (optional)
  Subscriptions          Google Play Billing Library
  Testing                JUnit, MockK, Compose UI Test

Keep dependencies limited. Confirm current stable library versions when
starting implementation.

## 3. App Architecture

Use a layered structure:

1.  **Presentation** --- Compose screens, reusable UI components,
    ViewModels, UI state.
2.  **Domain** --- use cases, game models, rule interfaces, repository
    contracts.
3.  **Data** --- REST APIs, WebSocket client, Room database, DataStore,
    repository implementations.
4.  **Core** --- design system, common utilities, networking, logging,
    and shared components.

Online game rules must also be implemented and validated by the server.
The Android game engine can support offline/local play and provide
responsive previews, but it must not be trusted as the authority for
online matches.

## 4. Suggested Android Project Structure

``` text
isto-game-android/
├── app/
│   ├── src/main/
│   └── build.gradle.kts
├── core/
│   ├── common/
│   ├── designsystem/
│   ├── network/
│   ├── database/
│   ├── datastore/
│   └── game-engine/
├── feature/
│   ├── onboarding/
│   ├── authentication/
│   ├── home/
│   ├── game/
│   ├── multiplayer/
│   ├── friends/
│   ├── leaderboard/
│   ├── match-history/
│   ├── profile/
│   └── subscription/
└── build-logic/                 # optional convention plugins
```

Start as a single Android application with feature modules only when
module boundaries provide real value. Avoid creating many modules before
the MVP needs them.

## 5. Main Screens

### 5.1 Onboarding and Authentication

-   Welcome screen
-   Sign in / create account
-   Google sign-in (optional)
-   Guest play, if supported by the product
-   Terms and privacy links

### 5.2 Home

-   Play Online
-   Play with Friends
-   Play vs Computer
-   Local Multiplayer
-   Select game mode
-   Profile and settings
-   Subscription entry point

### 5.3 Online Matchmaking

-   Select player count and rule mode
-   Search for a match
-   Show matchmaking status
-   Cancel search
-   Handle timeout and connection failure

### 5.4 Private Room

-   Create room
-   Join using room code or invitation
-   Show room members and ready state
-   Host starts the match
-   Handle expired or full rooms

### 5.5 Game Board

-   Board and player areas
-   Dice interaction
-   Token selection and movement animation
-   Current player and turn indicator
-   Legal-move highlights
-   Timers, if the rules require them
-   Reconnect and connection status
-   Match result screen

### 5.6 Profile and Social

-   Display name and avatar
-   Statistics
-   Match history
-   Friends and invitations
-   Leaderboard

### 5.7 Subscription

-   Available plans and benefits
-   Purchase and restore purchase
-   Current entitlement status
-   Manage subscription link

## 6. Game Client Design

Create reusable models such as:

``` kotlin
data class Position(
    val index: Int
)

data class Player(
    val id: String,
    val displayName: String,
    val seat: Int
)

data class Token(
    val id: String,
    val position: Position,
    val isHome: Boolean
)

data class GameState(
    val matchId: String,
    val currentPlayerId: String,
    val players: List<Player>,
    val tokens: List<Token>,
    val status: GameStatus,
    val version: Long
)

enum class GameStatus {
    WAITING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
```

These are starter models only. Final fields must match the agreed game
rules and backend API contract.

### Online turn flow

1.  Receive the latest server game state.
2.  Display the current player's turn.
3.  Player requests a dice roll.
4.  Send the action to the backend through the game WebSocket.
5.  Receive the server-confirmed dice result and legal actions.
6.  Player selects a legal move.
7.  Send the move request.
8.  Render the confirmed state update.
9.  Recover from reconnects by requesting the latest state.

Never decide an online dice result or accept an online move solely on
the client.

### Offline and local play

-   Implement local game rules in the shared Kotlin game-engine module.
-   Persist only the local state needed for resume.
-   Clearly separate offline/local matches from server-hosted online
    matches.
-   Computer opponent logic can run locally initially; later it can be
    upgraded independently.

## 7. Backend API and WebSocket Integration

Use REST for account, profile, room setup, match history, leaderboard,
and subscription-related operations.

Example REST endpoints (to be finalized with backend):

``` text
POST   /api/v1/auth/guest
POST   /api/v1/auth/google
GET    /api/v1/users/me
POST   /api/v1/rooms
POST   /api/v1/rooms/{roomId}/join
POST   /api/v1/matchmaking
DELETE /api/v1/matchmaking/{ticketId}
GET    /api/v1/matches/{matchId}
GET    /api/v1/matches/history
GET    /api/v1/leaderboards
GET    /api/v1/subscriptions/me
POST   /api/v1/subscriptions/verify
```

Example WebSocket responsibilities:

``` text
/connect                  Authenticate and establish session
/matches/{matchId}/join   Join a match stream
/matches/{matchId}/action Submit a game action
/matches/{matchId}/state  Receive authoritative state updates
```

These are conceptual routes, not a final Spring STOMP or raw-WebSocket
contract. Choose one WebSocket protocol and document its message
envelope before implementation.

Every request should handle: - Loading, success, and error states -
Expired access token and refresh flow - Duplicate submissions - Network
timeouts - Reconnection and stale state - Server-side validation errors

## 8. Firebase Responsibilities

Use Firebase for supporting client services, not as the source of truth
for online game rules.

-   **Firebase Cloud Messaging:** friend invitations, room invitations,
    turn reminders where appropriate, and result notifications.
-   **Firebase Crashlytics:** crash diagnostics.
-   **Firebase Analytics:** optional product usage analytics, with
    privacy-conscious event design.
-   **Firebase Authentication:** optional identity provider if the
    project chooses it; the backend must still validate identity and
    issue/accept its own application session.

Do not let clients directly write authoritative online dice outcomes,
token positions, turn ownership, or winner status to Firebase Realtime
Database.

## 9. Google Play Subscription

-   Integrate Google Play Billing Library.
-   Fetch product and subscription details from Google Play.
-   Launch the purchase flow from the app.
-   Send the purchase token to Spring Boot for verification.
-   Display premium features only after the backend confirms the
    entitlement.
-   Support restore/query purchases.
-   Handle pending, cancelled, expired, and renewed states.
-   Do not store secrets or trust a client-only `isPremium` flag.

Possible benefits: - Ad-free experience - Premium boards, dice, and
token themes - Profile cosmetics - Other non-pay-to-win customization

Keep gameplay fair. Avoid selling competitive advantages.

## 10. Security and Privacy

-   Store access tokens using Android-secure storage practices.
-   Never embed backend secrets or Google service-account credentials in
    the APK.
-   Use HTTPS and secure WebSocket connections in production.
-   Validate all online actions on the server.
-   Do not log passwords, access tokens, or purchase tokens.
-   Request only permissions the app genuinely needs.
-   Provide privacy policy and account/data deletion flows where
    applicable.

## 11. Testing

### Unit tests

-   ViewModels and state reducers
-   Local game engine and rule cases
-   Repository behavior
-   Authentication/session handling
-   Subscription UI state

### UI tests

-   Onboarding
-   Home navigation
-   Room creation and joining
-   Board rendering and interactions
-   Purchase and restore flows

### Multiplayer tests

-   Multiple Android clients in one match
-   Reconnect after network loss
-   Duplicate action submission
-   App background/foreground transitions
-   Out-of-date game state
-   Server rejection of invalid actions

## 12. Implementation Roadmap

1.  Create the Android project and design system.
2.  Build the board UI using static sample data.
3.  Implement and test local dice/token rules.
4.  Add computer opponent and local multiplayer.
5.  Add authentication and REST networking.
6.  Add private rooms and online matchmaking.
7.  Add WebSocket game sessions and reconnection.
8.  Add profile, match history, and leaderboard.
9.  Integrate FCM and Crashlytics.
10. Add Google Play Billing and backend entitlement display.
11. Perform device, network, security, and Play policy testing.

## 13. MVP Acceptance Criteria

-   App launches and navigates without crashes.
-   Local game can be completed using the agreed rules.
-   Computer opponent can complete a match.
-   User can authenticate or enter supported guest mode.
-   User can create/join an online room.
-   Two or more clients see consistent server-confirmed game state.
-   Reconnection restores the latest match state.
-   Subscription UI reflects backend-verified entitlement.
-   No online move is accepted based only on client validation.

## 14. Decisions to Finalize Before Production

-   Exact Classic and Master rule definitions
-   Supported player counts
-   Turn timer and timeout behavior
-   Guest account policy
-   Disconnect grace period and match abandonment rules
-   Whether voice chat is in scope
-   Subscription products, prices, trial, and benefits
-   Ads strategy and consent requirements
-   Supported Android versions and device targets
