# Listing Search

Search property listings from several MLS feeds: filter, rank by relevance and page through the results.

- Backend: Java 21, Spring Boot 4, Maven
- Frontend: React, TypeScript, Vite
- Data: `sample_listings.json`, loaded into memory at startup

## Run it

Prerequisites: Java 21 and Node.js 22.13+ (or 24).

```bash
# terminal 1: API on http://localhost:8080
cd backend
./mvnw spring-boot:run

# terminal 2: UI on http://localhost:5173
cd frontend
npm ci
npm run dev
```

## Tests

```bash
cd backend && ./mvnw test      # unit, controller and integration tests
cd frontend && npm test        # UI tests with a fake API
```

With the API running, the scenarios in `bruno/` can be run from the Bruno app (environment `local`), or:

```bash
cd bruno && npx @usebruno/cli run --env local
```

## API

`GET /api/v1/listings`

| Parameter | Rule |
|---|---|
| `minPrice`, `maxPrice` | 0 or more; min must not exceed max |
| `minBedrooms` | 0 or more |
| `city` | Exact match, ignoring case; up to 100 characters |
| `keyword` | Case-insensitive text search in the description; up to 100 characters |
| `targetBudget` | Greater than 0 |
| `page` | 1 or more (default 1) |
| `pageSize` | 1 to 50 (default 10; the UI starts at 5) |

The response holds `items` (each a `listing` and its `score`), `page`, `pageSize`, `totalItems` and `totalPages`.

Invalid input returns `400` as a `ProblemDetail` with all messages in `errors`. A search with no matches, or a page past the end, returns `200` with an empty list.

## Scoring

```
score     = 0.7 * budgetFit + 0.3 * recency     (without targetBudget: recency only)
budgetFit = 1 - difference from target, as a fraction; over budget counts double; never below 0
recency   = 0.5 ^ (age in days / 30)
```

Example for a 500,000 target and a home listed today: priced 450,000 it scores 0.93, priced 550,000 it scores 0.86.

Ties are ordered by newest listing date, then `source:id`, so pages stay stable.

The weights, the over-budget penalty and the 30 day half-life are my assumptions. I would tune them with real user behavior. Because recency is measured from today, scores change over time, and the older sample data gets low recency values.

## Design

<img src="docs/architecture-current.png" alt="Current design" width="600">

## Trade-offs and limitations

- Data is held in memory: simple to run, but it does not scale or refresh.
- Only active listings are shown (my assumption).
- The same home from two feeds appears twice.
- Keyword search is plain text matching, so `pets` also matches "no pets".
- There is no authentication, since this is a read-only search over sample data.

## How I would take it to production (not implemented)

<img src="docs/architecture-target.png" alt="Target production design on AWS" width="750">

| Choice | Why | Cost |
|---|---|---|
| Queue between feeds and ingestion | A slow or failing feed does not affect search; bad messages go to a dead-letter queue | Updates are not instant |
| Separate ingestion and search services | Each scales and deploys on its own | More to operate |
| Aurora as the source of truth | Transactions, and the search index can be rebuilt from it | Two data stores |
| OpenSearch for search | Text, location and ranked search at scale | The index lags slightly behind |
| Outbox table | The data change and its event are saved together | A publisher to run; consumers must handle repeats |
| De-duplication at ingestion | Done once instead of on every search; source records are kept | Matching rules need tuning |

Also needed: OAuth 2.0 / OIDC where users are involved, rate limiting, HTTPS, health checks, metrics, logs and alerts, CI/CD and Terraform.

## Use of AI tools

I used Claude to speed up the work, building in small steps. It proposed much of the design and wrote most of the code and tests. I added each step to the project, ran it, questioned the choices and made changes, such as moving to Bean Validation, versioning the API and making the tests easier to read.
