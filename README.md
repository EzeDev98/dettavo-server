<h1 align="center">Dettavo Server</h1>

<p align="center"><b>The local service behind Dettavo: edit audio and video by editing the transcript, entirely on your Mac.</b></p>

<p align="center">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.1.2" src="https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white">
  <img alt="Maven" src="https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white">
  <img alt="FFmpeg 7+" src="https://img.shields.io/badge/FFmpeg-7%2B-007808?logo=ffmpeg&logoColor=white">
  <img alt="whisper.cpp 1.9.5" src="https://img.shields.io/badge/whisper.cpp-1.9.5-412991">
  <img alt="Storage: JSON files" src="https://img.shields.io/badge/Storage-JSON%20files-4B5563">
  <img alt="macOS" src="https://img.shields.io/badge/Platform-macOS-000000?logo=apple&logoColor=white">
</p>

## Table of Contents

- [Project Overview](#project-overview)
- [The Problem](#the-problem)
- [The Solution](#the-solution)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Module Architecture](#module-architecture)
- [Folder Structure](#folder-structure)
- [Core Flow](#core-flow)
- [Security](#security)
- [API Overview](#api-overview)
- [Error Handling](#error-handling)
- [Configuration](#configuration)
- [Running Locally](#running-locally)
- [Testing](#testing)
- [Deployment](#deployment)
- [Author](#author)

## Project Overview

Dettavo is a transcript-based audio and video editor. You add recordings, Dettavo transcribes them on your own machine, and you edit by editing the text: remove words, shorten pauses, cut silences, split clips and arrange them on a timeline. The result is exported as MP4, MP3 or WAV.

This repository is the server: a Spring Boot service on `http://localhost:2060` that stores projects, runs FFmpeg and whisper.cpp, and serves the API. The app itself is [dettavo-client](https://github.com/EzeDev98/dettavo-client), which runs on `http://localhost:2061`. The two are linked only by configuration.

Design decisions are recorded in [docs/decisions.md](docs/decisions.md).

## The Problem

- Cutting filler words, repeats and long pauses out of a recording on a waveform timeline is slow.
- Cloud transcription editors need the recording uploaded to someone else's servers.
- Large recordings and hundreds of small cuts are hard to keep in sync between audio and video.
- Long transcriptions and exports are lost when the tool is closed or crashes halfway.

## The Solution

- Speech is transcribed locally with whisper.cpp, and every word and pause becomes a token that can be removed.
- Everything stays on the Mac: the service listens on `127.0.0.1` only and keeps projects in `~/Dettavo`.
- One planner on the server turns the saved edits into exact keep segments, and one FFmpeg run exports them.
- Work is done in queued jobs that report progress, can be cancelled, and resume after a restart.

## Features

- Projects stored as plain files: one `project.json` per project, written atomically with a backup.
- Raw streaming uploads, with a disk space check before the upload starts.
- Media preparation: 16 kHz mono audio for transcription, a thumbnail, and a playback proxy (at most 720 px tall).
- Transcription in 10-minute chunks with a 2-second overlap; finished chunks are reused when a job is retried or resumed.
- Word edges tightened onto real speech, and words grouped into paragraphs.
- Edit state saved whole with optimistic locking: the revision travels as `ETag` and `If-Match`.
- Token cuts, pause trims, padding, manual and silence range cuts, and splits.
- Export to MP4, MP3 or WAV in Standard or High quality, checked with ffprobe before the file is kept.
- A job queue with progress, time estimates, cancellation, and server-sent events per job and per project.
- Waveform levels and a filmstrip image for the timeline, built on first request.
- Tool detection at startup; a missing tool never stops the service and is reported with its fix.
- Swagger UI and development endpoints under the `dev` profile.

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1.2 (Web MVC, Validation), virtual threads |
| Build | Maven (wrapper included) |
| API docs | springdoc-openapi 3.1.0 (dev profile only) |
| Boilerplate | Lombok |
| Media | FFmpeg and FFprobe 7 or newer, with `h264_videotoolbox`, `libx264` and `libmp3lame` |
| Speech to text | whisper.cpp (`whisper-cli` 1.9.5) with the `ggml-small.en` model |
| Storage | JSON and media files in the workspace folder; no database |
| Live updates | Server-sent events |
| Platform | macOS |

## System Architecture

```mermaid
flowchart LR
    Client["dettavo-client<br/>React PWA on localhost:2061"]

    subgraph Server["dettavo-server on 127.0.0.1:2060"]
        Filter["LocalOnlyFilter<br/>Host and Origin checks"]
        Api["REST controllers<br/>/api/v1"]
        Events["Server-sent events"]
        Jobs["Job queue<br/>one heavy job at a time"]
        Store["ProjectStore<br/>project.json"]
        Runner["Native process runner"]
    end

    subgraph Tools["Native tools"]
        Ffmpeg["FFmpeg and FFprobe"]
        Whisper["whisper-cli"]
    end

    Workspace[("Workspace<br/>~/Dettavo")]

    Client -->|"HTTP and CORS"| Filter
    Filter --> Api
    Events -->|"job events"| Client
    Api --> Store
    Api --> Jobs
    Jobs --> Events
    Jobs --> Store
    Jobs --> Runner
    Runner --> Ffmpeg
    Runner --> Whisper
    Store <-->|"read and write"| Workspace
    Ffmpeg --> Workspace
    Whisper --> Workspace
```

## Module Architecture

```mermaid
flowchart TB
    subgraph Feature["feature"]
        Project["project<br/>projects, clips, edits"]
        Media["media<br/>upload, probe, proxy, levels, filmstrip"]
        Transcription["transcription<br/>chunks, whisper, words, paragraphs"]
        Edit["edit<br/>edit plan"]
        Export["export<br/>plan, filter graph, encode"]
        Job["job<br/>queue, events"]
        System["system<br/>tool status"]
    end

    subgraph Common["common"]
        Process["process<br/>runner, tool locator"]
        File["file<br/>workspace paths, atomic writes"]
        Security["security<br/>local-only filter"]
        Exception["exception<br/>error codes, handler"]
    end

    Config["config<br/>paths, properties, CORS"]

    Media --> Project
    Media --> Job
    Media --> Transcription
    Transcription --> Project
    Transcription --> Media
    Project --> Media
    Transcription --> Job
    Edit --> Project
    Edit --> Media
    Export --> Edit
    Export --> Media
    Export --> Job
    Project --> Job
    Job --> Project
    System --> Process
    Feature --> Common
    Feature --> Config
    Common --> Config
```

## Folder Structure

```
dettavo-server/
├── docs/
│   └── decisions.md              # Design decisions for the server and the client
├── scripts/
│   └── install-tools.sh          # Installs FFmpeg, whisper-cli and the speech model
├── src/main/java/com/dettavo/
│   ├── DettavoApplication.java   # Entry point
│   ├── config/                   # API paths, typed settings, CORS
│   ├── common/
│   │   ├── exception/            # Error codes, exceptions, global handler
│   │   ├── file/                 # Workspace paths, atomic writes, name sanitising, cleanup
│   │   ├── process/              # Native process runner, tool detection
│   │   └── security/             # Host and Origin filter, filter error writer
│   └── feature/
│       ├── edit/                 # Edit planner: cuts and keep segments
│       ├── export/               # Export plan, filter graph, encoder options, export files
│       ├── job/                  # Job queue, job state, server-sent events
│       ├── media/                # Upload, probe, audio, thumbnail, proxy, levels, filmstrip
│       ├── project/              # Projects, clips, edits, project.json store
│       ├── system/               # Tool and model status
│       └── transcription/        # Chunking, whisper, word clean-up, pauses, paragraphs
├── src/main/resources/
│   ├── application.properties    # All settings
│   └── application-dev.properties  # Dev profile: Swagger UI and debug logs
├── src/test/                     # Context load test
└── pom.xml
```

Each feature is split into `dto`, `enums`, `service`, `web` and `event` packages as needed.

The workspace on disk:

```
~/Dettavo/
├── models/                       # Speech model
├── tools/whisper.cpp/            # whisper.cpp source and build
├── logs/                         # Logs of development tool checks
└── projects/<projectId>/
    ├── project.json              # Clips, transcripts, edits, last 20 job summaries
    ├── clips/<clipId>/source/    # The uploaded file, never modified
    ├── clips/<clipId>/cache/     # Audio, proxy, thumbnail, levels, filmstrip, whisper chunks
    ├── exports/                  # Finished exports
    └── logs/<jobId>.log          # One log per job
```

## Core Flow

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant S as Server
    participant Q as Job queue
    participant F as FFmpeg
    participant W as whisper-cli

    C->>S: POST /projects
    S-->>C: 201 project, ETag revision
    C->>S: POST /projects/{id}/clips
    Note right of S: Disk space check
    S-->>C: 201 clip c01, state EMPTY
    C->>S: PUT /clips/c01/source, raw body
    S->>F: ffprobe, an audio stream is required
    S->>Q: queue PREPARE_MEDIA
    S-->>C: 202 clip, state PREPARING
    C->>S: GET /projects/{id}/events
    Q->>F: audio 16 kHz, thumbnail, proxy
    Q-->>C: job events with progress
    Q->>W: TRANSCRIBE, chunk by chunk
    Q-->>C: job SUCCEEDED, clip READY
    C->>S: PUT /projects/{id}/edits, If-Match revision
    S-->>C: 200 new revision, ETag
    C->>S: POST /projects/{id}/export
    S->>Q: queue EXPORT
    S-->>C: 202 job
    Q->>F: one run with a filter graph file
    Q->>F: ffprobe checks streams and length
    Q-->>C: job SUCCEEDED
    C->>S: GET /projects/{id}/exports/{fileName}
    S-->>C: 200 file
```

## Security

There are no accounts, keys or pairing. The service is protected by where it listens and by what it accepts.

- **Loopback only.** `server.address` is `127.0.0.1`, so nothing outside the machine can connect.
- **Host check.** Every request must carry a `Host` header of `127.0.0.1:<port>` or `localhost:<port>`; anything else gets `403 HOST_NOT_ALLOWED`. This blocks DNS rebinding.
- **Origin check on writes.** `POST`, `PUT`, `PATCH` and `DELETE` must come from an origin in `app.security.allowed-origins` (default `http://localhost:2061`); anything else gets `403 ORIGIN_NOT_ALLOWED`.
- **CORS.** `/api/**` allows only the configured origins, the headers `Content-Type`, `If-Match`, `X-File-Name` and `Range`, and caches preflights for one hour.
- **Response headers.** Every response carries `X-Content-Type-Options: nosniff` and `Referrer-Policy: no-referrer`.
- **Paths.** Every path is resolved inside the workspace and refused otherwise. Uploaded file names are reduced to letters, digits, dot, underscore, space and hyphen, at most 120 characters. Clip ids and export file names are validated before they touch the disk.
- **Processes.** Tools are started from an argument list, never a shell string, with an explicit environment (`PATH` from `app.tools.search-path`, plus `HOME`, `USER`, `TMPDIR` and `LANG`).
- **Limits.** One heavy job runs at a time, one job per clip and one export per project. An upload is refused unless the disk has 1.5 times its size plus a 2 GB reserve.

## API Overview

All paths start with `/api/v1`.

| Method | Path | Purpose |
|---|---|---|
| GET | `/system/status` | Tools, encoders and model found; `?refresh=true` looks again |
| GET | `/projects` | List projects, most recently changed first |
| POST | `/projects` | Create a project |
| GET | `/projects/{projectId}` | Open a project; `ETag` holds the edits revision |
| PATCH | `/projects/{projectId}` | Rename a project |
| DELETE | `/projects/{projectId}` | Delete a project and its files |
| PUT | `/projects/{projectId}/edits` | Save the edit state; needs `If-Match` |
| POST | `/projects/{projectId}/clips` | Register a clip before its upload |
| DELETE | `/projects/{projectId}/clips/{clipId}` | Delete a clip, its jobs, edits and files |
| PUT | `/projects/{projectId}/clips/{clipId}/source` | Upload the file as a raw body with `X-File-Name` |
| POST | `/projects/{projectId}/clips/{clipId}/prepare` | Rebuild the clip's cache |
| POST | `/projects/{projectId}/clips/{clipId}/transcribe` | Retry the clip's transcription |
| GET | `/projects/{projectId}/clips/{clipId}/media/proxy` | Playback copy, with `Range` support |
| GET | `/projects/{projectId}/clips/{clipId}/media/thumbnail` | Thumbnail of a video clip |
| GET | `/projects/{projectId}/clips/{clipId}/media/levels` | Audio levels for the waveform |
| GET | `/projects/{projectId}/clips/{clipId}/media/filmstrip` | Filmstrip layout and status |
| GET | `/projects/{projectId}/clips/{clipId}/media/filmstrip/image` | Filmstrip image |
| POST | `/projects/{projectId}/export` | Start an export: `format` MP4, MP3 or WAV; `quality` STANDARD or HIGH |
| GET | `/projects/{projectId}/exports` | List finished exports, newest first |
| GET | `/projects/{projectId}/exports/{fileName}` | Download an export |
| POST | `/projects/{projectId}/exports/{fileName}/reveal` | Show an export in Finder |
| GET | `/projects/{projectId}/events` | Server-sent events for every job of a project |
| GET | `/jobs/{jobId}` | Job state |
| POST | `/jobs/{jobId}/cancel` | Cancel a job |
| GET | `/jobs/{jobId}/events` | Server-sent events for one job |

Under the `dev` profile only:

| Method | Path | Purpose |
|---|---|---|
| GET | `/projects/{projectId}/edit-plan` | The edit plan of the saved edits |
| GET | `/projects/{projectId}/export-plan` | The export plan |
| GET | `/projects/{projectId}/export-plan/filtergraph` | The filter graph an export would write |
| POST | `/dev/projects/{projectId}/export-broken` | An export that must fail its final check |
| POST | `/dev/projects/{projectId}/clips/{clipId}/sleep` | Queue a sleep job |
| POST | `/dev/projects/{projectId}/clips/{clipId}/chunks` | Write a clip's chunk audio files |
| GET | `/dev/ffmpeg-version` | Run `ffmpeg -version` through the process runner |

Swagger UI is at `http://localhost:2060/swagger-ui.html` under the `dev` profile.

## Error Handling

Errors are RFC 9457 problem details with an extra `code`. A write from an origin that is not allowed returns:

```json
{
  "type": "about:blank",
  "title": "Forbidden",
  "status": 403,
  "detail": "Origin http://example.com is not allowed",
  "instance": "/api/v1/projects",
  "code": "ORIGIN_NOT_ALLOWED"
}
```

| Code | Status | Meaning | Extra fields |
|---|---|---|---|
| `INVALID_REQUEST` | 400 | The request is malformed or names something that is not in the project | |
| `HOST_NOT_ALLOWED` | 403 | The `Host` header is not an allowed host | |
| `ORIGIN_NOT_ALLOWED` | 403 | A write came from an origin that is not allowed | |
| `NOT_FOUND` | 404 | No such endpoint | |
| `PROJECT_NOT_FOUND` | 404 | No such project | |
| `CLIP_NOT_FOUND` | 404 | No such clip in the project | |
| `JOB_NOT_FOUND` | 404 | No such job | |
| `MEDIA_NOT_FOUND` | 404 | The media file or export does not exist yet | |
| `METHOD_NOT_ALLOWED` | 405 | The endpoint does not accept this method | |
| `CLIP_STATE_CONFLICT` | 409 | The clip's state does not allow the action | |
| `REVISION_CONFLICT` | 409 | The edits were saved elsewhere first | `currentRevision` |
| `HEAVY_JOB_ALREADY_QUEUED` | 409 | The clip already has a job, or the project an export | |
| `INSUFFICIENT_DISK_SPACE` | 413 | Not enough free disk space for the upload | `requiredBytes`, `availableBytes` |
| `UNSUPPORTED_CONTENT_TYPE` | 415 | The request body type is not supported | |
| `UNSUPPORTED_MEDIA` | 422 | The file cannot be read or has no audio track | |
| `TOOL_FAILED` | 500 | A native tool could not start, failed or timed out | `tool`, `logFile` |
| `INTERNAL_ERROR` | 500 | Unexpected error; see the server log | |

## Configuration

Every setting is in `src/main/resources/application.properties`. These environment variables override the common ones:

| Variable | Setting | Default | Purpose |
|---|---|---|---|
| `PORT` | `server.port` | `2060` | Port the service listens on |
| `APP_WORKSPACE_DIR` | `app.workspace-dir` | `~/Dettavo` | Where projects, models and logs live |
| `FFMPEG_PATH` | `app.tools.ffmpeg` | searched | Absolute path of `ffmpeg` |
| `FFPROBE_PATH` | `app.tools.ffprobe` | searched | Absolute path of `ffprobe` |
| `WHISPER_CLI_PATH` | `app.tools.whisper-cli` | searched | Absolute path of `whisper-cli` |
| `WHISPER_MODEL_PATH` | `app.tools.whisper-model` | `~/Dettavo/models/ggml-small.en.bin` | Speech model file |
| `WHISPER_THREADS` | `app.transcription.threads` | `4` | Threads whisper uses |
| `WHISPER_BEAM_SIZE` | `app.transcription.beam-size` | `5` | Beam search width; `0` leaves whisper's default decoding |
| `ALLOWED_ORIGINS` | `app.security.allowed-origins` | `http://localhost:2061` | Origins allowed to call the API |

"Searched" means the tool is looked for in `app.tools.search-path`: `/opt/homebrew/bin`, `/usr/local/bin`, `/usr/bin`.

`scripts/install-tools.sh` also reads `APP_WORKSPACE_DIR` and `WHISPER_MODEL_PATH`, plus:

| Variable | Default | Purpose |
|---|---|---|
| `WHISPER_CPP_REF` | `v1.9.5` | whisper.cpp version to build |
| `TOOLS_LINK_DIR` | `/usr/local/bin` | Folder on your `PATH` where `whisper-cli` is linked |

Any other `app.*` setting can be changed in two ways:

- **Machine-specific overrides.** Put them in `src/main/resources/application-local.properties` (git-ignored) and run with the `local` profile.
- **One run only.** Pass the setting on the command line, for example `--app.transcription.threads=8`.

If you change the port or the client's address, change `VITE_API_BASE_URL` in the client's `.env` and `ALLOWED_ORIGINS` here to match.

## Running Locally

Requirements: macOS, Java 21, git and python3 (`xcode-select --install`), and about 1 GB free for the tools and the speech model.

```bash
git clone https://github.com/EzeDev98/dettavo-server.git
cd dettavo-server
./scripts/install-tools.sh
./mvnw spring-boot:run
```

`install-tools.sh` is safe to run again. It creates the workspace, keeps an existing FFmpeg 7 or newer (Homebrew is only a fallback), builds `whisper-cli` from source, and downloads the speech model (about 465 MB). It reports on Java and Node but never installs them.

For Swagger UI, the development endpoints and debug logs:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Then start [dettavo-client](https://github.com/EzeDev98/dettavo-client) and open `http://localhost:2061`.

## Testing

```bash
./mvnw test
```

The suite has one test, which checks that the application context loads.

## Deployment

Dettavo is a local service, so deploying it means building the jar and running it on the same Mac as the client:

```bash
./mvnw package
java -Xmx512m -jar target/dettavo.jar
```

Leave it running while you use Dettavo. It listens on `127.0.0.1` only and is not meant to be exposed to a network.

## Author

**Eze Moses John** · [github.com/EzeDev98](https://github.com/EzeDev98)
