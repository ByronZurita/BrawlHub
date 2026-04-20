# Brawlhalla API Beta Documentation

## Introduction

Welcome to the Brawlhalla API Beta! You can use our API to access Brawlhalla API endpoints, which can get information on various players, stats, and ranked data in our database. To gain access to the Brawlhalla API, send an email to [api@brawlhalla.com](mailto:api@brawlhalla.com) with a detailed description of how you intend to use the service.

**PLEASE NOTE:** A limited number of keys are granted each week based on request quality and usage needs.

## Usage

All requests are made at the following secure URL:

```
https://api.brawlhalla.com
```

Results are printed in standard JSON format.

## Rate Limit

The Brawlhalla API limits how often a end-user can access the API. This is done in order to ensure that quality service is provided to the API system as well as the Brawlhalla game itself.

The limits are:

* **180 calls per 15 minutes**
* **10 calls per second**

## Beta Access

In beta, all calls to the service are subject to change, and are not guaranteed to be backwards compatible. Please check this page periodically for updates.

## Authentication

To authorize, use this code:

```
curl "https://api.brawlhalla.com/search?steamid={steamid}&api_key=EXAMPLEKEY"
```

Replace `EXAMPLEKEY` with your API key.

The API expects the API key to be included as `api_key={EXAMPLEKEY}` in all requests.
If you do not have an API key, you can request one by emailing **[api@brawlhalla.com](mailto:api@brawlhalla.com)**.

---

## Search By Steam ID

```
curl "https://api.brawlhalla.com/search?steamid=76561198025185087&api_key=EXAMPLEKEY"
```

**HTTP Request:** `GET https://api.brawlhalla.com/search`

**Query Parameters**

| Parameter | Description                            |
| --------- | -------------------------------------- |
| steamid   | A player's steamid in format steamID64 |

---

## Rankings

```
curl "https://api.brawlhalla.com/rankings/1v1/us-e/1?api_key=EXAMPLEKEY"
```

Retrieves rankings ordered and paginated (50 per page).

**HTTP Request:** `GET https://api.brawlhalla.com/rankings/{bracket}/{region}/{page}?name={name}`

**URL Parameters**

| Parameter | Description                           |
| --------- | ------------------------------------- |
| bracket   | 1v1, 2v2, or kungfoot                 |
| region    | us-e, eu, sea, brz, aus, us-w, or all |
| page      | Page number (starting at 1)           |

**Query Parameters**

| Parameter | Description                              |
| --------- | ---------------------------------------- |
| name      | Steam name — exact match only (1v1 only) |

---

## Players — Stats

**HTTP Request:** `GET https://api.brawlhalla.com/player/{brawlhalla_id}/stats`

| Parameter     | Description                   |
| ------------- | ----------------------------- |
| brawlhalla_id | The Brawlhalla ID of a player |

---

## Players — Ranked

**HTTP Request:** `GET https://api.brawlhalla.com/player/{brawlhalla_id}/ranked`

| Parameter     | Description                   |
| ------------- | ----------------------------- |
| brawlhalla_id | The Brawlhalla ID of a player |

---

## Clans

**HTTP Request:** `GET https://api.brawlhalla.com/clan/{clan_id}`

| Parameter | Description           |
| --------- | --------------------- |
| clan_id   | The clan ID of a clan |

---

## Static Data — All Legends

**HTTP Request:** `GET https://api.brawlhalla.com/legend/all`

| Parameter | Description                       |
| --------- | --------------------------------- |
| all       | Keyword 'all' returns all legends |

---

## Static Data — Specific Legend

**HTTP Request:** `GET https://api.brawlhalla.com/legend/{legend_id}`

| Parameter | Description   |
| --------- | ------------- |
| legend_id | The legend ID |

---

## Change Log

**Version .08 — 2023/01/13**

* Added `rotating` param for rankings
* Fixed player/ranked edge case
* Page limit 1000

**Version .07 — 2021/04/26**

* Search no longer supports name
* Added kungfoot bracket

**Version .06 — 2018/06/13**

* Added All Legend endpoint

**Version .05 — 2016/10/05**

* Added region to 2v2

**Version .04 — 2016/10/03**

* Disabled global/rank rank for 1v1 & 2v2

**Version .03 — 2016/09/13**

* Updated Rankings

**Version .02 — 2016/09/13**

* Rankings added

**Version .01 — 2016/09/12**

* Initial endpoints

---

## Errors

Errors are returned in JSON and headers.

| Code | Meaning                         |
| ---- | ------------------------------- |
| 401  | Unauthorized — Use HTTPS        |
| 403  | Forbidden — Bad/missing API key |
| 404  | Not Found or Bad Request        |
| 429  | Too Many Requests               |
| 503  | Service Unavailable             |
