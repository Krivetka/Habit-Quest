# Отчёт по проекту «Habit Quest»

**Автор:** Ivan Kuliashov · 
**Тема приложения:** Трекер привычек с RPG-геймификацией.

---

## 1. Общее описание

Habit Quest — Android-приложение для отслеживания привычек с игровыми элементами.
Пользователь создаёт привычки двух типов (ежедневные и еженедельные), отмечает выполнения,
получает XP, растит уровень персонажа, копит стрики и разблокирует ачивки. Всё это
построено поверх стандартного CRUD с персистентным хранилищем на Room.

<p align="center"><img src="docs/screenshots/01-list.png" width="270"><br><em>Главный экран</em></p>

---

## 2. Тех-стек

| Компонент | Версия / реализация |
|---|---|
| Язык | Kotlin 2.0.21 |
| Инструменты сборки | AGP 8.7.3, Gradle 8.11.1, KSP 2.0.21-1.0.28 |
| UI | View + XML, ViewBinding, Material Components 1.12.0 |
| Тема | `Theme.MaterialComponents.DayNight.NoActionBar` + свой overlay Edge-to-Edge |
| Персистентность | Room 2.6.1 (KTX + KSP compiler) |
| Асинхронность | Kotlinx Coroutines 1.9.0, `Flow` / `StateFlow` |
| Архитектура | MVVM: `ViewModel` + `StateFlow` + `Repository` |
| Навигация | Явные `Intent`-ы между `Activity` (4 экрана) |
| minSdk / targetSdk | 30 / 36 |

---

## 3. Соответствие требованиям 

### 3.1. Kotlin + Android Studio ✅
Проект открывается в Android Studio, весь исходный код на Kotlin, XML-layouts стандартные.
Файлы сборки — `.gradle.kts` (Kotlin DSL).

### 3.2. Как минимум два экрана с Toolbar, заголовком, Back-навигацией ✅

В приложении **4 Activity**, каждый со своим `MaterialToolbar`:

| Activity | Заголовок Toolbar | Back-кнопка |
|---|---|---|
| `HabitListActivity` (главный, launcher) | «Habit Quest» | — (главный) |
| `HabitDetailActivity` | Название выбранной привычки | ✓ |
| `HabitEditActivity` | «Новая привычка» / «Редактирование» | ✓ |
| `CharacterActivity` | «Персонаж» | ✓ |

Back реализован через `supportActionBar?.setDisplayHomeAsUpEnabled(true)` + override
`onSupportNavigateUp()`.

<table>
<tr>
<td><img src="docs/screenshots/01-list.png" width="220"><br><em>HabitListActivity</em></td>
<td><img src="docs/screenshots/07-detail.png" width="220"><br><em>HabitDetailActivity</em></td>
<td><img src="docs/screenshots/04-edit-daily.png" width="220"><br><em>HabitEditActivity</em></td>
<td><img src="docs/screenshots/03-character.png" width="220"><br><em>CharacterActivity</em></td>
</tr>
</table>

### 3.3. Поддержка портрета и ландшафта ✅

- В `AndroidManifest.xml` **не** задан `android:screenOrientation` — приложение
  реагирует на все ориентации по умолчанию.
- Layout-файлы используют `ConstraintLayout` для гибкости.
- Для `HabitDetailActivity` есть отдельный `res/layout-land/activity_habit_detail.xml`
  с **двухпанельной раскладкой**: слева карточка с эмодзи и названием, справа —
  карточка со всеми полями и статистикой.
- Состояние переживает поворот благодаря `ViewModel` + `StateFlow`.

<table>
<tr>
<td><img src="docs/screenshots/07-detail.png" width="260"><br><em>Портрет — колонка</em></td>
<td><img src="docs/screenshots/08-detail-land.png" width="460"><br><em>Ландшафт — двухпанельная раскладка</em></td>
</tr>
</table>

### 3.4. Как минимум один экран Edge-to-Edge ✅

