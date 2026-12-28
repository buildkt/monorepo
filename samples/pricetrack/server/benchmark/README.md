# PriceTrack server benchmark

A [k6](https://k6.io) load test with the requests the app makes: mostly incremental syncs, some pushes of 50 edits,
first syncs, product pages and searches, new prices, image uploads (200 KB) and token refreshes. The shares are in
`MIX` in `benchmark.js`.

Run it only against a server and database set up for it: it creates accounts and tens of thousands of rows.

## Run it

1. Start the server with an empty database, `EMAIL_DELIVERY=console` and `AUTH_RATE_LIMIT_PER_MINUTE=100000` (all of
   the load comes from one address).
2. Create the accounts, then the data (10,000 products, 50 supermarkets, 100,000 prices):

   ```shell
   export BASE_URL=https://… PASSWORD=…   # any password of 8 characters or more
   k6 run -e BASE_URL="$BASE_URL" -e PASSWORD="$PASSWORD" -e PHASE=signup benchmark.js
   psql "$DATABASE" -f seed.sql
   ```

3. Run a profile. Each starts with a minute of warm-up that isn't counted.

   ```shell
   k6 run -e BASE_URL="$BASE_URL" -e PASSWORD="$PASSWORD" -e PROFILE=steady benchmark.js
   ```

| Profile | Load | Answers |
|---------|------|---------|
| `smoke` | 5 actions/s for 30 s | does everything work |
| `steady` | `RATE` (50) actions/s for `DURATION` (10 min) | latency at a normal load |
| `ramp` | `RATE`, then one more `RATE` every minute, 10 times | capacity: the last step with p95 under 500 ms and under 1% errors |
| `spike` | ten times `RATE` for a minute | does it recover |

The run writes `summary.md` (the table for the hosting document) and `summary.json`.

In CI, the "PriceTrack server benchmark" workflow (Actions tab) does all of this on one GitHub runner. That compares
versions of the server with each other, not hosts: the load generator, server and database share the machine.

## Comparing hosts

- Run k6 from a machine in the same region as the server, not from home.
- Use the same data and profile, and note the instance sizes.
- Run three times and report the median.
- Cold start, for hosts that scale to zero: leave it idle until it stops, then
  `curl -s -o /dev/null -w '%{time_total}\n' "$BASE_URL/ready"`, five times.
- Cost per million requests = price per hour ÷ (sustained requests per second × 3600) × 1,000,000.
