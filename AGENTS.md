# AGENTS.md

## Что это

MedCalculator — приложение для расчёта педиатрических доз лекарств по возрасту и весу пациента.
Работает на Android, iOS и в браузере как устанавливаемое PWA.

Репозиторий: Kotlin Multiplatform, один общий модуль `:shared` и два платформенных приложения.

## Стек

| Компонент | Версия |
|---|---|
| Kotlin | 2.4.0 |
| Gradle | 9.3.1 |
| AGP | 9.0.0 |
| Compose Multiplatform | 1.10.3 |
| Material 3 | 1.9.0 |
| Room KMP | 2.8.4 |
| Koin | 4.2.2 |
| Kotlin Coroutines | 1.10.1 |
| Kotlinx Serialization | 1.7.3 |
| DataStore Preferences | 1.2.1 |
| Android minSdk / targetSdk | 28 / 36 |

Версии зависимостей меняй только в `gradle/libs.versions.toml`.

## Команды

Запусти тесты на JVM:

```sh
./gradlew :shared:testAndroidHostTest
```

Собери Android debug:

```sh
./gradlew :androidApp:assembleDebug
```

Запусти web-версию для разработки:

```sh
./gradlew :shared:wasmJsBrowserDevelopmentRun
```

Собери production PWA:

```sh
./gradlew :shared:wasmJsBrowserDistribution
```

Разверни PWA в Yandex Cloud Object Storage:

```sh
./scripts/deploy_web.sh
```

Загрузи готовую сборку без пересборки:

```sh
./scripts/deploy_web.sh --skip-build
```

iOS собирай в Xcode из `iosApp/iosApp.xcodeproj`. Общий код подключается как статический framework `Shared`.
Перед сборкой iOS framework собери Gradle-задачей Xcode build phase.

## Модули и source sets

```
androidApp/   Android-приложение: MainActivity, MyTracker, RuStore updates
iosApp/       iOS-приложение: SwiftUI-обёртка над Compose
shared/       общий код и UI
  commonMain/     app, core, фичи, use cases, ViewModel, Compose UI, ресурсы, Koin
  nonWebMain/     Room: база, DAO, Entity, мапперы, импорт JSON (Android + iOS)
  androidMain/    Android actual: Room builder, DataStore, Locale, Koin, тема
  iosMain/        iOS actual: Room builder, DataStore, Locale, Koin, тема, MainViewController
  wasmJsMain/     web actual: JSON-репозиторий без Room, DataStore, Koin, точка входа
  commonTest/     общие тесты: use cases, ViewModel
  androidHostTest/ тесты data-слоя на JVM: импорт JSON, DatabaseInitializer
```

Структура `commonMain`:

```text
app/                 App, AppNavigation
core/
  model/             Age, AgeUnit, Medication, DosageRegimen, Route, DosageUnit
  format/            formatAsDecimal
  domain/            LocaleRepository, PreferencesRepository, MedicationJsonSource
  data/              locale, preferences, medications, InitializationState
  ui/                theme, components, format
  platform/          expect/actual: needsManualKeyboardScroll, isWebPlatform
  di/                coreModule
feature/
  calculation/       domain, presentation, di
  medications/       domain, data, presentation, di
  about/             presentation
```

Правило: общий код клади в `commonMain`. Room и всё, что зависит от Room, — в `nonWebMain`.
Платформенный код — только в `androidMain`, `iosMain`, `wasmJsMain`.
Web не использует Room. Не добавляй Room-код в `commonMain`.
`core` не зависит от фич. `calculation` может зависеть от `medications.domain`, но не от `medications.presentation`.
`medications` не зависит от `calculation`. Общие модели препаратов и UI-компоненты бери из `core`.

## Архитектура

Слои внутри фичи и направление зависимостей:

```
presentation ──▶ domain ◀── data
```

- `presentation` вызывает use cases и ViewModel. UI не обращается к Room и DAO.
- `domain` не зависит от Compose, Room, Android и iOS API.
- `data` реализует интерфейсы репозиториев из `domain`.
- `core` не зависит от фич. Зависимости между фичами идут только в сторону `medications.domain`.

