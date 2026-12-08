# TubeFetch

Paste a YouTube link and TubeFetch shows the video's title, thumbnail, tags and description, each with a copy button. YouTube does not show a video's tags on its page, and they are useful when writing titles and tags for your own videos.

Built with Spring Boot and the YouTube Data API v3.

![The details page for a video: title, thumbnail, tags and description, each with a copy button](docs/screenshots/details.png)

## How it works

1. `YtService` takes the 11-character video id out of the link with a regular expression. It accepts `watch?v=`, `youtu.be/`, `embed/` and `/v/` links.
2. It calls the YouTube Data API `videos` endpoint with `part=snippet` through `RestTemplate`, and reads the response with Jackson.
3. `YtController` puts the title, description, thumbnail and tags on the model, and Thymeleaf renders `details.html`. A link without a video id, an unknown video or an API error shows `error.html` instead.

The API key is read from the `YtApi` environment variable. It is never stored in the repository.

| Home | Error |
|---|---|
| ![The home page with a field for a YouTube link](docs/screenshots/home.png) | ![The error page shown for an invalid link](docs/screenshots/error.png) |

## Run it locally

You need Java 17 and a YouTube Data API v3 key. To get a key, create a project in the Google Cloud console, enable the YouTube Data API v3 and create an API key under APIs and Services, Credentials.

```bash
git clone https://github.com/Krushnabajaj/TubeFetch.git
cd TubeFetch
export YtApi=your-api-key
./mvnw spring-boot:run
```

On Windows, use `set YtApi=your-api-key` and `mvnw.cmd spring-boot:run`.

Then open http://localhost:8080 and paste a video link.

## Tech

Java 17, Spring Boot 3.3 (Spring MVC), Thymeleaf, Jackson, Lombok and Maven.

## Status

Built in August 2024 as a learning project. The hosted demo on Railway has been taken down, so it runs locally only.
