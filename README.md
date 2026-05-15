# Sydney Local Recommendations

> ## ⚠️ Status: not really working — needs a lot of work
>
> Be honest with yourself before you keep reading: **this app is not
> production ready**. It mostly exists as a scaffold. In its current
> state it cannot return any recommendations unless you supply a
> Google Places (New) API key, and even then it has not been tested
> end-to-end against the live API. Many features promised below are
> only partially implemented and several edge cases are unhandled.
>
> Realistically you should probably **delete this repository** and
> start over with a clearer design. If you want to keep going, the
> "Known issues / what's missing" section at the bottom is the list of
> things that would have to be fixed before it's worth shipping.

A Spring Boot web app that *intends* to recommend nearby doctors,
physios, dentists, hairdressers, bakeries, groceries, car service
centres, chemists, coffee shops and florists, scoped to Sydney
suburbs.

## Prompts used to build this

The app was built by Claude Code on the web from these prompts, in
order:

1. > Create a new spring boot app with a web interface which gives the
>    user a list of local recommendation based on their current location
>    ir postcode or Australian suburb for a good doctors,
>    physiotherapists, dentists, hairdressers, bakeries, groceries, car
>    service places, chemists, coffee shops or florists based on reviews
>    from websites like google. Include photos and opening times where
>    possible and distance to the place. Allow views where a listing
>    could just be shown or cards type views including pictures.
>    Filtering of distance and type of service should be available. It
>    should also work well on mobile devices.

2. > Don't use demo data. Forget about using local location. Just get
>    user to pick a Sydney suburb

3. > Add prompts to readme. Put in readme that this app isn't really
>    working and needs a lot of work. Perhaps should be deleted

## Quick start

Requires JDK 17+ and Maven.

```bash
GOOGLE_PLACES_API_KEY=your-key mvn spring-boot:run
```

Open <http://localhost:8080> and pick a Sydney suburb from the
dropdown.

Without the API key the UI loads but every search returns an error
message — there is no demo data fallback any more.

## REST API

| Method | Path | Description |
| ------ | ---- | ----------- |
| `GET`  | `/api/categories` | List of available service types |
| `GET`  | `/api/recommendations` | Search nearby places |

Query parameters for `/api/recommendations`:

- `suburb` – a Sydney suburb name from the dropdown (required)
- `category` – one of the slugs from `/api/categories` (default `coffee_shop`)
- `radiusKm` – number, default `5`
- `minRating` – optional minimum star rating
- `sort` – `rating` | `distance` | `reviews`

## Project layout

```
src/main/java/com/localrecs
  controller/      REST and HTML controllers
  model/           Domain types (Place, Location, ServiceCategory…)
  service/         GeocodingService + GooglePlacesProvider
src/main/resources
  templates/       Thymeleaf HTML
  static/css       Stylesheet
  static/js        Client-side controller
src/test           Spring Boot integration tests
```

## Tests

```bash
mvn test
```

The tests only exercise geocoding, the suburb list, and the error
paths. There is **no test coverage for the Google Places integration
itself**, which is the bit that actually fetches recommendations.

## Known issues / what's missing

- No real verification against the live Google Places (New) API. The
  request/response mapping was written from the documentation and may
  not match the API exactly.
- The suburb list is a hand-maintained ~140 entry seed. It will go
  stale and is missing many real Sydney suburbs. There is no
  autocomplete or fuzzy match.
- "Distance" is computed from the suburb centroid, not from the
  user's actual position. The geolocation feature was removed.
- Rate limiting, caching and API cost controls for Google Places are
  not implemented — every search hits the API.
- Error handling on the Google call is minimal (logs and returns an
  empty list).
- No persistence layer. Nothing is saved between requests.
- Accessibility, i18n, and proper analytics are all absent.
- No CI configuration.
- The "Live data" badge only reflects whether the env var is set, not
  whether the API key actually works.
- Photos from Google Places require the API key to be appended to the
  URL, which means the key is exposed to the browser. Needs to be
  proxied server-side.

If you keep this repository, treat the above as the backlog. If you
don't, `rm -rf` is a valid answer.
