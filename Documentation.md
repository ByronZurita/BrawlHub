# BrawlStats Android App Documentation File

**Development Environment & Implementation (DEI):** Android Studio (Kotlin).
**Purpose:** Android app using the Brawlhalla API to fetch and display statistics.

---

## **Current status/user flow**

HomeScreen displays news, when ckicled open a browser to the url, "Clans" button navigates to ClanScreen.
   Welcome to app message.
   Current patch (patch date).
   Clans button.
   Latest News.

ClanScreen displays Searchbar, Searchbutton, Bookmarked Clans, Top Clans. Clicking a clan navigates to ClanDetails.
   Searchbar.
   Search Button.
   Bookmarked Clans.
   Top clans.

ClanDetails displays clan info, clan performance, update clan button, clan member list.
   Clan info: Name, Clan XP, Members, Created. 
   Update Clan Button.
   Clan performance show: Clan Performance. Winrate, Ranked Winrate, KOs, Falls, Damage Dealt, Damage Taken. 
   Member list shows: Members(number), Name, Active/Invactive(), Rank, Joined, XP. 

---

## **Build.Gradle.Kts – Dependencies Summary**

1. Core Android [AndroidX Core KTX, AndroidX Lifecycle Runtime KTX]

2. UI / Jetpack Compose [Jetpack Compose BOM & core libraries (UI, graphics, tooling, material3), Navigation Compose, Coil for image loading, Material Icons Extended]

3. Networking [Retrofit (with Gson and Kotlin Serialization converters), OkHttp (core + logging interceptor)]

4. Coroutines [Kotlin Coroutines for Android]

5. Persistence [Room (runtime, KTX, compiler via KAPT), DataStore Preferences]

6. WorkManager [WorkManager KTX (background tasks)]

7. Testing [JUnit, AndroidX JUnit & Espresso, Compose testing libraries (JUnit4, tooling, manifest)]

---

## **Project Structure**

📁 backendconnection               # Remote-only data access (Retrofit)
├── RetrofitClient.kt             # (BASE_URL, logging, client, instance)
├── BrawlhallaService.kt          # Retrofit interface (getNews(), getLatestPatch(), searchClan(), getClanInfo(), getClanPlayers(), getTopClans())
├── Repository.kt                 # (context, brawlhallaService, _bookmarkedClans, bookmarkedClans, addBookmark(), removeBookmark(), loadBookmarkedClans(), getLatestNews(), getCurrentPatch(), searchClan(), getClanInfo(), getClanPlayers(), getTopClans())
├── ClanUpdateWorker.kt 
│
├── 📁 backendmodels             # Data models exactly as returned by API
│   ├── ClanSearchResult         # (clanId, clanName, clanCreateDate, clanXp, updateTime, playerCount)
│   ├── ClanPlayersResponse      # (level, name, rank, xp, joinDate, brawlhallaId)
│   ├── ClanInfoResponse         # (clan_id, clan_name, clan_create_date, clan_xp, nb, playerslist, winrate, winrater, kos, falls, suicides, matchtime, damagedealt, damagetaken, timeheldweaponone, timeheldweapontwo, damageunarmed, damagethrownitem, damageweaponone, damageweapontwo, damagegadgets, wins, games, winratall, winratallr, kosall, fallsall, suicidesall, matchtimeall, damagetakenall, damageall, updatetime)
│   ├── NewsItem                 # (id, tittle, content, date, author, feeedlabel, url, gid, img)
│   └── PatchResponse            # (id: Int,version: String,date: String,disable: Boolean,hide: Boolean,current: Boolean)
│
📁 data
├── PlayerActivitySnapshot       # (brawlhallaId, name, rank, xp, joinDate, lastActiveTimestamp, inactiveDays, previousXp)
│
📁 ui
├── 📁 components                 # Reusable UI parts (Compose)
│   └── (empty for now)
│
├── 📁 screens
│   ├── 📁 common
│   │   ├── HomeScreen.kt        # (Composable HomeScreen, Composable NewsCard, formatUnixDate, buildImageUr)
│   │   └── AppNavigation.kt     # Routes and navigation
│   │
│   └── 📁 clan
│       ├── ClanDetailScreen.kt
│       └── ClanScreen.kt
│
📁 viewmodels
├── ClanDetailViewModel          # (repository, _clanInfo/ clanInfo, _players/ players, _isLoading/ isLoading, loadClan(clanId, patchId))
├── ClanViewModel                # (repository, _clans/ clans, _topClans/ topClans, _isLoading/ isLoading, _error/ error, bookmarkedClans, searchClan(), loadTopClans(), toggleBookmark(), isBookmarked())
├── HomeViewModel                # (repository, _news/ news, _patch/ patch, _isLoading/ isLoading, _error/ error, fetchHomeData() loads news and patch concurrently)
└── ViewModelFactory.kt (Home,Clan,ClanDetail)

MainActivity.kt                  # App entry point

---

## **API Overview**

**Base URL:** `https://api.brawlhalla.fr/angularwebapp2`
**API Documentation:** `https://dev.brawlhalla.com`

### **Endpoints**

| Description | Endpoint | Example Request | Example Response |

