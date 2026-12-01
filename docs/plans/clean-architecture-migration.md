# Миграция на Clean Architecture + MVVM + Feature-First

> **Для исполнителя:** план выполняется по шагам. После каждого шага сборка и сценарии из `docs/use-cases.md` обязательны.

**Цель:** разложить проект по фичам, убрать зависимости domain от UI и свести состояние ViewModel к одному `UiState`, не меняя UI и поведение.

**Архитектура:** один Gradle-модуль `:shared`. Feature-First на уровне пакетов. Слои внутри фичи: `domain`, `data`, `presentation`. Общий код в `core`. Room остаётся в `nonWebMain`. Web-репозиторий остаётся в `wasmJsMain`.

**Стек:** Kotlin 2.4.0, Compose Multiplatform 1.10.3, Koin 4.2.2, Room 2.8.4, Kotlin Coroutines, Kotlinx Serialization.

**Сценарии:** `docs/use-cases.md`.

## Глобальные ограничения

- UI и UX не меняются.
- Тексты, переводы и плюральные формы не меняются.
- Цвета, размеры, отступы и порядок элементов не меняются.
- Навигация и анимации не меняются.
- Значения по умолчанию не меняются.
- Формулы расчёта не меняются.
- Формат чисел не меняется.
- `versionCode` и `versionName` не меняются без отдельной задачи.
- Room-схема не меняется без миграции.
- Web не получает Room.

## Проверка после каждого шага

1. `./gradlew :shared:allTests`
2. `./gradlew :androidApp:assembleDebug`
3. Установка APK на `emulator-5554`.
4. Прогон `UC-01`–`UC-10`.
5. Сравнение скриншотов и UI-дерева с базовой сборкой.

## Шаг 0. Базовая проверка

- [x] Собрать `androidApp-debug.apk`.
- [x] Установить APK на эмулятор.
- [x] Пройти сценарии `UC-01`–`UC-10`.
- [x] Записать результаты в `docs/use-cases.md`.

## Шаг 1. Характеризационные тесты

- [x] Тесты `CalculationUseCase`.
- [x] Тесты `ValidateInputUseCase`.
- [x] `./gradlew :shared:testAndroidHostTest` проходит.
- [x] iOS-симулятор не запускается по требованию пользователя.

**Файлы:**
- Создать: `shared/src/commonTest/kotlin/org/dishch/medcalculator/feature/calculation/domain/usecase/CalculationUseCaseTest.kt`
- Создать: `shared/src/commonTest/kotlin/org/dishch/medcalculator/feature/calculation/domain/usecase/ValidateInputUseCaseTest.kt`

**Проверить:**
- Расчёт по весу и по возрасту.
- Дозировка `MG` и `MG_PER_KG`.
- Максимальная разовая доза.
- Противопоказание при `null` дозе.
- Валидация веса: пусто, `0`, больше `150`, ниже минимума.
- Валидация возраста: пусто, `0`, больше `17` лет, больше `11` месяцев, ниже минимума.
- Сохранение текущих текстов ошибок не проверяется в domain-тестах после шага 2.

**Команда:**

```sh
./gradlew :shared:allTests
```

## Шаг 2. Развязка domain

- [x] `Route` без `StringResource`.
- [x] `CalculationResults` без Compose.
- [x] `Medication` без форматирования.
- [x] `ValidationError` содержит код и числа.
- [x] Чистые функции возраста в `core/model/Age.kt`.
- [x] Форматирование в `presentation/format`.

**Файлы:**
- Изменить: `domain/model/DosageRegimen.kt`
- Изменить: `domain/model/CalculationResults.kt`
- Изменить: `domain/model/Medication.kt`
- Изменить: `feature/calculation/domain/usecase/ValidateInputUseCase.kt`
- Создать: `core/model/Age.kt`
- Создать: `feature/calculation/presentation/format/ValidationMessage.kt`
- Создать: `feature/medications/presentation/format/RouteLabel.kt`
- Создать: `feature/calculation/presentation/format/ResultFormatting.kt`

**Действия:**
- Убрать `StringResource` из `Route`.
- Убрать `@Composable` и `stringResource` из `CalculationResults`.
- Убрать форматирование из `Medication`.
- Заменить `ValidationMessage` на код ошибки и числа.
- Перенести чистые функции возраста в `core/model/Age.kt`.
- Перенести форматирование в `presentation/format`.

**Проверка:** тексты ошибок и подписи маршрутов совпадают с базовой сборкой.

## Шаг 3. Перекладка по фичам

