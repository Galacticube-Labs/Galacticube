# Руководство по добавлению кастомных иконок планет

## Как добавить свои иконки для планет

Экран выбора планет (`DestinationScreen`) поддерживает кастомные текстуры для иконок планет. Если текстура не найдена, используется программно сгенерированная иконка.

### Расположение файлов

Поместите текстуры иконок планет в следующие пути:

- **Земля:** `src/main/resources/assets/galacticube/textures/gui/planet_earth.png`
- **Луна:** `src/main/resources/assets/galacticube/textures/gui/planet_moon.png`
- **Марс:** `src/main/resources/assets/galacticube/textures/gui/planet_mars.png`

### Требования к текстурам

- **Размер:** Рекомендуется 32x32 или 64x64 пикселей
- **Формат:** PNG с прозрачностью (RGBA)
- **Стиль:** Квадратные иконки, которые будут отображаться в кнопках 40x40 пикселей

### Как это работает

1. Система сначала пытается загрузить кастомную текстуру из указанного пути
2. Если текстура найдена, она отображается
3. Если текстура не найдена, используется программно сгенерированная иконка

### Добавление новых планет

Чтобы добавить новую планету в экран выбора:

1. Откройте `src/client/java/ru/galacticube/content/rocket/client/DestinationScreen.java`
2. Добавьте новую запись в список `PLANETS`:
   ```java
   PLANETS.add(new PlanetInfo("planet_id", "gui.galacticube.destination.planet_id", "textures/gui/planet_planet_id.png"));
   ```
3. Добавьте локализацию в `ru_ru.json` и `en_us.json`
4. Добавьте обработку в `teleportPlayer` метод в `LunarRocketBlockEntity.java`
5. Создайте текстуру иконки (опционально)

### Пример

```java
// В DestinationScreen.java
PLANETS.add(new PlanetInfo("venus", "gui.galacticube.destination.venus", "textures/gui/planet_venus.png"));
```

Текстура будет загружена из: `src/main/resources/assets/galacticube/textures/gui/planet_venus.png`

