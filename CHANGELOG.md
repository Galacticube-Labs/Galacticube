# Changelog - Galacticube 2

## Unreleased (post-2.1.5)

_(empty)_

## Version 2.1.5 — Moon & Mars wildlife, mission log, animal suits

- **Mission Log**: gifted on first join; craft book + paper + lunar stick; 12-page guide
- **Animal Space Suit**: craft empty, charge beside an Oxygen Tank, right-click a pet; charged suit in creative
- **Vacuum mobs**: foreign mobs suffocate on vacuum worlds; natives survive home worlds; suited animals are protected
- **Moon**: Lunar Hopper, Selenite Beetle, Lunar Strider (peaceful); Crater Wight hunts at night
- **Mars**: Dust Hare, Ochre Skink, Mars Carapace (peaceful); Dust Stalker hunts
- Peaceful natives do not burn in daylight
- **Mars dust storms**: ochre sky, wind, HUD, 8s ramp, slowness/blindness at peak
- **Ceres**: dusty regolith with coherent ice plains (no ice/dust checkerboard)
- Neighbor skies: Mars/Jupiter from Ceres; tiny Mercury from Venus
- Rockets face the player on placement; trailer tow is smoother with auto-hitch

English notes: `scripts/modrinth_changelog_2.1.5.md`.

## Version 2.1.4 — Flight suit, energy net, world load

- **Rover Cargo Trailer**: towable 27-slot cart — hitch with empty hand near a Planetary Rover; sneak-open inventory
- **Titan Methane Refinery**: Methane Bucket → Rocket Fuel
- **Iapetus Ridge Survey**: bright ice ↔ dark regolith → advancement *Crossing the Terminus* + survey log
- **Flight suit**: jetpack works in all dimensions; sneak/look-up thrust from the ground; client velocity sync; charged battery required
- **Solar panel / cables**: in-block collision so cables dock; connect to solar/generator/charger; generator energy refund when network is full
- **World rejoin**: Windows `session.lock` / “No access to the world” after leaving multi-dimension saves
- Creative tabs: Earth globe icon; globes only in Galacticube tab; thicker solar pole model

English notes: `scripts/modrinth_changelog_2.1.4.md`.

## Version 2.1.3.1 — Rover climb micro-patch

- **Fix**: Planetary Rover could not climb full blocks / slabs — successful auto-step was incorrectly reverted
- Step height raised to ~1 block; climb keeps position when the curb clears

English notes: `scripts/modrinth_changelog_2.1.3.1.md`.

## Version 2.1.3 — Planetary Rover, multi-loader beta

- **Planetary Rover**: driveable LRV-style lunar rover (house-style texture, wheel anim, climb)
- **GCSounds**: rover audio + stub pack for vehicles
- Precipitation: snow only on Earth / Pluto / Triton (Venus acid rain unchanged; other worlds clear)
- Galactic Map: Reset View no longer overlaps planet labels
- Menu tabs (Create World / Options): space theme instead of vanilla dirt
- **Forge** + **NeoForge** 1.20.1 ports (beta channel alongside Fabric)

English notes: `scripts/modrinth_changelog_2.1.3.md`.

## Version 2.1.2 — House-style textures & Mars ice spikes

- All remaining planet/moon/exoplanet **block** textures converted to Galacticube house style (hand grids); Mars/Moon/Venus/Mercury kept as previously approved
- Galactic-map **GUI destination icons** updated to opaque `v3d_bevel` cubes (including all moons, Phobos, Deimos, asteroid belt); stars untouched
- Mars: rare `mars_ice_spikes` biome with vanilla ice spike / ice patch features
- Martian shrub surface spawn commented out

English notes: `scripts/modrinth_changelog_2.1.2.md`.

## Version 2.1 — Alpha Centauri & Proxima

### Proxima Centauri (new system)
- Proxima b (temperate, flares), Proxima d (scorched, short day, violent flares), Proxima c (frozen, dark)
- Red/crimson skies with Alpha Centauri A/B as bright stars; flare HUD, fog and sky tint
- Flares burn players under open sky without a thermal suit and drain batteries
- 6 research structures (stations, anomaly ruin, shelter, probe, ice outpost, dark archive)
- New blocks, ores, items (flare shard, stellar slag, dark ice shard, survey/probe/archive logs), advancements

### Alpha Centauri enhancements
- Reworked surfaces (craters, ridges, spires) on all 5 worlds, outposts and unique resources
- Verdant crystal, solar glass, frost alloy sample, Toliman oxide, Toliman scorched ore
- Unique veins / surface patches tuned down (no ore carpets)

### Sky / ascent
- Local host-star tint per system on rocket ascent (not always Sol)
- Companion stars stay solid — no fade/shrink into transparent ghosts

English notes: `scripts/modrinth_changelog_2.1.md`.

## Version 2.0.9 — Ceres & DeeDee Expedition