- [x] `app`, `core`, `feature/about`, `feature/medications`, `feature/calculation`.
- [x] Room и web-репозиторий в `feature/medications/data`.
- [x] Импорты обновлены.
- [x] Сборка и сценарии `UC-01`, `UC-02`, `UC-03`, `UC-06` проверены.

**Целевые пакеты:**

```text
app/
core/
feature/medications/
feature/calculation/
feature/about/
```

**Действия:**
- Перенести экраны, ViewModel и компоненты в фичи.
- Перенести use cases в свои фичи.
- Перенести Room и web-репозиторий в `feature/medications/data`.
- Обновить пакеты и импорты.
- Логику не менять.

**Проверка:** сборка, все сценарии, отсутствие изменений UI.

## Шаг 4. Состояние ViewModel

- [x] `ChooseMedicationUiState`.
- [x] `Color` убран из ViewModel.
- [x] `MainViewModel` без повторного чтения своего состояния.
- [x] `CalculationResultsViewModel`.
- [x] Сценарии `UC-02`, `UC-04`, `UC-06`, `UC-07`, `UC-10` проверены.

**Файлы:**
- Изменить: `feature/medications/presentation/ChooseMedicationViewModel.kt`
- Изменить: `feature/calculation/presentation/main/MainViewModel.kt`
- Создать: `feature/calculation/presentation/results/CalculationResultsViewModel.kt`

**Действия:**
- Свести поля `ChooseMedicationViewModel` в один `ChooseMedicationUiState`.
- Убрать `Color` из ViewModel.
- Свести `MainViewModel` к `combine` входных потоков.
- Убрать повторную валидацию.
- Добавить `CalculationResultsViewModel` с выбранным маршрутом.

**Проверка:** `UC-02`, `UC-04`, `UC-05`, `UC-06`, `UC-07`, `UC-08`, `UC-10`.

## Шаг 5. Модули Koin

- [x] `coreModule`.
- [x] `medicationsModule`.
- [x] `calculationModule`.
- [x] Платформенные модули данных.
- [x] Запуск и расчёт проверены.

**Файлы:**
- Изменить: `di/Koin.kt`
- Создать: `feature/medications/di/MedicationsModule.kt`
- Создать: `feature/calculation/di/CalculationModule.kt`
- Создать: `core/di/CoreModule.kt`

**Действия:**
- Разделить `useCaseModule` и `viewModelModule` по фичам.
- Оставить `platformModule()` и `initializePlatformData()` в платформенных source sets.
- Порядок инициализации не менять.

**Проверка:** запуск приложения, `UC-01`–`UC-10`.

## Шаг 6. Чистка data-слоя

- [x] Один `Route` и один `DosageUnit` в domain.
- [x] Ручной маппинг enum удалён.
- [x] Версия данных передаётся в `initializeDatabase`.
- [x] `AppConfig` убран из data-слоя.
- [x] Дубль `replaceMedicationData` удалён.
- [x] Компиляция Android, wasmJs и iosX64 проверена.

**Файлы:**
- Изменить: `feature/medications/data/local/DosageRegimenEntity.kt`
- Изменить: `feature/medications/data/local/TypeConverters.kt`
- Изменить: `feature/medications/data/repository/MedicationRepositoryImpl.kt`
- Изменить: `feature/medications/data/repository/WebMedicationRepository.kt`
- Изменить: `feature/medications/data/local/DatabaseInitializer.kt`

**Действия:**
- Оставить один enum `Route` и `DosageUnit` в domain.
- Убрать ручной маппинг enum.
- Вынести общий JSON-маппер.
- Ввести отдельную версию данных.
- Убрать `AppConfig` из data-слоя.

**Проверка:** импорт данных на чистой установке, `UC-01`–`UC-10`.

## Шаг 7. Документация

- [x] `AGENTS.md` описывает `app`, `core`, фичи и новые пути.
- [x] Правила зависимостей обновлены.
- [x] Ссылка на `docs/use-cases.md` добавлена.

**Файлы:**
- Изменить: `AGENTS.md`

**Действия:**
- Обновить карту пакетов.
- Обновить правила импортов.
- Описать feature-first и проверку сценариев.

## Риски

- Ошибки валидации могут изменить текст. Проверять скриншотами.
- Подписи маршрутов могут измениться. Проверять `UC-03`, `UC-06`, `UC-07`.
- Форматирование чисел может измениться. Проверять `UC-06`.
- Сохранение состояния может сломаться после переделки `MainViewModel`. Проверять `UC-10`.
- Цвета аватаров могут измениться после переноса `Color` из ViewModel. Проверять `UC-02`.
