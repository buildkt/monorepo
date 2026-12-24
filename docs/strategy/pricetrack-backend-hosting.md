# PriceTrack backend: hosting options, prices and benchmark

Where to run `samples/pricetrack/server`, what it costs and how fast it is. Part of the
[migration plan](../plans/2026-12-10-pricetrack-ktor-backend-migration.md) (phase 6).

**Status**

- Prices were checked on **2026-12-24** and are in US dollars unless marked, without tax. They change often: three of
  the vendors below raised prices or changed plans in 2026. Check the linked page before deciding.
- The totals are estimates from the assumptions below, not quotes.
- **No host has been benchmarked yet.** That needs accounts with each vendor. The benchmark is ready to run (see
  [Benchmark](#benchmark)); until then the instance sizes are guesses.

## Recommendation

| For | Use | About per month |
|-----|-----|-----------------|
| Demo or showcase, at no cost | Cloud Run + Neon free plan + Cloudflare R2 | $0, with a cold start after it was idle |
| Demo that always answers fast, or a small real app | One VPS with [`deploy/compose.yaml`](../../samples/pricetrack/server/deploy/compose.yaml) | €6–11, and you maintain it |
| A real app with nobody to maintain servers | Railway or Fly.io, with their PostgreSQL | $40–65 |
| Growth | Benchmark Fly.io and Railway first | $195–205 |
| Email | Resend while its free plan is enough, then Amazon SES | $0, then $0.16 per 1,000 |
| Images | Cloudflare R2, as it doesn't charge for downloads | $0 up to 10 GB |

**Is it cheaper than Supabase?** Not at every size. Supabase Pro costs about $30 for the small profile and $170 for
growth, which only the VPS clearly beats. The reasons for the own server are control, one language across app and
server, and libraries to reuse, not the bill.

**Default stack for the next project:** the Docker image, PostgreSQL, R2 for files, Resend for email, on a VPS or
Railway. Nothing in the code depends on a host: it needs a container, a PostgreSQL URL, an S3-compatible bucket and
an SMTP server.

## Assumptions

| Profile | Users / month | Requests / month | Database | Images | Traffic out | Emails |
|---------|--------------:|-----------------:|---------:|-------:|------------:|-------:|
| Hobby | 100 | 50 thousand | 1 GB | 2 GB | 4 GB | 200 |
| Small | 10,000 | 5 million | 10 GB | 50 GB | 125 GB | 5,000 |
| Growth | 100,000 | 50 million | 50 GB | 500 GB | 1,250 GB | 50,000 |

- Traffic out is 5 KB per request, plus every stored image downloaded twice. Images pass through the server, so its
  host charges for them even when they're stored in R2. That is the biggest cost for growth on several hosts. A CDN in
  front of `/api/v1/images` would remove most of it.
- Server size: 512 MB for hobby, 1 vCPU and 2 GB for small, two of those for growth.

## Cost

Monthly totals with database, image storage, traffic and email. How each was calculated is below.

| Option | Hobby | Small | Growth | Cold start | Who patches the OS and database |
|--------|------:|------:|-------:|------------|--------------------------------|
| **Supabase** (before the migration) | $25 | $31 | $169 | none on Pro | they do |
| **VPS**: Hetzner + compose | €6 | €11 + $1 | €20 + $18 | none | you, about 2 hours a month |
| **Fly.io** + Managed Postgres | $5 (with Neon's free plan) | $63 | $194 | none, or on demand if you stop idle machines | they do |
| **Railway** | $10 | $39 | $206 | none | they do for the platform; the PostgreSQL is a container you upgrade |
| **Render** | $13 | $67 | $324 | none on paid instances | they do |
| **Cloud Run** + Neon | $0 | $70 | $456 | seconds, when scaled to zero | they do |
| **AWS** Fargate + RDS | $40 | $78 | $307 | none | they do |

### How the totals add up

Object storage is R2 at the price from 2027 ($0.0185 per GB) and email is SES ($0.16 per 1,000), unless noted.

| Option | Small | Growth |
|--------|-------|--------|
| Supabase | Pro $25, Small compute +$5, 2 GB more database $0.25, email $0.80 | Pro $25, Large compute +$100, database $5.25, images $8.52, 750 GB cached traffic $22.50, email $8 |
| VPS | CX33 €8.49, backups +20%, IPv4 about €0.50; images on its disk | CX43 €15.99, the same extras; R2 $9.25, email $8 |
| Fly.io | 2 GB shared machine $17.55, Postgres Basic $38, 10 GB $2.80, R2 $0.93, traffic $2.50, email $0.80 | 2 × performance-1x $66, Postgres Starter $72, 50 GB $14, R2 $9.25, traffic $25, email $8 |
| Railway | server 1 GB and 0.3 vCPU $16, PostgreSQL 1 GB and 0.2 vCPU $14, volume $1.50, images $0.75, traffic $6.25, email $0.80 | servers 3 GB and 1.5 vCPU $60, PostgreSQL 4 GB and 1 vCPU $60, volume $7.50, images $7.50, traffic $62.50, email $8 |
| Render | Standard $25, Postgres 1 GB $19, 10 GB $3, R2 $0.93, 120 GB traffic $18, email $0.80 | 2 × Standard $50, Postgres 4 GB $55, 50 GB $15, R2 $9.25, traffic $187, email $8 |
| Cloud Run + Neon | busy half of the time: CPU $27, memory $2.40, requests $1.20; Neon 0.5 CU $19 and 10 GB $3.50; R2 $0.93, traffic $15, email $0.80 | 2 always on: CPU $95, memory $21; Neon 2 CU $155 and 50 GB $17.50; R2 $9.25, traffic $150, email $8 |
| AWS | Fargate Arm $29, load balancer about $20, RDS small $23 and storage about $2, S3 $1.15, traffic $2.25, email $0.80 | 2 × Fargate $58, load balancer about $25, RDS large $94 and storage about $6, S3 $11.50, traffic $104, email $8 |

Hobby totals: Supabase needs Pro because 2 GB of images don't fit the free plan's 1 GB; without the images it's $0.
Fly.io's free plan includes $5 of usage a month, which may cover it. Railway's $5 plan includes $5 of usage. Cloud Run
and Neon stay inside their free plans, but Neon's ends at 1 GB per project.

Numbers in "about" weren't confirmed on a vendor page: Hetzner's backup and IPv4 prices, the load balancer's usage part, and
RDS storage. The AWS compute prices are for US East; Frankfurt costs more.

## Options

**VPS (Hetzner Cloud or any other).** The cheapest, with the most included traffic (20 TB) and no lock-in. Everything
is on one machine: if it fails, the API is down until you restore it. You update the OS, PostgreSQL and backups
yourself. Hetzner raised prices by about a third in June 2026, and in October 2026 its cheap CX and CAX plans were
reported as not available to order. Any VPS with 4 GB and Docker works the same.

**Fly.io.** Runs the Docker image in many regions, close to users. Its managed PostgreSQL starts at $38, so it's
expensive for a hobby app without Neon and fair above that. Cheapest metered traffic ($0.02 per GB).

**Railway.** The least work: image, PostgreSQL and bucket in one project, billed by what they use. The PostgreSQL is a
container with a volume, not a managed high-availability database.

**Render.** Simple and predictable, with managed PostgreSQL. Traffic beyond a small allowance costs $0.15 per GB, the
most of all of these, so put images behind a CDN first.

**Google Cloud Run + Neon.** Scales to zero and back, so an idle demo costs nothing, but the first request after a
pause waits for the JVM and the database to start. Daily purges and emails sent after a response need CPU that's always
allocated ("instance-based billing"), otherwise they may stall. Prefer Neon over Cloud SQL for small databases, as
Cloud SQL never pauses.

**AWS.** The most to set up and to know, for the most control. App Runner is closed to new customers since April 30,
2026; ECS Express Mode replaces it, and adds a load balancer that costs more than the server at small sizes.

**Not compared:** Azure Container Apps, DigitalOcean and Koyeb from the plan's list. They sit between the options above
and wouldn't change the recommendation for this app; their prices weren't checked.

### Several instances

The server can run as more than one instance: sessions are in the database, migrations wait for each other, and images
are shared once `S3_BUCKET` is set. The rate limit on the auth routes counts per instance.

## Email

| Service | Free | Then |
|---------|------|------|
| [Resend](https://resend.com/pricing) | 3,000 a month, 100 a day | $20 for 50,000 |
| [Amazon SES](https://aws.amazon.com/ses/pricing/) | only general AWS credits for new accounts | $0.16 per 1,000 on the default plan since July 2026 |
| [Postmark](https://postmarkapp.com/pricing) | – | from $15 for 10,000 |
| [Brevo](https://www.brevo.com/pricing/) | 300 a day | by volume |

All of them offer SMTP, which is what the server uses, so changing means new `SMTP_*` values. Any of them needs a
domain with SPF, DKIM and DMARC records. EU data residency wasn't checked.

## Benchmark

The scripts are in [`samples/pricetrack/server/benchmark`](../../samples/pricetrack/server/benchmark/README.md): the
app's mix of requests, on 10,000 products and 100,000 prices.

**What to do**

1. Run the "PriceTrack server benchmark" workflow with `ramp`. One runner hosts everything, so it doesn't compare
   hosts, but it shows whether 1 vCPU and 2 GB are the right size.
2. Deploy to two or three of the options (suggested: a VPS, Railway and Cloud Run with Neon) and run `steady` and
   `ramp` from a machine in the same region, three times each.
3. Fill in this table with the medians.

| Host and size | p50 / p95 / p99 at 50 actions/s | Highest load with p95 < 500 ms | Cold start | Cost per million requests |
|---------------|--------------------------------|-------------------------------|------------|--------------------------|
| *not measured yet* | | | | |

The plan also lists a GraalVM native image and a comparison with the Supabase project. Neither was done: a native image
is worth trying only if Cloud Run's cold start turns out to matter, and Supabase should be measured before it's
switched off.

## Sources

Checked on 2026-12-24. Read on the vendor's own page:
[Supabase](https://supabase.com/pricing), [Fly.io](https://fly.io/pricing/), [Railway](https://railway.com/pricing),
[Render](https://render.com/pricing), [Neon](https://neon.com/pricing),
[Cloud Run](https://cloud.google.com/run/pricing), [Google Cloud traffic](https://cloud.google.com/vpc/network-pricing),
[Cloudflare R2](https://developers.cloudflare.com/r2/pricing/),
[AWS load balancer](https://aws.amazon.com/elasticloadbalancing/pricing/), and the email services above.

From search results or third parties, so check them first:

- Hetzner prices and availability: [price adjustment](https://docs.hetzner.com/general/infrastructure-and-availability/price-adjustment/),
  [Northflank](https://northflank.com/blog/hetzner-cloud-server-price-increases),
  [Bitdoze](https://www.bitdoze.com/hetzner-cloud-cost-optimized-plans/)
- Fargate: [AWS](https://aws.amazon.com/fargate/pricing/), with the rates as quoted by
  [usage.ai](https://www.usage.ai/blogs/aws/fargate-pricing/)
- RDS: [Bytebase](https://www.bytebase.com/dbcost/rds/instance/db.t4g.small.md)
- S3 storage ($0.023 per GB) and traffic ($0.09 per GB):
  [comparison](https://tech-insider.org/cloudflare-r2-vs-s3-vs-backblaze-b2-2026)
- App Runner: [availability change](https://docs.aws.amazon.com/apprunner/latest/dg/apprunner-availability-change.html)
