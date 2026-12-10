# TubeFetch

Paste a YouTube link and see what the watch page hides: every tag, exact view, like and comment counts, and a checklist for the title, tags, description, hashtags and captions.

Built with Java 21 and Spring Boot 4, server-rendered with Thymeleaf.

## What it does

- **Reads any link.** Watch links, youtu.be short links, Shorts, embeds, live, mobile and music links, or a bare video id.
- **Shows the details.** Tags with a 500-character budget meter and one-click copy, exact counts, length, HD and caption flags, and the full description.
- **Checks the video.** Title length against what search shows, tag budget, description length, hashtags (YouTube ignores all of them past 60), captions and like rate.
- **JSON API.** `GET /api/videos/{id}` returns the same report. Errors are RFC 9457 problem details.

## How it is built

```
Browser ──> PageController / ApiController
                │   rate limit per visitor (HandlerInterceptor)
                ▼
            VideoService ── @Cacheable, Caffeine, 15 min ──> YouTubeClient ──> YouTube Data API v3
                │                                               (RestClient, 5 s timeouts,
                ▼                                                key in a header, never in the URL)
            VideoChecklist ──> Thymeleaf templates
```

- **VideoIdParser** pulls the 11-character id out of any link with `java.net.URI`, not a single regex.
- **YouTubeClient** maps the API response into records, parses ISO 8601 durations with `java.time.Duration`, and turns quota errors, timeouts and 5xx answers into one `YouTubeUnavailableException`.
- **Caching** keeps repeat lookups instant and saves the API's daily quota of 10,000 units.
- **Rate limiting** allows 30 lookups a minute per visitor and answers 429 with `Retry-After`.
- **Errors** become a page or a problem-details response with the right status: 400 for a bad link, 404 for a missing video, 429, and 503 when YouTube is down.

## Tests

50 tests run on every push with GitHub Actions:

- the link parser against 27 inputs, valid and invalid;
- the API client against a mock server (field mapping, the key never in the URL, quota and server errors);
- the checklist rules;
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

Then open http://localhost:8080.

## Deploy

The `Dockerfile` builds a small JRE image. `render.yaml` deploys it on Render's free plan; set `YOUTUBE_API_KEY` in the Render dashboard. The free plan sleeps when idle, so the first visit after a while takes about a minute.

## Author

[Krushna Bajaj](https://krushnabajaj.vercel.app)
