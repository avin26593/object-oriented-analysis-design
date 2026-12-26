# LLD Practice

One Maven project for low-level design problems. Each problem lives in its own package under `org.superdesign.practice`.

## Layout

- `Main` is the only class in `org.superdesign.practice`. It calls one problem driver.
- Problem code lives in `org.superdesign.practice.<problem>`.
- Tests mirror that package under `src/test/java`.
- Notes live in `docs/<problem>.md`.

Switch problems by changing the driver line in `Main`.

## Problems

| Problem | Package | Notes |
| --- | --- | --- |
| LRU cache | `org.superdesign.practice.lrucache` | [docs/lrucache.md](docs/lrucache.md) |
| Rate limiter | `org.superdesign.practice.ratelimiter` | [docs/ratelimiter.md](docs/ratelimiter.md) |

`Main` currently calls `RateLimiterDriver`. The rate limiter package is a sample of the class layout only; it has no algorithm yet.

## Run

From the project root:

```bash
mvn -q test
```

Run `org.superdesign.practice.Main` from the IDE, or compile and launch it with Maven after the driver has a scenario.
