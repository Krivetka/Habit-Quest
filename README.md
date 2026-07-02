# Habit Quest — трекер привычек с RPG-геймификацией

Экзаменационный проект по Android-разработке. Kotlin + Room + View-based UI + Material Components.

Идентификатор проекта: **`ygbcfnm`**.

## Идея

Пользователь создаёт привычки двух типов — **ежедневные** и **еженедельные**. За каждое выполнение
персонаж получает XP, растёт в уровне и накапливает стрики. Обычный CRUD обёрнут игровым слоем,
что делает демо на защите заметнее.


## Как собрать

```bash
./gradlew assembleDebug
```

APK будет в `app/build/outputs/apk/debug/app-debug.apk`. Требования — Android 11 (API 30) и выше.

## Тех-стек

- **Kotlin** 2.0.21, **AGP** 8.7.3, **Gradle** 8.11.1
- **UI**: View + XML, `MaterialToolbar`, `MaterialCardView`, ConstraintLayout, ViewBinding
- **Данные**: **Room** 2.6.1 (KTX + KSP compiler)
- **Асинхронность**: Coroutines + Flow
- **Архитектура**: MVVM (ViewModel + StateFlow), Repository-паттерн
- **Навигация**: Intent-ы между Activity (4 экрана)

## Структура

```
app/src/main/java/com/example/myapplication/
├── data/
│   ├── entity/           # Habit, Completion, CharacterState, HabitType, Difficulty
│   ├── HabitDao, CompletionDao, CharacterDao
│   ├── HabitDatabase, Converters
│   └── HabitRepository
├── util/
│   ├── XpCalculator, StreakCalculator
│   ├── ColorPalette, EmojiCatalog
│   └── AchievementCatalog
└── ui/
    ├── list/             # HabitListActivity + Adapter + ViewModel (главный, Edge-to-Edge)
    ├── detail/           # HabitDetailActivity + ViewModel
    ├── edit/             # HabitEditActivity + ViewModel (create/edit)
    ├── character/        # CharacterActivity + ViewModel
    └── common/           # RepositoryProvider
```

## Требования и их реализация

Подробный отчёт с раскладкой по каждому пункту — см. [`REPORT.md`](REPORT.md).

Кратко:
- ✅ Kotlin + Android Studio
- ✅ 4 экрана с Toolbar, заголовком, Back-навигацией
- ✅ Портрет + ландшафт (есть `layout-land/activity_habit_detail.xml`)
- ✅ Edge-to-Edge на `HabitListActivity` (WindowInsets правильно распределены)
- ✅ 2 фиксированных типа объектов (`HabitType.DAILY` / `HabitType.WEEKLY`)
- ✅ Тип **нельзя** сменить при редактировании
- ✅ Список **и** сетка (переключение в Toolbar)
- ✅ Полный CRUD
- ✅ Персистентность через Room (переживает kill процесса)