Retrieve news
`newsHome.php`
`GET https://api.brawlhalla.fr/angularwebapp2/newsHome?count=1`
`[{"id":701,"title":"Ranked Season 29 Starts Now \u2013 The Quest For Glory!","author":"","date":"1689766388","feedlabel":"Weekly Rotation","contents":"","url":"\/news\/ranked-season-29-starts-now","gid":"\/news\/ranked-season-29-starts-now","img":"min-S29_1920.jpg"}]`

Retrieve latest patch
`getPatch.php`
`GET https://api.brawlhalla.fr/angularwebapp2/getPatch.php`
`[{"id":83,"version":"9.13","date":"2025-10-03","disable":false,"hide":false,"current":true},]`

Search for a clan by name
`searchClan.php`
`GET https://api.brawlhalla.fr/angularwebapp2/searchClan?name=BloodWingDemonSect`
`json [{"clan_id":1014147,"clan_name":"BloodWingDemonSect","clan_create_date":1586948683,"clan_xp":4610871,"updatetime":"2025-10-14 23:24:35","nb":48}]`

Retrieves general clan information
`clan.php`
`GET https://api.brawlhalla.fr/angularwebapp2/clan?name=1014147&patch=83`
`{"winrate":null,"winrater":null,"clan_id":1014147,"clan_name":"BloodWingDemonSect","clan_create_date":1586948683,"clan_xp":4613420,"updatetime":"2025-10-15 04:12:31","nb":48,"playerslist":null,"kos":null,"falls":null,"suicides":null,"matchtime":null,"damagedealt":null,"damagetaken":null,"timeheldweaponone":null,"timeheldweapontwo":null,"damageunarmed":null,"damagethrownitem":null,"damageweaponone":null,"damageweapontwo":null,"damagegadgets":null,"wins":null,"games":null,"winratall":null,"winratallr":null,"kosall":"2.36","fallsall":"2.14","suicidesall":"0.16","matchtimeall":"168.70","damagetakenall":"405.68","damageall":"453.90"}`

Retrieves list of players in a clan
`clanPlayers.php`
`GET https://api.brawlhalla.fr/angularwebapp2/clanPlayers.php?clan_id=1014147`
`[{"level":70,"brawlhalla_id":6352413,"name":"Daryl","rank":"Officer","xp":23162,"join_date":1603604294},]`

Retrieves top-ranked 300 clans
`topClan.php`
`GET https://api.brawlhalla.fr/angularwebapp2/topClan.php`
`json [{"clan_id":12,"clan_name":"Frost","clan_create_date":1464206400,"clan_xp":52794190,"updatetime":"2025-10-14 01:05:15","position":1,"nb":50}]`

---

### **Overview of API**

1. **Clan-related scripts**

   * `clan.php` — Likely retrieves clan info.
   * `clanPlayers.php` — Lists players in a clan.
   * `searchClan.php` — Search for clans.
   * `topClan.php` — Displays top clans.

2. **Player-related scripts**

   * `playerMain.php` / `playerMainSteam.php` — Main player data (Steam-specific variant too).
   * `playerLegends.php` — Player’s legend stats.
   * `player2v2.php` — Player 2v2 stats.
   * `playerTopPosition.php` — Top positions of a player.
   * `searchPlayer.php` / `searchPlayer1.php` — Player search APIs.

3. **Leaderboard scripts**

   * `leaderboard.php` — General leaderboard.
   * `leaderboard0.1.php`, `leaderboard0.2.php` — Versions of leaderboard API.
   * `leaderboard2v2.php`, `leaderboard2v21.php` — 2v2 leaderboard variations.

4. **Legend-related scripts**

   * `listLegends.php` — List all legends.
   * `legendTop.php` — Top legends stats.
   * `legendstats.php` — Stats of legends.
   * `rotationLegend.php` — Weekly rotation of legends.
   * `legendGraphVersion.php` — Graph data for legends.

5. **Weapon-related scripts**

   * `listWeapons.php` — List all weapons.
   * `weaponsStats.php` / `weaponsStatsCombo.php` — Weapon stats individually or in combination.
   * `weaponsBestLegendSta..>` — Best legends per weapon stats.

6. **Tier list scripts**

   * `loadTierList.php`, `postTierList.php`, `randomTierList.php`, `voteTier.php`, `voteCombo.php` — Tier list management and voting.

7. **Ranking & rating scripts**

   * `getRank.php` — Fetch rank info.
   * `listRating.php` — Ratings list.
   * `ratingDistribByName.php` / `ratingDistribAllLege..>` — Rating distribution stats.

8. **Miscellaneous**

   * `getPatch.php` — Patch info.
   * `mail.php` — Possibly sends emails.
   * `newsHome.php` — News feed.
   * `tauxJeux.php`, `tauxVictoire.php` — Game/win rates.
   * `updatec.php` / `updatep.php` — Updates (likely clan/player).
   * `validateToken.php` — Auth token validation.
   * `variationHebdo.php` — Weekly stats variation.

---

## Goal — Clan Activity

Track **active players in a clan** using only data from the Brawlhalla API, without a direct `last_login` field.

Since XP is the only value that changes over time in clan player data, activity must be inferred by comparing **two consecutive snapshots** of the same clan.

Also, when the user marks a clan via `GET https://api.brawlhalla.fr/angularwebapp2/searchClan?name=BloodWingDemonSect`, that clan should be **saved for tracking**, and all saved clans will automatically receive this activity tracking.