Ceres Occator salts / ice terrain / geological station; DeeDee craters, ice ridges, expedition camp & expanded Abyss of Oblivion. English notes: `scripts/modrinth_changelog_2.0.9.md`.

## Version 2.0.8 — Neptunian Moons

Triton (ice / geysers / cryo) and Nereid (dark cratered rock), research structures, living advancements, planet-ore placement fix, Ship Constructor overhaul. English notes: `scripts/modrinth_changelog_2.0.8.md`.

## Version 2.0.7 — Uranian Moons & DeeDee

### Miranda
- Veneneia & Inverness chevron canyons; layered stone / ice walls and giant ice scarps
- Ultra-low gravity; Absolute Zero in deep canyons (cryo suit / heater)
- Chevron Crystal, anomalous titanium, Corona geothermal stations

### Ariel / Umbriel / Titania / Oberon
- Full landable Uranian moons with distinct crusts and landmarks (Wunda, Messina / Uriel, Hamlet / Othello)
- Research probes, scan beacons, canyon / crater archives
- Uranus in the vacuum sky

### DeeDee (~92 AU)
- Vacuum `deedee_dust` / `deedee_stone` surface (strips vanilla grass/water bug)
- Distant sun scaled for ~92 AU
- Orbit index 92 on the galaxy map

### Art
- Dust/stone (and related surface blocks) = **Mars texture recolor**, not procedural noise
- Matching GUI cube icons for Umbriel / Titania / Oberon

English notes: `scripts/modrinth_changelog_2.0.7.md`.

## Version 2.0.6 — Jupiter Moons & Global Ores

### Europa / Io / Ganymede / Callisto
- Europa ice suite (packed ice, frost, lineae, chaos) + double ridges; borehole & crash-site structures
- Io volcanic relief, sulfur fields, lava caldera
- Ganymede relief + ancient crater / furrow structures
- Callisto relief + deep survey / ring-basin outpost

### Global ores
- Per-world iron / nickel / titanium / uranium ore blocks (moons, belt, Alpha Centauri, Kepler floors)

English notes: `scripts/modrinth_changelog_2.0.6.md`.

## Version 2.0.5 — Asteroid Belt

Ad Astra-style void belt with floating rocks. English notes: `scripts/modrinth_changelog_2.0.5.md`.

## Version 2.0.4 — Phobos & Deimos Update

### Mars moons (landable)
- **Phobos** — rocky regolith, crater rock, Stickney landmark crater, medium/deep craters, gravity 0.008, vacuum
- **Deimos** — darker smoother dust/regolith, shallow craters, gravity 0.005, vacuum
- Galaxy map under Mars (`selectable=true`); rocket L2+; Mars parent in sky

## Version 2.0.3 — Saturn Moons Update

### Enceladus
- Ice shell, tiger-stripe fissures, cryovolcano plumes, sub-ice ocean pockets
- Plume salt ore / salt, organic ice / shards
- Plume Outpost + Ice Research Hab structures; Plume Crawler mob
- Labyrinth structure set restored

### Titan
- Dense orange hydrocarbon haze (sky, fog, clouds)
- Methane lakes / ice, tholin dust fields, low mountains
- Hydrocarbon Worker Depot structure; tholins + hydrocarbon sludge

### Iapetus (new destination)
- Dual hemispheres (bright ice / dark regolith) + equatorial ridge
- Cassini regolith ore / samples; Cassini Ruin structure
- Galaxy map + rocket destination + vacuum sky with Saturn

### Assets
- Block/item/GUI textures regenerated with the mod’s existing pixel pipelines (v2 rock/ice, ore speckles, 16×16 moon discs)

### Fixes (post-release polish)
- Enceladus Plume Outpost / Iapetus Cassini Ruin redesigned (lab+gantry / dual-hemisphere halls)
- Methane is a real fluid (bucket, lakes, rivers) — not a solid “ice” block
- Titan Citadel rebuilt: gate → courtyard canal → barracks/refinery → arena, connected rooms + hollow towers

## Version 2.0.2 — Mercury Update

### Surface
- Gray-brown Mercury terrain to bedrock; craters and impact basins; underground cave bubbles
- Polar-band permanently shadowed ice (`mercury_ice`)

### Temperature
- Lit day side ~heat (Thermal Suit); night / shadow / polar ice ~cold (Cryogenic Suit)

### Solar storms
- Visible corona wash + sky/fog turn orange-red; battery drain; solar panels pause; HUD alerts

### Structures
- Mercury Research Station (lab + airlock + solar wing + mast)
- Mercury Crypt — connected radial solar vault (3-wide spokes)
- Abandoned Outpost, Solar Observatory, Impact Site
- Space Glass full blocks in structure windows (not thin panes)

### Resources
- Turquoise ore / Turquoise, Solar Crystal ore / Solar Crystal, Ancient Alloy (ruin loot)