Поток данных:

```
Compose Screen ▶ ViewModel ▶ UseCase ▶ Repository ▶ Room / medications.json
                    │                       │
                    └──── StateFlow ◀───────┘
```

### Домен

- `core/model`: `Age`, `AgeUnit`, функции возраста, `Medication`, `DosageRegimen`, `Route`, `DosageUnit`.
- `feature/calculation/domain/model`: `CalculationResults`, `RouteCalculationResults`.
- Интерфейсы репозиториев: `feature/medications/domain/repository`, `core/domain`.
- Бизнес-логика: `feature/calculation/domain/usecase`, `feature/medications/domain/usecase`.

Основные use cases:

- `CalculationUseCase` — подбор режима по возрасту и весу, расчёт мг и мл, проверка максимальной дозы.
- `CalculateAndSaveUseCase` — расчёт и сохранение входных данных.
- `ValidateInputUseCase` — проверка веса и возраста, коды ошибок и тексты.
- `GetMedicationsUseCase`, `GetMedicationByIdUseCase`, `GetDosageRegimensUseCase` — чтение данных.
- `SaveStateUseCase` — запись веса, возраста, единицы возраста и препарата.

Use case — класс с `operator fun invoke`. Регистрируй его как `factoryOf`.
Репозитории и `PreferenceManager` — `single`.

### Данные

Источник истины — `shared/src/commonMain/composeResources/files/medications.json`.

- Android и iOS: JSON импортируется в Room при старте, если `VERSION_CODE` больше сохранённого.
- Web: `WebMedicationRepository` читает JSON напрямую и кеширует его в памяти.
- Room-схема: `shared/schemas/org.dishch.medcalculator.feature.medications.data.local.AppDatabase/1.json`.
- Импорт: `DatabaseInitializer.initializeDatabase`, конвертер `DataImportConverter`.
- Версию данных передаёт `MedicationsDataModule`. Сам data-слой не читает `AppConfig`.
- Маппинг Entity → Domain: функции `toDomain` в файлах Entity.
- `Route` и `DosageUnit` живут только в `core.model`. В data их нет.
- Язык названия препарата выбирает `LocaleRepository`: `ru` — русское имя, иначе латинское.

При изменении схемы Room:

1. Подними `version` в `AppDatabase`.
2. Добавь миграцию.
3. Обнови JSON-схему через сборку с KSP.
4. Проверь импорт данных на чистой установке.

### DI

Koin инициализируется один раз:

- Android: `MedCalculatorApp` → `initKoin { androidContext(...) }`.
- iOS: `iOSApp.init` → `HelperKt.doInitKoin()`.
- Web: `main()` в `wasmJsMain` → `initKoin { }`.

Модули:

- `coreModule` — `core/di`.
- `medicationsModule` — `feature/medications/di`.
- `calculationModule` — `feature/calculation/di`.
- `medicationRepositoryModule` — `nonWebMain`, Room.
- `medicationsWebModule` — `wasmJsMain`, JSON-репозиторий.
- `platformModule()` и `initializePlatformData()` — `expect/actual` по платформам.

Новый репозиторий: интерфейс в `domain`, реализация в `data`, регистрация в модуле своей фичи.
ViewModel регистрируй через `viewModelOf`.

## UI

- Только Compose Multiplatform. Отдельного UI для Android и iOS нет.
- Экраны: `feature/<name>/presentation`. Компоненты фичи: `feature/<name>/presentation/components`.
- Общие компоненты: `core/ui/components`. Тема: `core/ui/theme`.
- Цвета — `AppColors`, отступы и радиусы — `AppDimens`.
- Строки — только через `composeResources`. Не хардкодь текст в Compose.
- Английские строки: `composeResources/values/strings.xml`.
- Русские строки: `composeResources/values-ru/strings.xml`.
- Пакет сгенерированных ресурсов: `medcalculator.shared.generated.resources`.
- Иконки и изображения: `composeResources/drawable`.

