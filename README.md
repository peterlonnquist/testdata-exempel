# Testdata i test, men inte i prod

Samma `app.jar` körs i alla miljöer. I test läggs `testdata.jar` till vid uppstart
via Spring Boots `PropertiesLauncher` och `LOADER_PATH`.

| Modul      | Innehåll                                           | Prod | Test |
|------------|----------------------------------------------------|------|------|
| `app`      | Applikationen med entiteter och JPA-repon          | ja   | ja   |
| `testdata` | Testdata-API som använder entiteter och repon i app | nej  | ja   |

Beroendet går bara åt ett håll: `testdata` → `app` (`compileOnly`).

## Så fungerar det

```text
prod:  java -jar app.jar                       → appen
test:  LOADER_PATH=/tillagg java -jar app.jar   → appen + allt i /tillagg/testdata.jar
```

Fem saker samverkar:

### 1. `PropertiesLauncher` gör att jar-filer kan läggas till vid uppstart

En vanlig Spring Boot-jar startas av `JarLauncher`, som bara läser klasser inuti
jaren. I [app/build.gradle](app/build.gradle) byts `Main-Class` i manifestet till
`PropertiesLauncher`. Den läser dessutom `LOADER_PATH` (eller `-Dloader.path`) och
lägger jar-filerna där på klassvägen innan appen startar.

Är `LOADER_PATH` inte satt beter sig `PropertiesLauncher` precis som `JarLauncher`.
Därför är det samma `app.jar` i prod och test, bara miljön skiljer.

### 2. `testdata.jar` är en tunn jar med bara egna klasser

[testdata/build.gradle](testdata/build.gradle) använder bara `java`-pluginet, inte
Spring Boot-pluginet, så resultatet blir en vanlig jar och inte en körbar fat jar.
Alla beroenden är `compileOnly`: de behövs för att kompilera men följer inte med i
jaren. Vid körning finns Spring, JPA och appens klasser redan i `app.jar`, så
`testdata.jar` innehåller bara `TestdataController` och `TestdataService`. Inga
klasser finns i två versioner.

### 3. Komponentskanningen hittar testdata-klasserna automatiskt

`@SpringBootApplication` på `ExempelApplication` skannar paketet `se.org.exempel`
och alla underpaket, oavsett vilken jar klasserna ligger i. Testdata-klasserna
ligger i `se.org.exempel.testdata` och blir därför bönor utan någon konfiguration
i appen. Finns jaren inte på klassvägen finns klasserna inte, och `/testdata`
ger 404.

Samma sak gäller JPA: Spring Boot letar entiteter och repon från appens baspaket.
Lägger man `@EnableJpaRepositories` eller `@EntityScan` i `testdata` ersätts den
automatiska konfigurationen, och appens egna repon kan sluta hittas.

### 4. Testdata återanvänder appens repon i stället för egen databaslogik

`TestdataService` får `GruppRepository` injicerad, samma böna som appen själv
använder, och sparar `GruppEntitet` med den. Därför måste entiteter och repon som
testdata använder vara `public`. Resten av appen kan vara paketprivat.

Eftersom `testdata` saknar Spring Boot-pluginet sätts kompilatorflaggan
`-parameters` i rotens [build.gradle](build.gradle). Utan den vet Spring inte
parameternamnen, och `@RequestParam int antal` slutar fungera.

### 5. Bygget ser till att testdata aldrig hamnar i prod

- **Docker:** [Dockerfile](Dockerfile) har en gemensam `bas`. Steget `test` kopierar
  in `testdata.jar` och sätter `LOADER_PATH`. Steget `prod` lägger inte till
  något och ligger sist, så `docker build .` utan `--target` ger prod.
- **Lokalt:** `bootRun -Ptestdata` lägger till testdata via konfigurationen
  `lokalTestdata`, som bara används av `bootRun` och aldrig av `bootJar`.
- **Skyddsnät:** `kontrolleraProdJar` öppnar `app.jar` efter bygget och fallerar
  om den innehåller testdata-klasser eller en `testdata*.jar`. Uppgiften körs av
  `check` och därmed av `./gradlew build`.
- **Helhetstest:** [verifiera.sh](verifiera.sh) startar samma `app.jar` två
  gånger och kontrollerar att `POST /testdata/grupper` ger 404 utan
  `LOADER_PATH` och 201 med.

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

## Jenkins och OpenShift

Två varianter. Varje variant har en byggpipeline (`Jenkinsfile.bygg`) och en
deploypipeline (`Jenkinsfile.deploy`). Bygget kör `./gradlew build` en gång, pushar
imagarna och startar deploy till test. Deploypipelinen bygger ingenting.

| Variant                                    | Test kör                                  | Prod kör      | Samma image i test och prod? |
|--------------------------------------------|-------------------------------------------|---------------|------------------------------|
| [A: två images](deploy/a-tva-images/)      | `exempel-test` (app + testdata)           | `exempel`     | Nej, men samma `app.jar`     |
| [B: en image](deploy/b-en-image/)          | `exempel` + testdata via initContainer    | `exempel`     | Ja, samma digest             |

A är enklast. Välj B om det som testats ska gå till prod bit för bit.
I B lägger en initContainer in `testdata.jar` från imagen `exempel-testdata` i en
`emptyDir`, och appen får `LOADER_PATH=/tillagg`. Prod-mallen har varken det ena
eller det andra.

Deploy till prod:

- **A:** kör deployjobbet med `MILJO=prod` och samma `VERSION` som i test.
- **B:** kör deployjobbet med `MILJO=prod` utan andra parametrar. Jobbet läser
  vilken image (digest) som körs i `exempel-test` och deployar den till prod.

Skapa två Jenkins-jobb per variant och peka ut filerna i *Script Path*, t.ex.
`deploy/b-en-image/Jenkinsfile.bygg` och `deploy/b-en-image/Jenkinsfile.deploy`.
Deployjobbets namn anges i `DEPLOY_JOBB` i byggfilen. Registry, namnrymder och
verktyg (`docker`/`podman`/BuildConfig) behöver anpassas.

## Tänk på

- Testdata-koden ska ligga under appens baspaket (`se.org.exempel`).
- Entiteter och repon som testdata använder måste vara `public`.
- Lägg inte `@EnableJpaRepositories` eller `@EntityScan` i `testdata`.
- Bygg alltid båda modulerna från samma commit.
- `/testdata` saknar inloggning i exemplet.
- `kontrolleraProdJar` ingår i `build` och stoppar bygget om testdata hamnar i `app.jar`.