### Weather (Mars / Venus)
- Mars storms: red snow flakes + wind knockback
- Venus: yellow sky, sulfuric clouds, frequent green acid rain + damage

### Fixed
- Cosmic menu backgrounds (no dirt panels on options / world select)
- Ascent from non-Earth worlds no longer flashes Earth-blue sky
- Space glass pane models / translucent render

## Version 2.0.1 — Post-2.0 patch (combined interim 2.0.1–2.0.8)

Official Modrinth release merging all interim builds after **2.0**. English notes: `scripts/modrinth_changelog_2.0.1.md`.

### ✨ Added
- **Martian shrub** / **martian fiber** on Mars plains.
- **Mars Weather Station**, **Manned Mars Weather Station**, **Mars Dust Arena** (Dust Titan).
- Specialized EVA suits (cosmic / thermal / acid / cryo / flight); tier 2+ upgrade crafts + craft guides.
- Rocket ascent sky → vacuum + stars + home planet underfoot.

### 🎨 Visual / mobs
- Space Workers — white body + cosmic suit; mummy bandage skin.
- Rocket atlases opaque; Mk IV booster pivots fixed.

### 🔧 Fixed
- Mars caves full-depth `mars_stone`; shrubs in surface replace.
- Abandoned bases grounded (surface snap + pillars); mummy surface spawn under terrain.
- Launch crash (`LivingEntityJumpAccessor`); flight suit uses look-up / sneak thrust.

## Version 2.0 — Major release (combined 2.1.x → 2.0)

Official Modrinth release that merges all work from the post-alpha line into **2.0**. Full English notes: `scripts/modrinth_changelog_2.0.md`.

### Highlights
- Ship constructor + Rockets Mk I–IV (entity models, original skins)
- Planets / skies / galactic map; Mars survival (suit, O₂, battery, dust storms)
- Lunar Sanctum, abandoned bases; dungeon bosses & guards
- Landing, worldgen, Iris cloud, and rocket rendering fixes

### Internal history (kept for reference)

## Version 2.1.30 — Фикс «левитирующих» частей ракеты *(folded into 2.0)*

### ✨ Fixed
- После `.mirrored()` сбрасывается флаг зеркала — боковые ускорители/панели больше не уезжают в воздух.
- Tier 4: снова рисуется корневой `bb_main` (боковые гондолы), раньше отбрасывался через `getChild("main")`.
- Посадка модели на площадку — как у LivingEntity (scale + offset −1.501).

## Version 2.1.29 — Свои текстуры ракет

### ✨ Changed
- **Скины ракет** — полностью оригинальные 128×128 (без семплирования/ремапа чужих текстур); модель по-прежнему на MIT-геометрии Ad Astra.

## Version 2.1.28 — Ракеты: настоящая модель Ad Astra

### ✨ Changed
- **Ракеты Mk I–IV** — Java entity-модель (порт MIT-кода Ad Astra `RocketModel`) + скины 128×128; рендер как у Ad Astra (блок / полёт / предмет в руке).
- Блочные «кубики» из 2.1.27 убраны из игрового рендера.

### ✨ Added
- **Классическая ракета** — по-прежнему со старой block-моделью.

## Version 2.1.27 — Ракеты (промежуточный блок-модель)

### ✨ Added
- Классическая ракета и черновые модели (заменены в 2.1.28).

## Version 2.1.26 — Подсказки в конструкторе

### ✨ Added
- **Чертежи Mk I–IV** — стрелки переключают схему; в пустых слотах полупрозрачные подсказки предметов.
- **Тултипы** — наведение на слот/выход показывает роль детали, нужный предмет и полный список для выбранной ракеты.

## Version 2.1.25 — Конструктор кораблей (NASA Workbench)

### ✨ Added
- **Конструктор космических кораблей** — схематический верстак как NASA Workbench: нос, 6 панелей корпуса, стабилизаторы, баки, двигатель → ракета в выходном слоте.
- **Детали**: носовой обтекатель, стабилизатор, топливный бак, двигатель (крафт на обычном верстаке).
- **Тиры Mk I–IV** по материалам корпуса (красные панели / лунное железо / марсианское железо / титан+уран).

### ✨ Changed
- Ракеты больше не крафтятся на обычном верстаке — только в конструкторе.

## Version 2.1.24 — Боссы-монстры + стражи-зомби

### ✨ Changed
- **Боссы** — больше не «скафандры»: каменные/ледяные/огненные/пустотные монстры, но с тем же качеством shading (чистые края, свечение глаз и ядра).
- **Стражи** — модель зомби (поза рук как у husk/zombie), текстуры 64×64 под zombie UV.

## Version 2.1.23 — Боссы как скафандр + фикс мумии

### ✨ Changed
- **Боссы** — текстуры в стиле скафандра: белые плиты, пурпурные швы, цветное свечение (визор, ядро, полосы) под каждого босса.
- **Мумия** — снова на модели зомби + корректная 64×64 текстура (кастомная модель ломала рендер).

