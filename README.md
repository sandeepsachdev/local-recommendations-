# Local Recommendations

A Spring Boot web app that recommends nearby doctors, physios, dentists,
hairdressers, bakeries, groceries, car service centres, chemists, coffee
shops and florists across Australian suburbs and postcodes.

Designed for mobile and desktop, with card and list views, filtering by
distance, category and rating, and photos plus opening hours for each
place.

## Quick start

Requires JDK 17+ and Maven.

```bash
mvn spring-boot:run
```

Open <http://localhost:8080>.

Search by 4-digit postcode (`2010`), suburb name (`Bondi`), or tap the
crosshair to use your device's current location.

## Data sources

The app works out of the box with a built-in demo dataset that generates
realistic looking listings for over 40 Australian suburbs (Sydney,
Melbourne, Brisbane, Perth, Adelaide, Hobart, Canberra, Darwin, plus
their popular suburbs).

To fetch live data from Google Places, supply an API key for the
[Places API (New)](https://developers.google.com/maps/documentation/places/web-service/overview):

```bash
GOOGLE_PLACES_API_KEY=your-key mvn spring-boot:run
```

When the key is set the header badge switches from "Demo data" to "Live
data" and the app calls `places:searchNearby` for each query. If the
call fails for any reason it falls back to the demo provider.

## REST API

| Method | Path | Description |
| ------ | ---- | ----------- |
| `GET`  | `/api/categories` | List of available service types |
| `GET`  | `/api/recommendations` | Search nearby places |

Query parameters for `/api/recommendations`:

- `location` – postcode or suburb (e.g. `2010` or `Bondi`)
- `lat`, `lon` – alternative to `location`
- `category` – one of the slugs from `/api/categories` (default `coffee_shop`)
- `radiusKm` – number, default `5`
- `minRating` – optional minimum star rating
- `sort` – `rating` | `distance` | `reviews`

## Project layout

```
src/main/java/com/localrecs
  controller/      REST and HTML controllers
  model/           Domain types (Place, Location, ServiceCategory…)
  service/         GeocodingService + PlacesProvider implementations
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