Состояние:

- ViewModel хранит `MutableStateFlow` приватно.
- Наружу отдавай один `StateFlow<UiState>`. Исключение — вычисляемый флаг.
- Состояние экрана — неизменяемый `data class`.
- Не храни в ViewModel типы Compose UI, например `Color`.
- Подписка в Compose — `collectAsStateWithLifecycle()`.
- UI-события передавай лямбдами, навигацию выполняй в UI-слое.

Навигация:

- Маршруты — `@Serializable` объекты и data-классы в `app/AppNavigation.kt`.
- Маршруты централизованы в одном файле.
- Результат расчёта передаётся через сериализованную строку в маршруте.
- Выбранный маршрут дозирования хранит `CalculationResultsViewModel`.

## Локализация

- Язык интерфейса выбирает Compose Resources по системной локали.
- Язык названий препаратов определяет `LocaleHelper.getSystemLanguageCode()`.
- При добавлении строки добавь её в оба файла: `values` и `values-ru`.
- Плюральные формы оформляй через `<plurals>`, не склеивай строки вручную.

## Тесты

- Фреймворк: `kotlin.test`.
- Тесты лежат в `commonTest`, `androidHostTest`, `iosTest`.
- Тесты расчёта и валидации: `commonTest/.../feature/calculation/domain/usecase`.
- Запускай `./gradlew :shared:testAndroidHostTest`. iOS-симулятор не запускай без запроса.
- Новую бизнес-логику покрывай тестами use cases.
- Предпочитай fake-реализации репозиториев вместо моков.
- Для Flow используй `app.cash.turbine` только если добавишь зависимость в `libs.versions.toml`.

## Сборка и релиз

- `versionCode` и `versionName` заданы в `gradle/libs.versions.toml`.
- `versionCode` также управляет переимпортом `medications.json` в Room.
- Android-подпись читается из `local.properties`: `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.
- Ключ MyTracker: `MYTRACKER_SDK_KEY` в `local.properties` или переменная окружения. Без ключа аналитика отключена.
- Android публикуется в RuStore. Google Play-разрешения удалены через `tools:node="remove"` в `AndroidManifest.xml`.
- Обновления Android проверяет `RuStoreUpdateController` при старте. Ошибки проверки только логируются.
- PWA-манифест предкеша генерирует Gradle-задача `generatePrecacheManifest` после `wasmJsBrowserDistribution`.
- Секреты деплоя лежат в `.env`. Он в `.gitignore`. Шаблон — `.env.template`.
- Деплой делает `scripts/deploy_web.sh` через AWS CLI. Удаляет устаревшие объекты в бакете.

## Правила кода

1. Держи слои внутри фичи раздельными: Presentation → Domain → Data.
2. Не добавляй Android или iOS API в `commonMain`.
3. Не добавляй Compose или Room в `domain`.
4. Не раскрывай Entity и DAO за пределы `data`.
5. Не добавляй импорты из `feature` в `core`.
6. `medications` не должен зависеть от `calculation`.
7. Используй `suspend` для записи и `Flow` для чтения.
8. Не используй `GlobalScope`.
9. Проверяй отмену корутин.
10. Делай модели неизменяемыми.
11. Выноси общие элементы в `core/ui/components`.
12. Добавляй строки в оба языковых файла.
13. Пиши тесты на новую бизнес-логику.
14. Не меняй `medications.json` без проверки источников: ГРЛС, GEOTAR, реестр ЕАЭС.
15. Проверяй UI по `docs/use-cases.md`. Внешний вид не меняй без отдельной задачи.

## Навигация по коду

Для поиска используй `ast-index`:

```sh
ast-index rebuild          # один раз после клонирования
ast-index update           # после правок или смены ветки
ast-index explore "dose calculation"
ast-index symbol MainViewModel --with-content
ast-index usages MedicationRepository
```

Если индекс пуст, сначала выполни `ast-index rebuild`.