## Version 2.1.22 — Мобы: качество как у Ad Astra

### ✨ Changed
- **Все мобы** — текстуры 128×128 с мягким shading (ограниченные палитры, свет сверху-слева), визоры/HUD у скафандров, без «шумного» programmer-art.
- Гуманоиды наследуют технику shading lunarian-стиля; боссы и голем — HD UV с ядром и визором.

## Version 2.1.21 — Мобы: текстуры и модели

### ✨ Changed
- **Все мобы** — новые детальные текстуры 64×64 (плиты, визоры, свечение глаз; уникальные палитры под каждого).
- **Боссы** — модель с гребнем, наплечниками и нагрудной пластиной; песчаный голем и мумия тоже обновлены.
- **Фикс путей** — текстуры wave 3–6 в `dungeon/boss` и `dungeon/guard` снова подхватываются рендерерами.

## Version 2.1.20 — Заброшенные базы

### ✨ Added
- **Луна — старая лунная база** (`abandoned_lunar_base`): обветшалый хабитат с паутиной, костями, черепами; сундуки с лунным железом, редстоуном, ракетными деталями, кислородом/батареями для апгрейда ракеты.
- **Марс — заброшенный форпост** (`abandoned_mars_outpost`): полузасыпанный пылью хабитат, спавнеры мумий, лут с марсианским железом и материалами для следующей ракеты.

## Version 2.1.19 — Скафандр (иконки)

### ✨ Changed
- **Скафандр** — детальные item-текстуры шлема, нагрудника, поножей и ботинок в стиле надеваемой брони (белый корпус, пурпурные швы, бирюзовые акценты).

## Version 2.1.18 — Слитки и руды

### ✨ Changed
- **Слитки** — ванильный iron_ingot с перекраской под лунное/марсианское железо, титан, никель, уран.
- **Руды** — камень планеты + прожилки как у ванильной руды; по 4 варианта + повороты в blockstate (луна, марс, титан, никель, уран, Энцелад).

## Version 2.1.17 — Текстуры снаряжения

### ✨ Changed
- **Инструменты, мечи, копья и броня** — база ванильного железа (копьё — трезубец), металл перекрашен: лунное железо (синий), титан, никель, уран (зелёный), марсианское железо (ржавый). Ручки оставлены деревянными.

## Version 2.1.16 — Храм Селены (проходы)

### 🔧 Fixed
- **Лестница вела в тупик** — стык с нефом на другой высоте; спуск теперь заканчивается ровно в южной двери.
- **Капеллы были за камнем** — комнаты примыкают к стенам нефа, двери прорублены; оболочки из кирпича, не сырого камня.
- **Пустой храм** — стражи и босс спавнятся отложенно после генерации чанка (+ спавнеры).

## Version 2.1.15 — Луна без зависания

### 🔧 Fixed
- **Зависание Луны / чанки не грузятся** — Храм Селены спавнил босса через `EntityType.spawn` во время worldgen → дедлок чанков. Теперь только спавнеры; `terrain_adaptation: none`; spacing 48. Пустые `structure_set` удалены.

## Version 2.1.14 — Far-chunk worldgen

### 🔧 Fixed
- **Спам `Detected setBlock in a far chunk` / `moon_cracks`** — трещины больше не тянутся на 20–69 блоков в соседние чанки; запись только в чанк origin. То же ограничение для кратеров/плато Луны и кальдер/хребтов Венеры.

## Version 2.1.13 — Посадка на Луну

### 🔧 Fixed
- **Пустой мир после ракеты (только небо)** — у измерений с `minecraft:overworld` noise выровнены `min_y`/`height` (−64/384); телепорт форс-грузит чанк и сажает на surface heightmap (или платформу, если поверхности нет).
- Отдельные `dimension_type` для Плутона, Цереры, Ганимеда и др. (раньше ошибочно ссылались на `galacticube:moon`).
- Старые чанки Луны с битой высотой нужно удалить (`DIM-galacticube_moon` / новый мир).

## Version 2.1.12 — Храм Селены

### ✨ Added
- **Храм Селены** на Луне — первая структура: кратер-храм на поверхности, колоннада, спуск в неф, боковая капеллы, круглая арена с **Хранителем Селены**. Сундуки `lunar_sanctum` / `lunar_sanctum_boss`, блок `lunar_sanctum_chiseled`.
- Исправлен пустой `structure_set` — данж реально генерируется (`/locate structure galacticube:lunar_dungeon`).

## Version 2.1.11 — Венера + карта

### ✨ Changed
- **Венера** — amplified-рельеф с лавовыми морями, кальдерами и хребтами (базальт у берегов лавы). Нужны новые чанки / новый мир.
- **Галактическая карта** — орбиты снова разнесены; зум подгоняет внешние планеты, иконки не слипаются у Солнца.

## Version 2.1.10 — Облака Iris (жёстко)