`HabitListActivity` реализован Edge-to-Edge согласно
[статье Avito на Habr](https://habr.com/ru/companies/avito/articles/905154/):

**Тема** `Theme.HabitQuest.EdgeToEdge` (`res/values/themes.xml`):

```xml
<style name="Theme.HabitQuest.EdgeToEdge" parent="Theme.HabitQuest">
    <item name="android:statusBarColor">@android:color/transparent</item>
    <item name="android:navigationBarColor">@android:color/transparent</item>
    <item name="android:enforceStatusBarContrast">false</item>
    <item name="android:enforceNavigationBarContrast">false</item>
</style>
```

**Код** (`HabitListActivity.kt`, метод `applyEdgeToEdgeInsets()`):

```kotlin
WindowCompat.setDecorFitsSystemWindows(window, false)
ViewCompat.setOnApplyWindowInsetsListener(binding.rootLayout) { _, insets ->
    val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
    binding.appBar.updatePadding(top = systemBars.top)
    binding.contentContainer.updatePadding(
        left = systemBars.left,
        right = systemBars.right,
        bottom = systemBars.bottom + 96
    )
    binding.fabAdd.updateLayoutParams<ViewGroup.MarginLayoutParams> {
        bottomMargin = systemBars.bottom + dp(16)
    }
    WindowInsetsCompat.CONSUMED
}
```

Что даёт:
- Статус-бар и нав-бар прозрачные, градиентный «hero-баннер» уходит под них.
- Toolbar получает top-inset и не залезает под статус-бар.
- FAB и контент списка корректно отступают от нижней навигации.

<p align="center"><img src="docs/screenshots/10-edge-to-edge.png" width="300"><br><em>Контент уходит под системные бары — статус-бар прозрачный, hero-баннер за ним</em></p>

### 3.5. Список объектов с двумя фиксированными типами ✅

Тип реализован через `enum class HabitType { DAILY, WEEKLY }` в `data/entity/HabitType.kt`.
В `Room` он сохраняется как строка через `Converters.kt`.

**Тип immutable после создания** — реализация в `HabitEditActivity.kt`:

```kotlin
binding.typeDaily.isEnabled = !state.isEditing
binding.typeWeekly.isEnabled = !state.isEditing
```

И в `HabitEditViewModel.kt`:
```kotlin
fun onType(type: HabitType) = _state.update {
    if (it.isEditing) it else it.copy(type = type)
}
```

<table>
<tr>
<td><img src="docs/screenshots/04-edit-daily.png" width="240"><br><em>Создание, тип Daily — RadioGroup активна, ниже TimePicker</em></td>
<td><img src="docs/screenshots/05-edit-weekly.png" width="240"><br><em>Создание, тип Weekly — вместо TimePicker виден NumberPicker</em></td>
<td><img src="docs/screenshots/06-edit-locked-type.png" width="240"><br><em><strong>Редактирование — RadioGroup серая, тип нельзя изменить</strong></em></td>
</tr>
</table>

### 3.6. Несколько полей у объекта ✅

Модель `Habit` (`data/entity/Habit.kt`):

| Поле | Тип | Применимость |
|---|---|---|
| `id` | `Long` | PK, авто-инкремент |
| `title` | `String` | общее |
| `description` | `String` | общее |
| `type` | `HabitType` | общее, immutable |
| `difficulty` | `Difficulty` (EASY/MEDIUM/HARD, `baseXp` 10/25/50) | общее |
| `colorHex` | `String` | из палитры 6 цветов |
| `emoji` | `String` | из каталога 12 эмодзи |
| `createdAt` | `Long` | epoch millis |
| `reminderHour` / `reminderMinute` | `Int?` | только `DAILY` |
| `targetPerWeek` | `Int?` (1..7) | только `WEEKLY` |

Дополнительные сущности:
- `Completion` — история отметок выполнения (FK на habit, `completedAt`)
- `CharacterState` — глобальное состояние персонажа (`xp`, вычисляемый `level`)

### 3.7. Список **и** таблица (переключение) ✅

`RecyclerView` в `HabitListActivity` меняет `LayoutManager` по нажатию на иконку в Toolbar:

```kotlin
binding.habitsRecycler.layoutManager = when (mode) {
    ViewMode.LIST -> LinearLayoutManager(this)
    ViewMode.GRID -> GridLayoutManager(this, 2)
}
```

Адаптер `HabitAdapter` использует два разных ViewHolder-а с разными layout-файлами:
`item_habit_row.xml` (компактная строка) и `item_habit_card.xml` (карточка с большой
иконкой). Переключение реализовано через `getItemViewType()`.

<table>
<tr>
<td><img src="docs/screenshots/01-list.png" width="280"><br><em>LinearLayoutManager — вертикальный список</em></td>
<td><img src="docs/screenshots/02-grid.png" width="280"><br><em>GridLayoutManager (2 колонки) — таблица</em></td>
</tr>
</table>

### 3.8. Полный CRUD ✅

| Операция | Реализация | Точка входа |
|---|---|---|
| **Create** | `HabitDao.insert()` через `HabitRepository.addHabit()` | FAB на списке → `HabitEditActivity` |
| **Read** | `HabitDao.observeAll(): Flow<List<Habit>>` | автообновление списка + деталей |
| **Update** | `HabitDao.update()` | меню «Редактировать» на детальном экране |
| **Delete** | `HabitDao.delete()` + `ForeignKey.CASCADE` для completions | долгий тап на карточке или меню детали, с подтверждением через `AlertDialog` |

<p align="center"><img src="docs/screenshots/11-delete-dialog.png" width="300"><br><em>Подтверждение удаления через AlertDialog</em></p>

### 3.9. Персистентное хранилище ✅

Использую Room с базой данных `habit_quest.db`:

```kotlin
@Database(
    entities = [Habit::class, Completion::class, CharacterState::class],
    version = 1
)
@TypeConverters(Converters::class)
abstract class HabitDatabase : RoomDatabase()
```

БД инициализируется через singleton-паттерн (`HabitDatabase.getInstance(context)`), при
создании автоматически добавляется строка `CharacterState(id = 1, xp = 0)` в callback-е.

**Гарантия сохранности после kill:** данные лежат в SQLite-файле внутри
`/data/data/com.example.myapplication/databases/habit_quest.db` — процесс приложения к
файлу отношения не имеет. Проверяется свайпом из recent apps + повторным запуском (см.
чек-лист, п. 8).

---

## 4. Архитектурная схема

```
┌─────────────────────────────────────────┐
│         UI слой (Activities)            │
│  HabitListActivity  HabitDetailActivity │
│  HabitEditActivity  CharacterActivity   │
└────────────────┬────────────────────────┘
                 │ observe StateFlow
┌────────────────▼────────────────────────┐
│         ViewModel слой                  │
│   Каждому экрану — свой ViewModel       │
│   MutableStateFlow<State> внутри        │
└────────────────┬────────────────────────┘
                 │ suspend / Flow
┌────────────────▼────────────────────────┐
│         HabitRepository                 │
│  markCompleted() = CompletionResult     │
│  observeHabit(id), habits, character... │
└────────────────┬────────────────────────┘
                 │
      ┌──────────┼──────────┐
      ▼          ▼          ▼
   HabitDao  CompletionDao  CharacterDao
      │          │          │
      └──────────┴──────────┘
                 │
        Room / SQLite (habit_quest.db)
```

Утилиты (`util/`) — чистые Kotlin-объекты без зависимостей от Android:
- `XpCalculator` — формула XP: `difficulty.baseXp + min(streak, 7) * 3`.
- `StreakCalculator` — вычисляет текущий и рекордный стрики по timestamp-ам.
- `ColorPalette`, `EmojiCatalog`, `AchievementCatalog` — статичные каталоги.

---

## 5. Игровая механика (уникальная часть)

- **Формула XP:** `awarded = baseXp(difficulty) + min(streak, 7) * 3`.
  Пример: HARD-привычка на 5-й день стрика даёт `50 + 5*3 = 65 XP`.
- **Уровень:** `level = 1 + xp / 100`. XP не сгорает при переходе — просто перенос.
- **Стрики** считаются по дням, а не по кол-ву отметок: несколько выполнений в один день
  = один день стрика.
- **7 ачивок** в `AchievementCatalog` — разблокируются по порогам (1/10/50/100
  выполнений и уровни 2/5/10).

<table>
<tr>
<td><img src="docs/screenshots/09-snackbar.png" width="280"><br><em>Snackbar «+28 XP · стрик 1» + счётчики Стрик/Всего обновились в реальном времени</em></td>
<td><img src="docs/screenshots/03-character.png" width="280"><br><em>Экран персонажа: уровень, XP-прогресс, статистика, ачивки (разблокированные ✓ и заблокированные 🔒)</em></td>
</tr>
</table>

---
