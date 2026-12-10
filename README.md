# TubeFetch

Paste a YouTube video or channel link, or a #hashtag, and see what YouTube's own pages don't show: every tag, exact counts, how fast a video is growing over days, how a channel's recent uploads compare with its normal, what the top videos for a hashtag look like, and two videos side by side.

Built with Java 21 and Spring Boot 4, server-rendered with Thymeleaf.

## What it does

- **One search box.** Video links (watch, youtu.be, Shorts, embeds, live, mobile, music, or a bare id), channel links (@handle, /channel/UC..., /c/, /user/) and #hashtags each go to the right report. The box says what it found as you type.
- **Growth tracking.** Every video someone opens is saved to a database and re-checked every 3 hours for 30 days by a scheduled job. Its report then charts views over time, the views gained, and the recent pace per hour.
- **Channel report.** The last 20 uploads, each measured against the channel's median (so one viral video doesn't skew it), uploads a week, a bar chart, and which day of the week does best.
- **Hashtag explorer.** YouTube's top 25 results for a hashtag: median and average views, how many are from the last 30 days, the channels that show up most, and the hashtags used alongside it.
- **Compare two videos.** Views, views a day, like and comment rates, checklist score and shared tags, with the stronger value in each row marked.
- **Shows the details.** Tags with a 500-character budget meter and one-click copy, exact counts, views a day, likes and comments per 1,000 views, category, and the full description.
- **Finds chapters and links.** Chapters from the description (following YouTube's rules) jump to that moment; links in the description are listed by site.
- **Every thumbnail size**, each opening full size.
- **Channel and more.** Subscribers, videos and total views for the channel, plus its latest uploads.
- **Checks the video.** Title length against what search shows, tag budget, description length, hashtags (YouTube ignores all of them past 60), captions and like rate.
- **Trending.** The home page lists YouTube's top 12 for six countries and six categories, each one a click from its report.
- **Recent lookups** stay in your own browser (local storage), never on the server.
- **Plays in place.** The video loads from youtube-nocookie.com only when you press play.
- **Light and dark.** Follows the system setting until you pick one, then remembers it.
- **JSON API.** Every report is also JSON: `/api/videos/{id}`, `/api/videos/{id}/history`, `/api/channels/{channel}`, `/api/hashtags/{tag}`, `/api/compare?a=&b=`. Errors are RFC 9457 problem details. See `/developers`.

## How it is built

```
Browser ──> PageController / ApiController
                │   rate limit per visitor (HandlerInterceptor)
                ▼
            VideoService ── @Cacheable, Caffeine, 15 min (videos, trending, channels, uploads) ──> YouTubeClient ──> YouTube Data API v3
                │                                               (RestClient, 5 s timeouts,
                ▼                                                key in a header, never in the URL)
            VideoChecklist, ChannelReport, HashtagReport, VideoComparer ──> Thymeleaf templates

Tracker ── @Scheduled every 3 h ──> YouTubeClient (50 ids a call)
   │
   ▼
SnapshotRepository (JdbcClient, plain SQL) ──> H2 in memory, or PostgreSQL via DATABASE_URL
```

- **VideoIdParser** pulls the 11-character id out of any link with `java.net.URI`, not a single regex.
- **YouTubeClient** maps the API response into records, parses ISO 8601 durations with `java.time.Duration`, and turns quota errors, timeouts and 5xx answers into one `YouTubeUnavailableException`.
- **DescriptionParser** reads chapters and links out of the description.
- **Tracker** records a snapshot of views, likes and comments when a video is opened (at most one per 30 minutes) and a scheduled job refreshes every video viewed in the last 30 days in batches of 50, one API unit per batch. Videos nobody opens for 30 days are dropped.
- **SearchQuota** caps hashtag searches (100 API units each) at 60 a day, reset at midnight Pacific time when YouTube resets its quota; results are cached for 6 hours.
- **Caching** keeps repeat lookups and the trending lists instant and saves the API's daily quota of 10,000 units.
- **Rate limiting** allows 30 lookups a minute per visitor and answers 429 with `Retry-After`.
- **Errors** become a page or a problem-details response with the right status: 400 for a bad link, 404 for a missing video, 429, and 503 when YouTube is down.

## Tests

103 tests run on every push with GitHub Actions:

- the video link parser against 27 inputs and the channel and hashtag parsers, valid and invalid;
- the channel and hashtag reports, growth maths and the video comparison;
- the snapshot SQL against a real H2 database built from `schema.sql`;
- the API client against a mock server (field mapping, the key never in the URL, quota and server errors);
- the checklist rules, chapter and link parsing, and number formatting;
- the rate limiter with a controllable clock;
- the pages and the API with MockMvc, including every error status.

```bash
./mvnw verify
```

## Run it locally

You need Java 21 and a YouTube Data API v3 key from the [Google Cloud Console](https://console.cloud.google.com/apis/library/youtube.googleapis.com).

```bash
echo "YOUTUBE_API_KEY=your-key" > .env   # .env is git-ignored
./mvnw spring-boot:run
```

Then open http://localhost:8080. Snapshots go to an in-memory H2 database unless `DATABASE_URL` (plus `DATABASE_USER` and `DATABASE_PASSWORD`) points at PostgreSQL.

## Deploy

The `Dockerfile` builds a small JRE image. `render.yaml` deploys it on Render's free plan; set `YOUTUBE_API_KEY` in the Render dashboard. For growth history that survives restarts, also set `DATABASE_URL` to a free PostgreSQL database (Neon or Supabase, as `jdbc:postgresql://...`); without it, history lives in memory. The free plan sleeps when idle, so the first visit after a while takes about a minute.

## Author

[Krushna Bajaj](https://krushnabajaj.vercel.app)