### 🔧 Fixed
- **Облака шейдеров на планетах** — `galacticube:vacuum` теперь `SkyType.END` (Iris не берёт overworld volumetric clouds); mixin отменяет `renderClouds` и форсит `CloudRenderMode.OFF` во всех мирах `galacticube:*`. Земля без изменений.

## Version 2.1.9 — Облака + шейдеры

### 🔧 Fixed
- **Облака на чужих планетах с Iris/Sodium** — `effects: galacticube:vacuum` с `cloudsHeight = NaN` (как End); empty CloudRenderer на всех мирах. На Земле (overworld) облака шейдеров без изменений.

## Version 2.1.8 — Иконки 16×16

### ✨ Changed
- **GUI планет/спутников** — снова **16×16** пиксель-арт (не 64×64 «мыло»).

## Version 2.1.7 — Солнце, карта

### 🔧 Fixed
- **Солнце внизу** — азимут дня, высота ~50°; у спутников `fixed_time` → 6000.
- **Карта за Сатурном** — орбиты влезают в экран.

## Version 2.1.6 — Небо как на Луне везде

### ✨ Changed
- **Все миры Galacticube** — тот же `GalacticSkyRenderer`, что на Луне: чёрный фон, `sun.png`, ванильные звёзды; у спутников в небе родитель (Юпитер/Сатурн/…).

## Version 2.1.5 — Дрожь камеры в ракете

### 🔧 Fixed
- **Камера в ракете** — `requestTeleport(0,0)` с relative rot flags тянул взгляд к 0°; теперь передаётся текущий yaw/pitch (дельты 0). В полёте teleport только при дрейфе позиции.

## Version 2.1.4 — Земля в небе

### 🔧 Fixed
- **Земля на Луне** — больше не в слоте ванильной Луны (`y = -100`, под горизонтом); зафиксирована высоко в небе (~42° над горизонтом).

## Version 2.1.3 — Ванильное лунное небо

### ✨ Changed
- **Лунное небо** — как в оригинальном `WorldRenderer#renderSky`: чёрный фон, звёзды (seed `10842`, 1500), поворот `Y(-90)×X(skyAngle×360)`, текстура `sun.png`, Земля вместо Луны.

## Version 2.1.2 — Ракета, карта, небо

### 🔧 Fixed
- **Камера в ракете** — позиция пилота синхронизируется без перезаписи yaw/pitch (можно крутить мышью в полёте).
- **Галактическая карта** — разнесены орбиты (Меркурий/Венера, Юпитер/Сатурн); Луна зарегистрирована и всегда рисуется у Земли.
- **Небо «липнет» к курсору** — отмена вращения как у GameRenderer (`yaw+180` / pitch), а не через неверный conjugate камеры.

### ✨ Changed
- **Лунное небо** — перерисовано: origin-facing звёзды и Солнце, плотнее Млечный Путь, Земля с фазой и мягким свечением.

## Version 2.1.1 — Лунное небо и хотфикс неба

*Патч после **2.1**: исправления клиентского неба и луны, без ломающих изменений API.*

### ✨ Added
- **Лунное небо (новый рендер)** — `GalacticSkyRenderer`: чёрный вакуум, квадратные звёзды, Млечный Путь, квадратное Солнце (~0,5°), Земля с фазой; лунный день ~29,5× длины ванильных суток.
- **Общая математика неба** — `GcSkyMath`: купол следует за камерой на любых координатах мира; отмена вращения камеры, чтобы небо не «крутилось» с головой.
- **Брендбук** — `docs/brandbook/index.html` (палитра `#2C75FF`, шрифты, UI-гайд).

### 🔄 Changed
- **Луна** — кастомный sky через `PlanetSkyConfigs.MOON` вместо старого монолитного прохода в `GCMoonRendering`.
- **Бренд UI** — акцент меню, splash, загрузка и индикатор кислорода: `#00AAFF` → `#2C75FF` (брендбук).
- **Версия** — **2.1.1** в Gradle, `fabric.mod.json`, меню и splash.

### 🔧 Fixed
- **Небо только у спавна** — сфера неба центрируется на игроке (`translateToCamera`), купол виден по всему миру.
- **Гигантское / кривое Солнце на Луне** — размер и квадратный стиль в духе Minecraft, без огромных прямоугольных слоёв.

### ⚠️ Notes
- Структуры мода по-прежнему могут быть отключены пустыми `structure_set` (см. 2.1).

## Version 2.1 — Mars survival foundation + Rocket hitbox refactor

*Официальное обозначение релиза — **2.1**. Номер **2.0.1** — то же самое содержимое (внутренняя/промежуточная метка в сборках и истории коммитов); в документации и для пользователей используется **2.1**.*

### ✨ Added
- **Mars Tech (ресурсы выживания)**:
  - `battery` (NBT: `energy`, `max_energy`, индикатор на предмете)
  - `oxygen_tank` (NBT: `oxygen`, `max_oxygen`, индикатор на предмете)
