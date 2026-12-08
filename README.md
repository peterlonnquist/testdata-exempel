# Testdata i test, men inte i prod

Samma `app.jar` körs i alla miljöer. I test läggs `testdata.jar` till vid uppstart
via Spring Boots `PropertiesLauncher` och `LOADER_PATH`.

| Modul      | Innehåll                                           | Prod | Test |
|------------|----------------------------------------------------|------|------|
| `app`      | Applikationen med entiteter och JPA-repon          | ja   | ja   |
| `testdata` | Testdata-API som använder entiteter och repon i app | nej  | ja   |

Beroendet går bara åt ett håll: `testdata` → `app` (`compileOnly`).

## Kom igång

Kräver Java 21.

```bash
./verifiera.sh                       # bygger och testar båda varianterna
./gradlew :app:bootRun -Ptestdata    # lokalt med testdata
./gradlew :app:bootRun               # lokalt utan testdata
```

```bash
curl -X POST "localhost:8080/testdata/grupper?antal=3"   # 404 utan testdata
curl localhost:8080/grupper
```

## Docker

```bash
./gradlew build
docker build --target prod -t exempel .
docker build --target test -t exempel-test .
```

## Tänk på

- Testdata-koden ska ligga under appens baspaket (`se.org.exempel`).
- Entiteter och repon som testdata använder måste vara `public`.
- Lägg inte `@EnableJpaRepositories` eller `@EntityScan` i `testdata`.
- Bygg alltid båda modulerna från samma commit.
- `/testdata` saknar inloggning i exemplet.
- `kontrolleraProdJar` ingår i `build` och stoppar bygget om testdata hamnar i `app.jar`.