- **SpaceSuitComponent (фундамент для будущих планет)**:
  - Марс: кислород + энергия, зависимость “без энергии кислород не работает”
  - Марс: урон без шлема (проверка раз в секунду), ночной холод (замедление + урон)
- **Пылевые бури на Марсе (кастомная система)**:
  - событие раз в 5–15 минут, длительность 30–120 секунд
  - клиентский рендер пыли синхронизируется с сервером (intensity 0..1)

### 🔄 Changed
- **Rocket “one object” hitbox**:
  - убраны multipart-блоки `rocket_hitbox`
  - вместо них используется **одна невидимая сущность-хитбокс** (2×2×5.5) для взаимодействий/прицела
- **Mars visuals (datapack)**:
  - обновлены `fog/sky` цвета биома Марса (красно-оранжевый стиль)
  - `dimension_type/mars`: более “нормальная” планета (не ultrawarm), темнее ambient light
- **Процедурные текстуры блоков** (`textures/block`, 16×16): скрипт `scripts/generate_new_textures2.py` (Python/PIL) перегенерирует набор камень/пыль или камень/лёд для миров мода — в том числе **Луна** (`lunar_stone`, `lunar_dust`, `moon_rock`), **Марс** (те же пиксели, что у `generate_mars_textures.py`), Венера, Меркурий, спутники, Плуто/Церера и ледяные тела, пояса и экзопланеты из таблицы в скрипте; не покрывает отдельные блоки вроде руд и кирпичей данжа
- **Versioning/build**:
  - официальный номер релиза **2.1** в `mod_version` (Gradle), `fabric.mod.json`, строках версии в UI и на сайте
  - имя output-jar зависит от `mod_version` (без хардкода)
- **Сборка**: **Gradle 9.4.1** (wrapper), **Fabric Loom 1.10.5** (ранее 8.8 / 1.6.12) для совместимости с Gradle 9

### 🔧 Fixed
- **Server crash**: `IllegalStateException: Accessing LegacyRandomSource from multiple threads` (перевод на `ThreadLocalRandom` в местах async-конфликтов)
- **Меркурий / небо**: кастомное солнце (glow+core), без обязательной ванильной текстуры; минимальный alpha, чтобы диск не пропадал; порядок рендера со звёздами, стабильнее ночью
- **Меркурий / генерация чанков**: снижен риск «вечной» генерации — `dimension_type/mercury` не `ultrawarm`, поверхностная фича глубже снимает лаву/воду и ограничивает высоту; в **Mercury Crypt** босс и стражи через **спавнеры**, без прямого `EntityType.spawn` при построении структуры
- **Временно**: все `structure_set` Galacticube с **пустым** `structures` — структуры мода (включая `moon_base`) не генерируются; восстановить JSON из git, чтобы включить снова
- **Rocket UX**: понятные сообщения игроку при неудачном запуске (например, “не сидишь в ракете”)
- **Creative tab**: `battery` и `oxygen_tank` теперь отображаются во вкладке Galacticube

### ⚠️ Notes / Known gaps
- Звуки бурь (loop) и отдельный “HUD noise” эффект — запланировано, но ещё не добавлено.
- Хитбокс сущности ракеты сейчас прямоугольный (AABB), без сложной формы по корпусу.

## Version 1.0.2 — Foundation release (Core + Addons)

### ✨ Added
- **Addon API (stable)**:
  - Entrypoint: `galacticube:addon`
  - Public API: `ru.galacticube.api.*`
  - Events/hooks: `GalaxyInitCallback`, `SystemRegisterCallback`, `PlanetRegisterCallback`
  - Registry: `GalaxyRegistry` (systems + objects)
- **Asteroid Belt reworked**:
  - No more “planet surface” generation
  - Dimension is **void space** (flat with no layers)
  - New worldgen: `AsteroidFieldFeature` generates a cloud of small/medium asteroids
- **New global ores** (available across Galacticube worlds):
  - Titanium / Nickel / Uranium ores + ingots + recipes
- **New “worker” content**:
  - `space_worker` entity + spawn egg
  - `worker_console` / `worker_crate`
  - New surface structures: Worker Outpost + Crashed Probe
- **Galactic map improvements**:
  - Zoom + drag camera, home/reset, side-panel search
  - “You are here” and “Last route” markers
  - Earth + Gas Giants: focus/zoom inside the same map (no sub-screens)

### 🔄 Changed
- **License**: CC0 → **CC-BY-NC-ND-4.0**
- **Asteroid Belt**: represented as a belt object (not a planet) in the UI

### 🔧 Fixed
- **Wrong teleport target** (e.g., Mars sending player to Moon)
- **Rocket launch** for higher tiers (G key countdown)
- **Exit rocket during countdown** now allowed (rocket continues launch without player)
- **“Walking rocket” / wrong render state after teleport or relog**
- **Sky rendering**:
  - Mars: reduced “box walls” feeling
  - Venus: improved starfield + added dense grey clouds
- **Localization**: removed hardcoded UI/system messages; moved to lang files (ru/en)

### ⚠️ Known issues
- Some addons/content may still rely on internal classes; use `ru.galacticube.api.*` only.
- Performance may vary depending on worldgen settings and render distance.

---

## Версия 1.0.1 - Исправления и улучшения

### 🐛 Исправления
- ✅ **Исправлена проблема с текстурами панелей ракеты** — блоки теперь правильно отображаются в мире (была проблема с отсутствующими blockstates файлами)
- ✅ Добавлены blockstates файлы для всех 4 панелей ракеты (rocket_dark, rocket_metal, rocket_panel, rocket_red)

### 🔄 Изменения
- 🔄 **Переименован блок "Марсианский снег"** → **"Декоративный марсианский блок"**
  - Русский: "Марсианский снег" → "Декоративный марсианский блок"
  - Английский: "Mars Snow" → "Decorative Mars Block"

### ➕ Добавлено
- ✅ **Рецепт крафта для декоративного марсианского блока**
  - 2x2 марсианского камня = 4 декоративных марсианских блока
- ✅ **Файл RECIPES.md** — полная документация всех рецептов крафта в моде

### 📝 Документация
- ✅ Создан файл `RECIPES.md` с описанием всех рецептов крафта
- ✅ Обновлена версия мода до 1.0.1

---

## Версия 1.0.0 - Релиз (от 0.1 Alpha)

Это первый полноценный релиз Galacticube 2. Мод значительно вырос с момента первой альфа-версии 0.1, превратившись из простого прототипа в полноценный мод для космических путешествий.

### 🚀 Что было в версии 0.1 Alpha

**Galacticube 2 is a space exploration mod that expands Minecraft by adding realistic planetary travel, starting with the Moon. This mod introduces a new dimension, low gravity, vacuum survival mechanics, and the thrill of being the first to walk on an alien world — all built block by block.**

**It's not just about going to space. It's about feeling like you're there.**

#### 🌑 Что было в той версии

Это была первая публичная альфа Galacticube 2 — минимальный, но функциональный фундамент для будущего расширения. Всё необходимое для достижения Луны было там, даже если это было ещё сыро.

#### ✅ Основные возможности версии 0.1:

- **Lunar Rocket** — Крафт ракеты из железных блоков, редстоуна и обсервера. ПКМ для запуска.
- **Teleport to the Moon** — Мгновенное путешествие в новое измерение: `galacticube:moon`.
- **Low Gravity** — Прыжки выше, падение медленнее. Ощущение лунного движения.
- **Vacuum Survival** — Нет воздуха на Луне. Без шлема вы задохнётесь.
- **Glass Helmet** — Временное решение: ношение стекла как шлема позволяет дышать в космосе.
- **Lunar Blocks** — Добыча `lunar_stone` и `lunar_dust`. Луна сделана из чего-то нового.
- **Silent World** — Чёрное небо, нет погоды, нет мобов. Только вы, ваше дыхание и пустота.

**Это был не симулятор полёта — пока что.**

Но это было доказательство концепции: вы можете построить ракету, использовать её и стоять на Луне.

#### ⚠️ Ограничения версии 0.1:

- **Версия: 0.1 (Alpha)** — ранняя разработка. Ожидайте баги, изменения и отсутствующие функции.
- **Нет анимации полёта** — только телепортация. Ракета не летит; она телепортирует вас.
- **Нет системы кислорода** — стеклянный шлем был временным решением. Он отключает удушье, но нет баков или механик.
- **Нет кастомных текстур** — все блоки используют стандартные материалы Minecraft (например, серый камень, стекло).
- **Нет звуковых эффектов** — тишина была частью атмосферы (реальное лунное окружение позже).
- **Только Fabric** — работает на Minecraft 1.20.1 (Fabric). Не совместим с Forge, NeoForge или другими версиями.
- **Только одиночная игра и LAN** — поддержка мультиплеерных серверов появится в более поздних версиях.

**Это был не готовый продукт — это был первый шаг. Но он работал.**

---

## 🎉 Что нового в версии 1.0.0

### ✨ Крупные изменения

#### 🚀 Улучшенная ракета
- **Ракета Moonlet-2024** — полностью переработанная ракета с новыми блоками для крафта
- **Анимация полёта** — ракета теперь действительно летит вместе с игроком!
- **Обратный отсчёт** — 4, 3, 2, 1 перед запуском
- **Галактическая карта** — выбор планеты назначения (Земля, Луна, Марс, Венера)
- **Экран выбора назначения** — красивые квадратные иконки планет
- **Стеклянное окно** — видно игрока внутри ракеты

#### 🌍 Новые планеты
- **Марс** — новая планета с жёлтым небом, днём и ночью, марсианским камнем и пылью
- **Венера** — новая планета с жёлто-оранжевым небом, большим солнцем, без луны
- **Уникальные небеса** — каждая планета имеет свой собственный sky renderer

#### 🛡️ Система защиты
- **Полный комплект скафандра** — шлем, нагрудник, поножи, ботинки (не только шлем!)
- **Лунная Броня** — альтернатива скафандру из лунного железа
- **Кастомные текстуры** — все предметы теперь имеют собственные текстуры

#### 💨 Система кислорода и энергии
- **Полноценная система кислорода** — HUD в верхнем левом углу
- **Система энергии** — HUD в верхнем правом углу
- **Механика выживания** — потеря кислорода без шлема, урон при нулевом кислороде
- **Энергия** — тратится на планетах, Mining Fatigue при нулевой энергии

#### 🪨 Новые материалы
- **Лунное Железо** — новая руда, которая спавнится на Луне
- **Лунно-железные инструменты** — меч, кирка, топор, лопата, мотыга
- **Лунно-железное Копьё** — метательное оружие
- **Марсианские блоки** — марсианский камень и пыль
- **Венерианские блоки** — венерианский камень и пыль
- **Блоки для крафта ракеты** — тёмная панель, металлическая панель, панель, красная панель

#### 🏗️ Генерация мира
- **Кратеры** — впадины с moon_rock на дне
- **Плато** — возвышенности на поверхности
- **Трещины** — глубокие разломы
- **Руины** — разрушенные базы с лутом
- **Лунный Данж** — подземная структура с боссом и лутом
- **Поверхность Марса** — автоматическая замена блоков на марсианские
- **Поверхность Венеры** — автоматическая замена блоков на венерианские

#### 🏛️ Структуры и контент
- **Лунный Данж** — большая подземная структура с главным залом и боковыми комнатами
- **6 сундуков** с ценным лутом в данже
- **Лунный Босс** — уникальный босс в центре данжа (спавнится строго один раз)
- **Лунные Стражи** — враждебные мобы в комнатах данжа
- **Голова Лунного Босса** — трофей за победу над боссом

#### 🎨 Визуальные улучшения
- **Кастомные текстуры** — все блоки, предметы и броня имеют собственные текстуры
- **Кастомные небеса** — уникальное небо для каждой планеты
- **Звёзды** — тысячи звёзд на небе Луны
- **Солнце и луны** — кастомные небесные тела на Марсе и Венере
- **Квадратные иконки планет** — красивые иконки в галактической карте

#### 🔧 Технические улучшения
- **Серверная совместимость** — мод полностью работает на серверах
- **Сетевая синхронизация** — правильная синхронизация полёта ракеты между клиентом и сервером
- **NBT данные** — сохранение состояния ракеты и игрока
- **Оптимизация** — улучшенная производительность

### 📋 Полный список изменений

#### Добавлено:
- ✅ Ракета Moonlet-2024 с новыми блоками для крафта
- ✅ Анимация полёта ракеты
- ✅ Галактическая карта с выбором планет
- ✅ Планета Марс с уникальной генерацией
- ✅ Планета Венера с уникальной генерацией
- ✅ Полный комплект скафандра (4 части)
- ✅ Лунная Броня (альтернатива скафандру)
- ✅ Лунное Железо и все связанные предметы
- ✅ Система кислорода с HUD
- ✅ Система энергии с HUD
- ✅ Лунный Данж (структура)
- ✅ Лунный Босс (моб)
- ✅ Лунные Стражи (мобы)
- ✅ Кратеры, плато, трещины, руины на Луне
- ✅ Кастомные текстуры для всех блоков и предметов
- ✅ Кастомные небеса для всех планет
- ✅ Звёзды на небе
- ✅ Кастомные солнце и луны
- ✅ Серверная совместимость

#### Исправлено:
- ✅ Ракета теперь действительно летит (не только телепортация)
- ✅ Система кислорода работает правильно
- ✅ Гравитация применяется корректно
- ✅ Телепортация между измерениями работает стабильно
- ✅ Синхронизация состояния ракеты между клиентом и сервером

#### Улучшено:
- ✅ Производительность генерации мира
- ✅ Качество текстур
- ✅ Пользовательский интерфейс
- ✅ Стабильность мода

### 🎯 Что осталось без изменений

- Minecraft версия: 1.20.1
- Fabric Loader: 0.15.11+
- Требуется Fabric API
- Java: 17+

### 📦 Совместимость

- ✅ Одиночная игра
- ✅ LAN (локальная сеть)
- ✅ Мультиплеерные серверы
- ✅ Совместимость с другими модами (при отсутствии конфликтов)

---

## 🚀 Будущие планы

- Враждебные мобы на планетах
- Другие планеты и спутники
- Космические станции
- Улучшенная система кислорода и энергии
- Структуры на Марсе и Венере
- И многое другое!

---

**Спасибо за использование Galacticube 2! Приятной игры! 🚀🌙🔴🟠**

