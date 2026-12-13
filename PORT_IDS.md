# PORT_IDS.md — Ars Nouveau: Extended Glyphs 1.9 (Forge 1.20.1) → NeoForge 1.21.1

Документ Этапа 0 по ТЗ PORT v1.0 (раздел 3). Создан **до написания любого кода порта**. Назначение: по этому файлу без кода можно понять, что именно портируется, под какими ID и через какие классы Ars Nouveau.

Как читать отметки о достоверности:

* **[ПРОЧИТАНО]** — факт взят из исходников, перечисленных в 0.1; рядом указан файл и строка.
* **[ПРОВЕРЕНО]** — факт проверен инструментом (git, sha256, javap, запуск).
* **[НЕ ПРОВЕРЕНО]** — статический вывод, который нельзя подтвердить чтением трёх разрешённых источников; идёт в раздел 0.7 «НЕЯСНО» с двумя вариантами.

Обозначения путей в цитатах: `ORIG/` — корень `src/main/java/com/insider/ars_extended_glyphs/` оригинала; `AN513/` — корень `src/com/hollingsworth/arsnouveau/` внутри `ars_nouveau-1.21.1-5.13.4-sources.jar`; `AN514/` — то же для `5.14.0`.

---

## Сводка: что портируется

| Что | Значение |
|---|---|
| modid | `ars_extended_glyphs` (без изменений) |
| Версия порта | `2.0.0-port` (в оригинале `mod_version=1.9`) |
| Пакет Java | `com.insider.ars_extended_glyphs` (как в оригинале) |
| Глифы | **17** = 15 эффектов + 1 форма + 1 аугмент (в ТЗ ожидается 16 + 1 + 1 = 18; расхождение объяснено в 0.2) |
| Собственные предметы | 18 (все с теми же ID, что в 1.9) |
| Предметы, регистрируемые самим Ars Nouveau для мода | 18: 17 предметов-глифов и 1 таблетка ритуала |
| Блоки | 0 (в оригинале реестр блоков пуст) |
| Рецептов в JSON оригинала | 37: 16 Enchanting Apparatus, 19 Glyph, 2 верстачных. Переносятся 35; 2 — рецепты удалённых глифов (0.4) |
| Ритуалы | 1: `ritual_difficulty_increase` |
| Глобальные модификаторы лута | 1: `include_tablet` |
| Адвансменты | 5 |
| Creative Tab | 1: `ars_extended_glyphs:ars_ext_tab` |
| DataComponent порта | 1: `ars_extended_glyphs:spell_essence` + компонент Ars Nouveau `ars_nouveau:spell_caster` |
| Конфиг | файл `ars_extended_glyphs-port.toml`, ровно 3 новых ключа; по-глифовые конфиги Ars Nouveau с ключами оригинала |
| Compat / интеграции | JEI (описание Ancient Tablet), Curios (слоты через теги предметов) |

---

## 0.1. Источники

### 0.1.1. Оригинал (единственный источник логики)

| Параметр | Значение |
|---|---|
| Репозиторий | https://github.com/teayettle/Ars-Nouveau-Extended-Glyphs/tree/1.20.1 |
| Ветка | `1.20.1` (в репозитории есть только ветки `1.19.x` и `1.20.1` — [ПРОВЕРЕНО] `git ls-remote --heads`) |
| Коммит HEAD | `beb0483db148672ae3acef76def91fae42dfe352`, дата коммита 2024-07-13, сообщение «Update gradle.properties» — [ПРОВЕРЕНО] `git rev-parse HEAD` |
| Версия мода в исходнике | `mod_version=1.9`, `ars_version=4.10.0.169` (`gradle.properties`) — [ПРОЧИТАНО] |
| Способ получения | `git clone -b 1.20.1 https://github.com/teayettle/Ars-Nouveau-Extended-Glyphs.git original-1.20.1` |
| Страница мода | https://www.curseforge.com/minecraft/mc-mods/ars-nouveau-extended-glyphs (CurseForge ID 936742). На странице: автор teayettle, лицензия «MIT License», файл `ars_extended_glyphs-1.20.1-1.9.jar`, описание «16 unique spell effects», «1 form and 1 augment, the augment is only used by 2 effects» |

Коммиты, которыми сформирован баланс 1.9 (обе датированы 2024-07-13, [ПРОВЕРЕНО] `git log`):

* `ece37b8` «balance changes probably for the better» — удалены `glyphs/CreateSource.java` и `glyphs/TargetSelf.java`, изменён баланс в 15 файлах глифов.
* `465a928` «the world (my code) is a cruel place (bad)» — удалены 3 строки регистрации в `ArsNouveauRegistry.java`, правки Burrow, MethodClosestPlayer, SummonHostile, SummonWildlife, Transmute.

Порт ведётся от HEAD `beb0483`, то есть уже с удалёнными Conjure Source и Target Self.

### 0.1.2. Пример аддона (эталон регистрации для 1.21.1)

| Параметр | Значение |
|---|---|
| Репозиторий | https://github.com/baileyholl/Ars-Nouveau-Example-Addon |
| Ветка | `1.21.1` |
| Коммит | `a5962c8ef0858a7aa27d04a6df9011cbeb19c765` (дата коммита 2026-06-27) — [ПРОВЕРЕНО] |
| Способ получения | `git clone https://github.com/baileyholl/Ars-Nouveau-Example-Addon.git example-addon-1.21.1` |
| Что взято | Порядок инициализации: конструктор мода вызывает `ModRegistry.registerRegistries(modEventBus); ArsNouveauRegistry.registerGlyphs();`, где регистрация глифа — `GlyphRegistry.registerSpell(spellPart)`. Структура `neoforge.mods.toml`. Формат JSON рецепта глифа: `{"type":"ars_nouveau:glyph","exp":27,"inputs":[{"item":"minecraft:dirt"}],"output":{"count":1,"id":"an_addon:glyph_test"}}` в каталоге `data/an_addon/recipe/` |

### 0.1.3. Ars Nouveau — исходники API (единственный источник сигнатур)

| Источник | Значение |
|---|---|
| Полный репозиторий | https://github.com/baileyholl/Ars-Nouveau |
| Ветка | **`1.21.x`**. Ветки `1.21.1`, указанной в ТЗ, в репозитории нет: `git ls-remote --heads` возвращает для 1.21 только `refs/heads/1.21.x` — [ПРОВЕРЕНО] |
| Коммит | `8f0faf35e95dcad4578f33181779e5387b29dd3d` (дата коммита 2024-10-16) — [ПРОВЕРЕНО]. Репозиторий устарел относительно выпущенных версий (в его `gradle.properties` — 1.21.0 / 5.1.0), поэтому сигнатуры сверяются по sources jar |
| Способ получения | `git clone -b 1.21.x https://github.com/baileyholl/Ars-Nouveau.git ars-nouveau-source-1.21.1` |

Sources jar, которые реально открыты и из которых взяты все цитаты раздела 0.5:

| Версия | Файл | Откуда скачан | SHA-256 |
|---|---|---|---|
| **5.13.4.1438** (основной, по нему компилируется порт) | `ars_nouveau-1.21.1-5.13.4-sources.jar` | `https://maven.blamejared.com/com/hollingsworth/ars_nouveau/ars_nouveau-1.21.1/5.13.4.1438/ars_nouveau-1.21.1-5.13.4-sources.jar` | `56773abeace46a02f1d986e4c26d918d8baa7bd1e1e0c39b4422f8c69386a657` |
| 5.14.0.1468 (сверка, по нему порт гоняется в рантайме) | `ars_nouveau-1.21.1-5.14.0-sources.jar` | `https://maven.blamejared.com/com/hollingsworth/ars_nouveau/ars_nouveau-1.21.1/5.14.0.1468/ars_nouveau-1.21.1-5.14.0-sources.jar` | `86ba811adac93781039e251b37493785d3f6503d1e0919b9666240f6079e72dd` |
| 4.10.0.169 (версия оригинала; только чтобы понять, какой API вызывал оригинал) | `ars_nouveau-1.20.1-4.10.0.169-sources.jar` | `https://maven.blamejared.com/com/hollingsworth/ars_nouveau/ars_nouveau-1.20.1/4.10.0.169/ars_nouveau-1.20.1-4.10.0.169-sources.jar` | не фиксировался (используется только для сравнения) |

Бинарные jar тех же версий (для `javap` и для запусков): `ars_nouveau-1.21.1-5.13.4.1438.jar` (sha256 `f6652928f4e89eab34fad326b6ef95eb507265dc3b02073bedf9a33787afd178`), `ars_nouveau-1.21.1-5.14.0.1468.jar` (sha256 `65dc8d505d94fbf6d7cbd4e4f5a76c36698f36fc225b690f0be81182b215400e`).

Правило ТЗ «обычный jar без sources не считается источником» выполнено: все сигнатуры ниже цитируются из `.java`-файлов sources jar.

### 0.1.4. NeoForge, MDK и остальные зависимости

| Что | Значение |
|---|---|
| MDK | https://github.com/neoforged/MDK, ветка `archive/1.21-mdg`, коммит `90dd7a64391827525d792268c99cfc5a0e86c2e9` (2025-06-09) — [ПРОВЕРЕНО]. Проект создаётся копией этого шаблона |
| ModDevGradle | версия плагина из MDK: `2.0.91`; Gradle wrapper из MDK: `8.14.2` |
| NeoForge | `21.1.268` — [ПРОВЕРЕНО] последняя опубликованная версия линейки 21.1.x по maven-метаданным `https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml`; jar `neoforge-21.1.268-universal.jar`, sha256 `e6fcccbf378ebe0c8a400292f92f5308429ec18b620a024e5eb3a8801f5e43d5` |
| Parchment-маппинги (из MDK) | `1.21.1` / `2024.11.17` |
| Curios | `curios-neoforge-9.6.1+1.21.1.jar`, sha256 `84188457b9ef22e74113f1856fca7ffeb1195445627bfdf976f2e3006f0f3f5b`, из `https://maven.theillusivec4.top/top/theillusivec4/curios/curios-neoforge/9.6.1+1.21.1/` |
| JEI | `19.76.1.484` для 1.21.1 (api-jar `jei-1.21.1-common-api`, `jei-1.21.1-neoforge-api` скачаны и прочитаны через `javap`) |
| GeckoLib | NeoForge 1.21.1, `4.9.6`. Порт его не вызывает; в сборку идёт как транзитивная зависимость Ars Nouveau (см. 0.7, Н-4) |
| JDK | в песочнице был только JRE без `javac`/`javap`, поэтому JDK 21 скачан в рабочую папку проекта: Temurin `21.0.13.1+2` с `https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse?project=jdk`, sha256 `bb8a93f9ae6e7a693b2b721e85dbeff26ae1a77447985a8d7afcdd9c7cf6222e` сверен с ответом API Adoptium — [ПРОВЕРЕНО] |

### 0.1.5. Чего не хватает

Ничего из обязательного списка ТЗ (оригинал, пример аддона, репозиторий Ars Nouveau, sources jar, MDK). Единственное отклонение — отсутствие ветки `1.21.1` в репозитории Ars Nouveau; вместо неё используется ветка `1.21.x` и sources jar (0.7, Н-1).

---

## 0.2. Полный список глифов

Источник: `ORIG/ArsNouveauRegistry.java` (метод `registerGlyphs`, 17 строк регистрации), классы `ORIG/glyphs/*.java`, тексты — `assets/ars_extended_glyphs/lang/en_us.json`. Аугменты и лимиты — из `getCompatibleAugments()` и `getAugmentLimit()` каждого класса.

| № | ID (1.20.1 = 1.21.1) | Класс в 1.20.1 | Тип | Tier 1.9 | Мана 1.9 | Школа | Совместимые аугменты (лимит) | Название (en_us) |
|---|---|---|---|---|---|---|---|---|
| 1 | `ars_extended_glyphs:glyph_saturate` | `glyphs.Saturate` | effect | 2 | 150 | Abjuration | Amplify | Saturate |
| 2 | `ars_extended_glyphs:glyph_summonwildlife` | `glyphs.SummonWildlife` | effect | 2 | 250 | Conjuration | Amplify (3) | Summon Wildlife |
| 3 | `ars_extended_glyphs:glyph_shield` | `glyphs.Shield` | effect | 2 | 250 | Abjuration | Extend Time | Protect |
| 4 | `ars_extended_glyphs:glyph_absorption` | `glyphs.Absorption` | effect | 3 | 250 | Abjuration | Amplify | Absorption |
| 5 | `ars_extended_glyphs:glyph_transmute` | `glyphs.Transmute` | effect | 2 | 100 | Manipulation | Fortune (2), Extreme (1) | Transmute |
| 6 | `ars_extended_glyphs:glyph_burrow` | `glyphs.Burrow` | effect | 2 | 300 | Elemental Earth | Amplify (1), Dampen (3) | Burrow |
| 7 | `ars_extended_glyphs:glyph_summonhostile` | `glyphs.SummonHostile` | effect | 3 | 350 | Conjuration | Amplify (2), Dampen (2), Extreme (1), Sensitive (1) | Summon Hostile |
| 8 | `ars_extended_glyphs:glyph_extreme` | `glyphs.AugmentExtreme` | augment | 3 | 100 | нет | — | Extreme |
| 9 | `ars_extended_glyphs:glyph_repair` | `glyphs.Repair` | effect | 3 | 350 | Conjuration | нет | Repair |
| 10 | `ars_extended_glyphs:glyph_returnhome` | `glyphs.ReturnHome` | effect | 2 | 200 | Manipulation | нет | Return to Spawn |
| 11 | `ars_extended_glyphs:glyph_sethome` | `glyphs.SetHome` | effect | 3 | 150 | Manipulation | нет | Set Spawn |
| 12 | `ars_extended_glyphs:glyph_conjurelava` | `glyphs.ConjureLava` | effect | 3 | 250 | Conjuration | Amplify | Conjure Lava |
| 13 | `ars_extended_glyphs:glyph_atrophy` | `glyphs.Atrophy` | effect | 3 | 300 | Manipulation | Extend Time, Amplify | Atrophy |
| 14 | `ars_extended_glyphs:glyph_fertility` | `glyphs.BreedingCooldown` | effect | 3 | 300 | Elemental Earth | нет | Fertility |
| 15 | `ars_extended_glyphs:glyph_above` | `glyphs.BlockPosMod` | effect | 1 | 0 | Manipulation | нет | Above |
| 16 | `ars_extended_glyphs:glyph_closestplayer` | `glyphs.MethodClosestPlayer` | **form** | 2 | 100 | нет | AOE | Nearest Player |
| 17 | `ars_extended_glyphs:glyph_herobrine` | `glyphs.Herobrine` | effect | 3 | 250 | Conjuration | Amplify | Summon Herobrine |

Описание из `en_us.json` (ключ `ars_extended_glyphs.glyph_desc.<id>`):

| ID | Описание |
|---|---|
| `glyph_saturate` | Grants hunger saturation to target. Can be amplified to increase saturation given. |
| `glyph_summonwildlife` | Summons three common animals nearby. Can be amplified to summon more at once. |
| `glyph_shield` | Grants heavy damage resistance for a brief moment. Protection period can be extended. |
| `glyph_absorption` | Grants temporary extra hearts, up to an extra bar. Amount given can be increased with Amplify. |
| `glyph_transmute` | Transmutes a Source Gem in your inventory into one or more of a random item. Can be augmented by Fortune to increase max items gained. Can also be augmented with Extreme to raise chances for better items. |
| `glyph_burrow` | Buries the target two blocks below. Amplify increases blocks dropped, Dampen decreases blocks dropped. |
| `glyph_summonhostile` | Summons three common hostile mobs. Can be amplified/dampened twice to change amount summoned. Augmenting with Extreme spawns creepers, with Sensitive spawns less uncommon mobs. |
| `glyph_extreme` | Increases chances for more dangerous or beneficial results from some spells. Very expensive. |
| `glyph_repair` | Somewhat repairs the durability of one item in an affected player's inventory. |
| `glyph_returnhome` | Teleports an effected player back to their spawn point. Doesn't work on mobs, or if the player hasn't set a spawn point. |
| `glyph_sethome` | Sets the spawn for the caster at their current position. |
| `glyph_conjurelava` | Places lava at a location. |
| `glyph_atrophy` | Causes the target to suffer from weakness for a period of time. |
| `glyph_fertility` | Only applicable to animals. If the animal is a baby, it will speed up the growing process. Otherwise, it will reset the breeding cooldown. |
| `glyph_above` | Retargets the spell to one block above the current target's position. |
| `glyph_closestplayer` | Targets the closest player that isn't you within 16 blocks. Augmenting with AOE increases max distance by 16 blocks. |
| `glyph_herobrine` | (пустая строка в оригинальном lang — так и оставлено) |

### 0.2.1. Расхождение с ожидаемым числом

**Реально в исходнике на коммите 1.9: 15 эффектов + 1 форма + 1 аугмент = 17 глифов.** В ТЗ и в описании автора — 16 эффектов + 1 форма + 1 аугмент = 18.

Объяснение [ПРОЧИТАНО по `git show` коммитов]: до 2024-07-13 в моде было 17 классов-эффектов; коммит `ece37b8` удалил `CreateSource` (Conjure Source) и `TargetSelf` (Target Self). ТЗ прямо требует «не возвращать Conjure Source и Target Self», поэтому 17 классов-эффектов стать 16 не могут. Число 16 не совпадает ни с состоянием до удаления (17 эффектов), ни после (15). Наиболее правдоподобная гипотеза — [НЕ ПРОВЕРЕНО]: описание на CurseForge написано до удаления и не обновлено, а Target Self при подсчёте не считался «эффектом» (17 − 1 = 16). Подтвердить это нечем: истории описания CurseForge в трёх разрешённых источниках нет.

Вывод для порта: переносятся ровно 17 глифов из таблицы. Восемнадцатый глиф не выдумывается. Команда `/egport check` покажет `17`, что и является «иным», оговорённым в ТЗ («если в PORT_IDS.md не указано иное»).

Аугмент Extreme совместим только с двумя эффектами — Transmute и Summon Hostile (обоим он указан в `getCompatibleAugments()`). Больше ни один класс оригинала его не принимает.

Остатки удалённых глифов, которые в порт **не** переносятся: файлы `models/item/glyph_createsource.json`, `models/item/glyph_targetself.json`, текстуры, ключи lang `glyph_name`/`glyph_desc` для этих двух глифов, рецепты `glyph_createsource.json` и `glyph_targetself.json`.

---

## 0.3. Полный список предметов и блоков

Блоков нет: `ORIG/registry/ModRegistry.java:41` создаёт пустой `DeferredRegister<Block> BLOCKS`, в который ничего не регистрируется (строка 42 — то же для сущностей).

### 0.3.1. Предметы, регистрируемые самим портом (18)

| ID | Название (en_us) | Класс 1.20.1 | Данные в 1.20.1 (NBT) | Хранение в 1.21.1 |
|---|---|---|---|---|
| `ars_extended_glyphs:magestone` | Magestone | `Item` | нет | нет (компоненты не нужны) |
| `ars_extended_glyphs:refined_magestone` | Refined Magestone | `item.RefinedMagestone` (Curio, стак 16, spell focus) | нет | нет |
| `ars_extended_glyphs:ring_of_greatest_discount` | Ring of Greatest Discount | анонимный подкласс `DiscountRing` (скидка 50) | нет | нет |
| `ars_extended_glyphs:amulet_of_greater_mana_power` | Amulet of Greater Mana Power | анонимный подкласс `AbstractManaCurio` (регенерация 20, +150 маны, скидка 20) | нет | нет |
| `ars_extended_glyphs:passive_caster` | Spell Recursor (в сообщениях — Spell Essence) | `item.PassiveCast` (прочность 128) | `invTickSpeed` (int), `canTick` (boolean), `color` (int) в теге предмета; заклинание — в возможностях (capability) предмета Ars Nouveau | **`ars_extended_glyphs:spell_essence`** (поля `tick_speed_modifier`, `enabled`, `color`) и **`ars_nouveau:spell_caster`** (компонент Ars Nouveau `DataComponentRegistry.SPELL_CASTER`) |
| `ars_extended_glyphs:blank_tablet` | Ancient Tablet | `item.UselessTablet` (стак 16) | нет | нет |
| `ars_extended_glyphs:air_tablet` | Tablet of Air | `item.Tablet` (Curio, пояс) | нет | нет |
| `ars_extended_glyphs:water_tablet` | Tablet of Water | `item.Tablet` | нет | нет |
| `ars_extended_glyphs:fire_tablet` | Tablet of Fire | `item.Tablet` | нет | нет |
| `ars_extended_glyphs:earth_tablet` | Tablet of Earth | `item.Tablet` | нет | нет |
| `ars_extended_glyphs:abjuration_tablet` | Tablet of Abjuration | `item.Tablet` | нет | нет |
| `ars_extended_glyphs:conjuration_tablet` | Tablet of Conjuration | `item.Tablet` | нет | нет |
| `ars_extended_glyphs:manipulation_tablet` | Tablet of Manipulation | `item.Tablet` | нет | нет |
| `ars_extended_glyphs:blank_tablet_fragment` | Dull Bauble | `item.UselessTabletFragment` (стак 64) | нет | нет |
| `ars_extended_glyphs:air_tablet_fragment` | Air Bauble | `item.TabletFragment` (стак 1) | нет | нет |
| `ars_extended_glyphs:fire_tablet_fragment` | Fire Bauble | `item.TabletFragment` | нет | нет |
| `ars_extended_glyphs:water_tablet_fragment` | Water Bauble | `item.TabletFragment` | нет | нет |
| `ars_extended_glyphs:earth_tablet_fragment` | Earth Bauble | `item.TabletFragment` | нет | нет |

Соответствие полей 1.20.1 → 1.21.1 для Spell Essence (оригинал `ORIG/item/PassiveCast.java:56-64, 125-126, 158`):

| NBT 1.20.1 | Поле DataComponent 1.21.1 | Тип | Значение по умолчанию |
|---|---|---|---|
| `invTickSpeed` | `tick_speed_modifier` | int | 0 |
| `canTick` | `enabled` | boolean | false |
| `color` | `color` | int | 0 (при отображении 0 заменяется на `0xF587FF` — как в `ORIG/client/ClientEvents.java:158-159`) |
| заклинание (capability Ars Nouveau) | компонент `ars_nouveau:spell_caster` | `SpellCaster` Ars Nouveau | пустое заклинание |

### 0.3.2. Предметы, которые для мода регистрирует сам Ars Nouveau (18)

| ID | Кто регистрирует |
|---|---|
| `ars_extended_glyphs:glyph_saturate` … `glyph_herobrine` (17 штук по списку 0.2) | Ars Nouveau: `AN513/setup/registry/ItemsRegistry.java:261-273` (`onItemRegistry` перебирает `GlyphRegistry.getSpellpartMap()` и регистрирует `part.getGlyph()`) |
| `ars_extended_glyphs:ritual_difficulty_increase` (таблетка ритуала, название «Difficulty») | Ars Nouveau: там же, `new RitualTablet(ritual)` для каждого ритуала из `RitualRegistry` |

Порт эти предметы повторно не регистрирует: повторная регистрация того же ID дала бы ошибку дублирования.

### 0.3.3. Предметы Ars Nouveau, на которые ссылается ТЗ, но которых в оригинале нет

| Предмет из ТЗ | Где на самом деле | Как в порте |
|---|---|---|
| Ring of Lesser Discount | `ars_nouveau:ring_of_lesser_discount` — предмет Ars Nouveau | не регистрируется портом; участвует в цепочке как реагент рецепта Ars Nouveau |
| Ring of Greater Discount | `ars_nouveau:ring_of_greater_discount` — предмет Ars Nouveau | то же; является реагентом рецепта `ring_of_greatest_discount` |
| Эссенции школ (Abjuration, Air, Conjuration, Earth, Fire, Manipulation, Water) | `ars_nouveau:<school>_essence` — предметы Ars Nouveau, их рецепты Imbuement Chamber лежат в самом Ars Nouveau (`data/ars_nouveau/recipe/imbuement_<school>_essence.json`) | портом не регистрируются и не дублируются |

В оригинале из трёх колец есть только `ring_of_greatest_discount`. Внутреннее имя константы в оригинале — `RING_OF_GREATER_DISCOUNT` (`ORIG/registry/ModRegistry.java:62`), а регистрируется оно под ID `ring_of_greatest_discount`; порт сохраняет ID, а не имя константы.

### 0.3.4. Creative Tab

`ars_extended_glyphs:ars_ext_tab`, заголовок `creativemodetab.ars_ext_tab` = «Ars Extended Glyphs», иконка — Magestone. Порядок вкладки повторяет `ORIG/Main.java` (`addCreative`): Magestone, Refined Magestone, Amulet, Ring, Ancient Tablet, Tablet of Air, Fire, Water, Earth, Manipulation, Conjuration, Abjuration, Dull Bauble, Air Bauble, Fire Bauble, Water Bauble, Earth Bauble, Spell Recursor.

### 0.3.5. Слоты Curios

В Curios 9.6.1 слот задаётся тегом предметов `data/curios/tags/item/<слот>.json`; метода `getCurioSlots` у `ICurioItem` нет. Сам Ars Nouveau 5.13/5.14 использует те же файлы тегов (`data/curios/tags/item/ring.json`, `necklace.json`, `belt.json`, `charm.json`, `an_focus.json` внутри jar Ars Nouveau — [ПРОВЕРЕНО] `unzip -l`). В оригинале 1.9 каталог называется `data/curios/tags/items/` (с лишним `s`); в порте — `data/curios/tags/item/`, содержимое прежнее:

| Слот | Предметы |
|---|---|
| `an_focus` | `refined_magestone` |
| `belt` | 7 табличек (`air/water/fire/earth/abjuration/conjuration/manipulation_tablet`) |
| `charm` | `blank_tablet_fragment`, `air/fire/water/earth_tablet_fragment` |
| `necklace` | `amulet_of_greater_mana_power` |
| `ring` | `ring_of_greatest_discount` |

---

## 0.4. Рецепты

В оригинале 37 JSON-файлов в `data/ars_extended_glyphs/recipes/`: 16 `ars_nouveau:enchanting_apparatus`, 19 `ars_nouveau:glyph`, 2 `minecraft:crafting_shapeless` — [ПРОВЕРЕНО] скриптом по всем файлам. Рецептов Imbuement Chamber в оригинале нет.

Сокращения: ЭШ — эссенция школы Ars Nouveau; «×n» — n одинаковых предметов.

### 0.4.1. Enchanting Apparatus (16)

Формат 1.20.1: `output`, `reagent` (массив), `pedestalItems` вида `{"item": {"item": "id"}}`, `sourceCost`.

| Файл | Реагент | Предметы на пьедесталах | Source | Выход |
|---|---|---|---|---|
| `magestone` | `ars_nouveau:source_gem_block` | `minecraft:lapis_block` | 0 | `magestone` |
| `refined_magestone` | `ars_extended_glyphs:magestone` | `ars_nouveau:source_gem` ×2, `minecraft:blaze_rod` ×2, `minecraft:diamond` ×4 | 2500 | `refined_magestone` |
| `amulet_of_power` | `ars_nouveau:dull_trinket` | `minecraft:obsidian`, `refined_magestone` ×2, `minecraft:blaze_rod` ×2, `ars_nouveau:source_gem_block` | 5000 | `amulet_of_greater_mana_power` |
| `ring_of_greatest_discount` | `ars_nouveau:ring_of_greater_discount` | `minecraft:obsidian`, `refined_magestone` ×2, `minecraft:gold_block`, `ars_nouveau:source_gem_block` ×2 | 4000 | `ring_of_greatest_discount` |
| `passive_caster` | `minecraft:glass_bottle` | `minecraft:blaze_powder`, `refined_magestone`, `ars_nouveau:source_gem` | 5000 | `passive_caster` |
| `tablet_air` | `blank_tablet` | `ars_nouveau:wilden_tribute`, ЭШ воздуха ×7 | 5000 | `air_tablet` |
| `tablet_water` | `blank_tablet` | `wilden_tribute`, ЭШ воды ×7 | 5000 | `water_tablet` |
| `tablet_fire` | `blank_tablet` | `wilden_tribute`, ЭШ огня ×7 | 5000 | `fire_tablet` |
| `tablet_earth` | `blank_tablet` | `wilden_tribute`, ЭШ земли ×7 | 5000 | `earth_tablet` |
| `tablet_abjuration` | `blank_tablet` | `wilden_tribute`, ЭШ абжурации ×7 | 5000 | `abjuration_tablet` |
| `tablet_conjuration` | `blank_tablet` | `wilden_tribute`, ЭШ концентрации ×7 | 5000 | `conjuration_tablet` |
| `tablet_manipulation` | `blank_tablet` | `wilden_tribute`, ЭШ манипуляции ×7 | 5000 | `manipulation_tablet` |
| `fragment_air` | `blank_tablet_fragment` | ЭШ воздуха ×4 | 1000 | `air_tablet_fragment` |
| `fragment_fire` | `blank_tablet_fragment` | ЭШ огня ×4 | 1000 | `fire_tablet_fragment` |
| `fragment_water` | `blank_tablet_fragment` | ЭШ воды ×4 | 1000 | `water_tablet_fragment` |
| `fragment_earth` | `blank_tablet_fragment` | ЭШ земли ×4 | 1000 | `earth_tablet_fragment` |

У всех 16 `keepNbtOfReagent = false`. Проверка ТЗ: Magestone = Source Gem Block + Block of Lapis Lazuli — совпадает; Refined Magestone = Magestone + 2 Source Gem + 2 Blaze Rod + 4 Diamond — совпадает; Amulet = Dull Trinket + Obsidian + 2 Refined Magestone + 2 Blaze Rod + Source Gem Block — совпадает; таблички = Ancient Tablet + Wilden Tribute + 7 эссенций — совпадает; баулы = Dull Bauble + 4 эссенции — совпадает.

### 0.4.2. Рецепты глифов (19)

Формат 1.20.1: `count`, `exp`, `inputItems` вида `{"item": {"item": "id"}}`, `output` (строка-ID).

| Файл | Опыт | Ингредиенты | Выход |
|---|---|---|---|
| `glyph_above` | 27 | ЭШ манипуляции, `minecraft:piston` | `glyph_above` |
| `glyph_absorption` | 160 | ЭШ абжурации, `enchanted_golden_apple`, `refined_magestone` | `glyph_absorption` |
| `glyph_atrophy` | 160 | ЭШ манипуляции, `refined_magestone`, `blaze_rod`, `fermented_spider_eye`, `redstone`, `glowstone_dust` | `glyph_atrophy` |
| `glyph_burrow` | 160 | ЭШ земли, `dirt`, `piston` ×2, `magestone` | `glyph_burrow` |
| `glyph_closestplayer` | 160 | `ars_nouveau:source_gem`, `compass`, `refined_magestone` ×2 | `glyph_closestplayer` |
| `glyph_conjurelava` | 55 | ЭШ концентрации, `lava_bucket`, `magestone` | `glyph_conjurelava` |
| `glyph_extreme` | 160 | `gunpowder`, `blaze_powder`, `rabbit_foot` | `glyph_extreme` |
| `glyph_fertility` | 55 | ЭШ земли, `refined_magestone`, `clock`, `hay_block`, `golden_carrot` | `glyph_fertility` |
| `glyph_herobrine` | 55 | ЭШ концентрации, `redstone_torch`, `netherrack`, `gold_block` | `glyph_herobrine` |
| `glyph_repair` | 160 | ЭШ концентрации, `anvil`, `refined_magestone`, `netherite_ingot` ×2 | `glyph_repair` |
| `glyph_returnhome` | 27 | ЭШ манипуляции, любая из 15 кроватей (список из одного элемента-списка), `feather`, `ender_pearl` | `glyph_returnhome` |
| `glyph_saturate` | 55 | ЭШ абжурации, `bread` ×3, `golden_apple` | `glyph_saturate` |
| `glyph_sethome` | 160 | ЭШ манипуляции, `respawn_anchor`, `glowstone` ×4, `refined_magestone` | `glyph_sethome` |
| `glyph_shield` | 55 | ЭШ абжурации, `blaze_rod`, `magestone`, `shield` | `glyph_shield` |
| `glyph_summonhostile` | 160 | ЭШ концентрации, `blaze_rod`, `egg`, `creeper_head`, `zombie_head` | `glyph_summonhostile` |
| `glyph_summonwildlife` | 160 | ЭШ концентрации, `hay_block`, `golden_carrot`, `bone_meal` ×3 | `glyph_summonwildlife` |
| `glyph_transmute` | 55 | ЭШ манипуляции, `ars_nouveau:glyph_self`, `ars_nouveau:source_gem_block`, `redstone`, `glowstone_dust` | `glyph_transmute` |
| `glyph_createsource` | 27 | ЭШ концентрации, `source_gem_block`, `magestone`, `copper_ingot` | `glyph_createsource` — **мёртвый** |
| `glyph_targetself` | 27 | `ars_nouveau:glyph_self`, `magestone` | `glyph_targetself` — **мёртвый** |

### 0.4.3. Верстак (2)

| Файл | Ингредиенты | Выход |
|---|---|---|
| `ritual_diff_inc` | `ars_nouveau:red_archwood_log`, `blaze_powder`, `gunpowder` | `ritual_difficulty_increase` ×1 |
| `tablet_to_fragments` | `blank_tablet`, `blaze_rod`, `diamond` | `blank_tablet_fragment` ×2 |

### 0.4.4. Что переписывается под 1.21.1 и почему

| Тип | Что меняется | Переносится |
|---|---|---|
| `ars_nouveau:enchanting_apparatus` | Каталог `recipes/` → `recipe/`; `output: {"item": id}` → `result: {"id": id, "count": 1}`; `reagent` из массива становится одним объектом; `pedestalItems` из `{"item": {"item": id}}` становятся просто `{"item": id}`. Образец — `data/ars_nouveau/recipe/ring_of_greater_discount.json` внутри jar Ars Nouveau 5.14 | все 16 |
| `ars_nouveau:glyph` | `inputItems` → `inputs`; `output` из строки становится `{"id": id, "count": 1}`; `count` убирается. Образец — `data/ars_nouveau/recipe/glyph_self.json` внутри jar Ars Nouveau 5.14 | 17 живых |
| `ars_nouveau:glyph` (мёртвые) | Выход ссылается на `glyph_createsource` и `glyph_targetself` — предметы глифов, которых в 1.9 нет; такой рецепт не сможет загрузиться без ошибки «неизвестный предмет» и означает возврат удалённых глифов | **не переносятся 2** |
| `minecraft:crafting_shapeless` | `result: {"item", "count"}` → `result: {"id", "count"}` | оба |

Итог: 35 рецептов из 37. Два неперенесённых — recipes для глифов, удалённых автором в 1.9; вернуть их, не вернув сами глифы, невозможно.

### 0.4.5. Адвансменты (5)

`refined_magestone` (родитель `ars_nouveau:root`), `tablet`, `spell_essence` (родитель `ars_extended_glyphs:refined_magestone`), `enchanted_tablet` и `bauble` (родитель `ars_extended_glyphs:tablet`; у обоих рамка `challenge`, у `enchanted_tablet` награда 160 опыта). Условие у всех — `minecraft:inventory_changed` со списком предметов. В 1.21.1 меняется запись условия: `{"items": ["id", ...]}` → `{"items": [{"items": "id"}, ...]}`, и иконка `{"item": id}` → `{"id": id, "count": 1}` (образец — `data/ars_nouveau/advancement/root.json` внутри jar Ars Nouveau 5.14).

### 0.4.6. Лут

`data/ars_extended_glyphs/loot_modifiers/include_tablet.json` (тип `ars_extended_glyphs:include_tablet`, условие «таблица лута = `minecraft:chests/nether_bridge`», предмет `blank_tablet`, `rarity` 0.6) и список `data/forge/loot_modifiers/global_loot_modifiers.json`. В NeoForge: условие таблицы называется `neoforge:loot_table_id`, а глобальный список лежит в `data/neoforge/loot_modifiers/global_loot_modifiers.json` — по образцу `ars_nouveau:dungeon_loot` внутри jar Ars Nouveau 5.14.

---

## 0.5. Ars Nouveau API 1.21.1

Все цитаты — из `ars_nouveau-1.21.1-5.13.4-sources.jar`. Использованные классы и методы сверены с 5.14.0.1468: расхождений в них нет.

### 0.5.1. Базовые классы и методы

| Понятие | Класс и метод в 5.13.4 | Цитата |
|---|---|---|
| Базовый класс всех глифов | `AbstractSpellPart` | `AN513/api/spell/AbstractSpellPart.java:29` — `public abstract class AbstractSpellPart implements Comparable<AbstractSpellPart>` |
| Конструктор | там же | `:89` — `public AbstractSpellPart(ResourceLocation registryName, String name)` |
| Базовый класс эффекта | `AbstractEffect` | `AN513/api/spell/AbstractEffect.java:40` — `public abstract class AbstractEffect extends AbstractSpellPart` |
| Точка логики эффекта | `onResolve` | `AbstractEffect.java:55` — `public void onResolve(HitResult rayTraceResult, Level world, @NotNull LivingEntity shooter, SpellStats spellStats, SpellContext spellContext, SpellResolver resolver)` |
| Срабатывание на сущность / блок | `onResolveEntity`, `onResolveBlock` | `AbstractEffect.java:63` и `:66`, те же параметры, первый — `EntityHitResult` / `BlockHitResult` |
| Базовый класс аугмента | `AbstractAugment` | `AN513/api/spell/AbstractAugment.java:15` — `public abstract class AbstractAugment extends AbstractSpellPart implements ISpellModifier` |
| Базовый класс формы | `AbstractCastMethod` | `AN513/api/spell/AbstractCastMethod.java:19` — `public abstract class AbstractCastMethod extends AbstractSpellPart` |
| Точка логики формы | `onCast` | `AbstractCastMethod.java:38` — `public abstract CastResolveType onCast(@Nullable ItemStack stack, LivingEntity playerEntity, Level world, SpellStats spellStats, SpellContext context, SpellResolver resolver)` |
| Форма: каст по блоку / сущности | `onCastOnBlock` (две перегрузки), `onCastOnEntity` | `AbstractCastMethod.java:43`, `:48`, `:53` |
| Мана | `getDefaultManaCost`, `getCastingCost` | `AbstractSpellPart.java:131` — `protected abstract int getDefaultManaCost();`; `:136` — `public int getCastingCost() { return COST == null ? getDefaultManaCost() : COST.get(); }` |
| Тир | `defaultTier`, `getConfigTier` | `AbstractSpellPart.java:148` — `public SpellTier defaultTier() { return SpellTier.ONE; }`; `:144` — `public SpellTier getConfigTier()` |
| Школа | `getSchools` | `AbstractSpellPart.java:193` — `protected @NotNull Set<SpellSchool> getSchools()` |
| Аугменты | `getCompatibleAugments` | `AbstractSpellPart.java:169` — `protected abstract @NotNull Set<AbstractAugment> getCompatibleAugments();` |
| Лимит аугментов | `getAugmentLimit` | `AbstractSpellPart.java:250` — `public int getAugmentLimit(ResourceLocation augmentTag)` |
| Доп. конфиг глифа | `addGenericInt`, `addGenericDouble`, `addAmpConfig` | `AbstractEffect.java:175`, `:179`, `:154` |
| Суммон: разрешение и «болезнь призывания» | `canSummon`, `applySummoningSickness` | `AbstractEffect.java:69`, `:73` |
| Регистрация глифа | `GlyphRegistry.registerSpell` | `AN513/api/registry/GlyphRegistry.java:34-45`: `glyphItemMap.put(part.getRegistryName(), part::getGlyph); … part.buildConfig(spellBuilder); … ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.SERVER, spec, part.getRegistryName().getNamespace() + "/" + part.getRegistryName().getPath() + ".toml"); return spellpartMap.put(part.getRegistryName(), part);` |
| Регистрация ритуала | `RitualRegistry.registerRitual` | `AN513/api/registry/RitualRegistry.java:36` — `registerRitual(AbstractRitual)` |
| Заклинание на предмете | `AbstractCaster`, `SpellCaster` | `AN513/api/spell/AbstractCaster.java:173` — `public Spell getSpell()`; `:235` — `public T setSpell(Spell spell)`; `:335` — `public void saveToStack(ItemStack stack)`; `AN513/api/spell/SpellCaster.java:45` — `public DataComponentType getComponentType()` |
| Изменяемое заклинание | `Spell.Mutable` | `AN513/api/spell/Spell.java:344` — `public static class Mutable` с открытыми полями `recipe`, `name`, `color`, `sound`, `particleTimeline`; `:378` — `public Mutable setRecipe(@NotNull List<AbstractSpellPart> recipe)`; `:384` — `public Spell immutable()` |
| Инструмент-кастер | `ICasterTool` | `AN513/api/item/ICasterTool.java:31` — `default boolean onScribe(Level world, BlockPos pos, Player player, InteractionHand handIn, ItemStack tableStack)`; `:89` — `default @Nullable AbstractCaster<?> getSpellCaster(ItemStack stack)`; `:93` — `default void scribeModifiedSpell(AbstractCaster<?> caster, Player player, InteractionHand hand, ItemStack stack, Spell.Mutable spell)`; `:96` — `default boolean isScribedSpellValid(AbstractCaster<?> caster, Player player, InteractionHand hand, ItemStack stack, Spell spell)` |
| Мана игрока | `CapabilityRegistry.getMana` | `AN513/setup/registry/CapabilityRegistry.java:48` — `public static ManaCap getMana(final LivingEntity entity)` (возвращает `null`, если возможности нет) |
| Надетые Curios | `CuriosUtil.getAllWornItems` | `AN513/api/util/CuriosUtil.java:16` — `public static @Nullable IItemHandlerModifiable getAllWornItems(@NotNull LivingEntity living)` |
| Скидка на ману | `DiscountRing`, `IManaDiscountEquipment` | `AN513/common/items/curios/DiscountRing.java:13` — `public abstract class DiscountRing extends AbstractManaCurio implements IManaDiscountEquipment`; `:15` — `public abstract int getManaDiscount();`; `AN513/api/mana/IManaDiscountEquipment.java:9` — `getManaDiscount(ItemStack)`, `:14` — `getManaDiscount(ItemStack, Spell)` |
| Curio с маной | `AbstractManaCurio`, `ArsNouveauCurio` | `AN513/common/items/curios/AbstractManaCurio.java:13` — `public abstract class AbstractManaCurio extends ArsNouveauCurio`; `:18` — `getMaxManaBoost(ItemStack i)`; `:22` — `getManaRegenBonus(ItemStack i)`; `AN513/api/item/ArsNouveauCurio.java:8` — `public abstract class ArsNouveauCurio extends ModItem implements ICurioItem` |
| Событие стоимости | `SpellCostCalcEvent` | `AN513/api/event/SpellCostCalcEvent.java:8-9` — `public SpellContext context; public int currentCost;` |
| Контекст заклинания | `SpellContext` | `AN513/api/spell/SpellContext.java:82` — конструктор `(Level, Spell, LivingEntity, IWrappedCaster)`; `:90` — с `ItemStack casterTool`; `:182` — `withSpell(Spell)`; `:231` — `setCanceled(boolean)` |
| Резолвер | `SpellResolver` | `AN513/api/spell/SpellResolver.java:164` — `onCastOnEntity(ItemStack, Entity, InteractionHand)`; `:304` — `getNewResolver(SpellContext)` |
| Телепорт игрока на клиенте | `PacketWarpPosition` | `AN513/common/network/PacketWarpPosition.java:27` — `PacketWarpPosition(int id, double x, double y, double z, float xRot, float yRot)` |
| Сообщение без спама | `PortUtil.sendMessageNoSpam` | `AN513/common/util/PortUtil.java:16` — `sendMessageNoSpam(Entity, Component)` |
| Частицы ритуала | `ParticleUtil.spawnPoof` | `AN513/client/particle/ParticleUtil.java:98` — `public static void spawnPoof(ServerLevel world, BlockPos pos)` (внутри только `ServerLevel.sendParticles`, поэтому безопасно для сервера) |

### 0.5.2. Применительно к каждому глифу

| Глиф | Базовый класс | Метод логики | Мана | Тир | Регистрация |
|---|---|---|---|---|---|
| `glyph_saturate` … `glyph_herobrine` (все 15 эффектов) | `AbstractEffect` | `onResolveEntity` или `onResolveBlock` (переопределены в оригинале; `onResolve` базового класса разбирает `HitResult` и вызывает нужное) | `getDefaultManaCost()` | `defaultTier()` | `GlyphRegistry.registerSpell` |
| `glyph_closestplayer` | `AbstractCastMethod` | `onCast`, `onCastOnBlock` ×2, `onCastOnEntity` | `getDefaultManaCost()` | `defaultTier()` и `getConfigTier()` (оба возвращают TWO) | `GlyphRegistry.registerSpell` |
| `glyph_extreme` | `AbstractAugment` | логики нет, только стоимость и тир | `getDefaultManaCost()` | `defaultTier()` | `GlyphRegistry.registerSpell` |

Метода `getManaCost` и метода `getTier` в API 5.13.4 нет; соответствующие методы называются `getCastingCost` / `getDefaultManaCost` и `getConfigTier` / `defaultTier`.

### 0.5.3. Чем API 5.13.4 отличается от 4.10, на котором написан оригинал

| Оригинал (4.10) | 5.13.4 |
|---|---|
| `ISpellCaster`, `setSpell(ISpellCaster, Player, InteractionHand, ItemStack, Spell)` | `AbstractCaster<?>`; `scribeModifiedSpell(AbstractCaster<?>, Player, InteractionHand, ItemStack, Spell.Mutable)` |
| `LivingHurtEvent` (Forge) | событие отсутствует; есть `LivingIncomingDamageEvent` (NeoForge) |
| `CuriosUtil.getAllWornItems(...).resolve()` — `Optional` | метод сразу возвращает объект или `null` |
| `CapabilityRegistry.getMana(player).ifPresent(...)` | возвращает `ManaCap` или `null` |
| `ForgeEventFactory.onEnderTeleport` | `EventHooks.onEnderTeleport` (NeoForge) |
| `MobEffectInstance(ModEffect, int, int)` | `MobEffectInstance(Holder<MobEffect>, int, int)` |
| `Rarity.create(...)` | в Minecraft 1.21.1 `Rarity` — перечисление (0.7, Н-2) |

### 0.5.4. NeoForge 21.1.268 (javap по `neoforge-21.1.268-universal.jar`) — [ПРОВЕРЕНО]

```text
public abstract class net.neoforged.neoforge.common.loot.LootModifier implements IGlobalLootModifier
public abstract MapCodec<? extends IGlobalLootModifier> codec();
public static final Codec<Optional<WithConditions<IGlobalLootModifier>>> IGlobalLootModifier.CONDITIONAL_CODEC;
public static net.neoforged.neoforge.event.entity.EntityTeleportEvent$EnderEntity EventHooks.onEnderTeleport(LivingEntity, double, double, double);
public net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(LivingEntity, DamageContainer)
  getSource() : DamageSource, getAmount() : float, setAmount(float)
public net.neoforged.neoforge.event.entity.living.LivingFallEvent(LivingEntity, float, float)
  getDistance() : float, setDamageMultiplier(float)
public void RegisterColorHandlersEvent$Item.register(ItemColor, ItemLike...)
public void BuildCreativeModeTabContentsEvent.accept(ItemStack, CreativeModeTab$TabVisibility)
```

---

## 0.6. Точки риска

| № | Файл и строка оригинала | Что в оригинале | Что ломается в 1.21.1 | Решение в порту |
|---|---|---|---|---|
| Р-1 | `ORIG/registry/ModRegistry.java:89` | `Rarity.create("aeg_unique", ChatFormatting.DARK_AQUA)` | В 1.21.1 `Rarity` — перечисление, фабрики `create` нет | см. 0.7, Н-2 |
| Р-2 | `ORIG/item/PassiveCast.java:56-64, 111, 125-126, 157-158` | чтение и запись NBT: `getOrCreateTag`, `getInt("invTickSpeed")`, `getBoolean("canTick")`, `putInt("color")` | предметных NBT-тегов нет; `getOrCreateTag()` при чтении создаёт пустой компонент у каждого предмета | DataComponent `ars_extended_glyphs:spell_essence`; чтение через `getOrDefault` без изменения предмета |
| Р-3 | `ORIG/item/PassiveCast.java:108-131` | `setSpell(ISpellCaster, ...)`, прямая запись `spell.recipe = recipe`, `spell.sound = ...`, `spell.color = ...` | `Spell` в 5.x неизменяемый, тип параметра другой | `scribeModifiedSpell(..., Spell.Mutable)` + `setRecipe(...)`; звук и цвет — открытыми полями `Mutable` |
| Р-4 | `ORIG/item/PassiveCast.java:75-77` | на клиенте вызывается `caster.modifySpellBeforeCasting(pLevel, ent, handIn, spell)` | подписание `ServerLevel` | порт кастует только на сервере; клиентская ветка не переносится (требование FR-05) |
| Р-5 | `ORIG/item/PassiveCast.java:80` | `(ServerLevel) pLevel` для фейкового игрока | на клиенте это `ClientLevel` — `ClassCastException` | ветка выполняется только при `!level.isClientSide()` |
| Р-6 | `ORIG/item/PassiveCast.java:69-70` | `getSpellCaster(pStack).getSpell()` без проверки на `null` | в 5.x `SpellCasterRegistry.from` возвращает `null`, если компонента нет | предмет создаётся сразу с пустым `SpellCaster` в компоненте; проверка на `null` сохранена |
| Р-7 | `ORIG/item/PassiveCast.java:83` | `caster.playSound(ent.getOnPos(), pLevel, ent, caster.getCurrentSound(), SoundSource.PLAYERS)` | в 5.13.4 метод есть с другой сигнатурой | `AN513/api/spell/AbstractCaster.java:347` — `playSound(BlockPos, Level, @Nullable Entity, ConfiguredSpellSound, SoundSource)` |
| Р-8 | `ORIG/item/PassiveCast.java:94` | `enchantment == Enchantments.UNBREAKING` | чары в 1.21.1 — `Holder<Enchantment>` | сравнение по ключу: `holder.is(Enchantments.UNBREAKING)` |
| Р-9 | `ORIG/item/PassiveCast.java:140-148` | строки «Rate:», «Status:», «Enabled», «Disabled» зашиты в код; проверка Shift через `Minecraft` и `InputConstants` (клиентские классы в общем коде) | требование ТЗ «все тексты из lang»; риск загрузки клиентских классов | тексты вынесены в lang; Shift определяется способом, который проверен компиляцией (0.7, Н-6) |
| Р-10 | `ORIG/client/ClientEvents.java:156-164` | цвет слоя 0 из NBT `color` | NBT нет | чтение DataComponent; класс остаётся только на клиенте |
| Р-11 | `ORIG/Events.java:41, 55` | `CuriosUtil.getAllWornItems(...).resolve()` | в 5.x возвращается объект или `null`, а не `Optional` | проверка на `null` |
| Р-12 | `ORIG/Events.java:71, 87, 96, 105` | `CapabilityRegistry.getMana(player).ifPresent(...)` | в 5.x возвращается `ManaCap` или `null` | проверка на `null` |
| Р-13 | `ORIG/Events.java:81` | `LivingHurtEvent` (Forge) | в NeoForge 21.1 события нет | `LivingIncomingDamageEvent` с `getSource()`, `getAmount()`, отменой события |
| Р-14 | `ORIG/Events.java:85, 94, 103` | сравнение источника урона по ссылке: `ev.getSource() == srcTbl.onFire()` | см. 0.7, Н-3: такое сравнение не находит источник урона | выбран вариант с сохранением поведения 1.9 по умолчанию |
| Р-15 | `ORIG/glyphs/Burrow.java:53, 59-60` | `ForgeEventFactory.onEnderTeleport(living, warpPos.x, warpPos.y, warpPos.x)`; `PacketWarpPosition` | имя хука Forge; в вызове хука третий аргумент — `warpPos.x` вместо `warpPos.z` (особенность оригинала) | `EventHooks.onEnderTeleport`; порядок аргументов сохранён как в оригинале |
| Р-16 | `ORIG/glyphs/SummonWildlife.java:61`, `SummonHostile.java:73` | `EntityType.spawn(ServerLevel, ItemStack, Player, BlockPos, MobSpawnType, boolean, boolean)` | сигнатура спавна в 1.21.1 проверяется компиляцией; `MobSpawnType.COMMAND` и `MOB_SUMMONED` сохраняются | компиляция по маппингам 1.21.1 |
| Р-17 | `ORIG/glyphs/SummonWildlife.java:64`, `SummonHostile.java:78` | `new MobEffectInstance(ModPotions.SUMMONING_SICKNESS_EFFECT.get(), ...)` | `ModPotions.SUMMONING_SICKNESS_EFFECT` в 5.x — `DeferredHolder`, а конструктор принимает `Holder<MobEffect>` | `DeferredHolder` передаётся напрямую, без `.get()` |
| Р-18 | `ORIG/glyphs/ConjureLava.java:43-60` | `SpellUtil.calcAOEBlocks`, `BlockUtil.destroyRespectsClaim`, `LiquidBlockContainer.canPlaceLiquid/placeLiquid`, `canBeReplaced(Fluids.LAVA)` | сигнатуры 1.21.1 отличаются от 1.20.1; преобразование `(ServerLevel) world` | проверка `world instanceof ServerLevel`; сигнатуры сверяются компиляцией |
| Р-19 | `ORIG/glyphs/ReturnHome.java:37-42` | `getRespawnPosition/Angle/Dimension`, `teleportTo(ServerLevel, x, y, z, yaw, pitch)` | сигнатуры 1.21.1 проверяются компиляцией | то же |
| Р-20 | `ORIG/glyphs/SetHome.java:33` | `setRespawnPosition(dim, pos, angle, forced, sendMessage)` | сигнатура 1.21.1 проверяется компиляцией | то же |
| Р-21 | `ORIG/glyphs/BlockPosMod.java:28-31, 36-39` | `spellContext.clone().withSpell(...)`, `resolver.getNewResolver(...)`, `getRemainingSpell()` | неизменяемый `SpellContext` в 5.x | методы 5.13.4: `SpellContext.java:182` (`withSpell`), `:298` (`clone`), `SpellResolver.java:304` |
| Р-22 | `ORIG/glyphs/Transmute.java:64-65` | `InventoryManager.extractItem(Predicate, int)` и `i.is(ItemsRegistry.SOURCE_GEM.asItem())` | в 5.x `extractItem` возвращает `ExtractedStack` (`AN513/api/item/inv/InventoryManager.java:107`) | `ext.getStack()` — как в оригинале |
| Р-23 | `ORIG/glyphs/MethodClosestPlayer.java:56, 59` | `EntitySelector.NO_CREATIVE_OR_SPECTATOR`, `PacketANEffect.EffectType.TIMED_HELIX`, `Networking.sendToNearby` | имена проверяются компиляцией | сверка с 5.13.4 |
| Р-24 | `ORIG/ritual/RitualDifficultyIncrease.java:4, 54` | `ParticleUtil` из клиентского пакета Ars Nouveau в общем коде | в 5.13.4 класс лежит в `com.hollingsworth.arsnouveau.client.particle`, метод `spawnPoof(ServerLevel, BlockPos)` работает на сервере | импорт обновлён на пакет 5.13.4 |
| Р-25 | `ORIG/registry/ModRegistry.java:114-115` и `ORIG/loot/LootModifs.java:131-132` | один и тот же кодек `include_tablet` регистрируется дважды в двух `DeferredRegister` | двойная регистрация ID | одна регистрация в `Registry` |
| Р-26 | `ORIG/registry/ModRegistry.java:40-43, 110-112` | пустые реестры блоков и сущностей, шаблонный метод `registerEntity` | не нужны | не переносятся |
| Р-27 | `ORIG/registry/ModRegistry.java:43` | `DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ...)` и `Codec<? extends IGlobalLootModifier>` | в NeoForge реестр хранит `MapCodec<? extends IGlobalLootModifier>` | `NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS` |
| Р-28 | `data/curios/tags/items/*.json` | каталог с `items` | в 1.21.1 теги предметов лежат в `tags/item/` | `data/curios/tags/item/` |
| Р-29 | `data/forge/loot_modifiers/global_loot_modifiers.json`, условие `forge:loot_table_id` | пространство имён Forge | NeoForge читает `data/neoforge/loot_modifiers/global_loot_modifiers.json`, условие `neoforge:loot_table_id` | файлы переложены |
| Р-30 | `data/ars_extended_glyphs/recipes/*.json`, `advancements/*.json` | форматы 1.20.1 | в 1.21.1 каталоги единственного числа, другой вид результата и условия | переписаны все 35 рецептов и 5 адвансментов (0.4) |
| Р-31 | `pack.mcmeta` (`pack_format` 4) и `META-INF/mods.toml` | метаданные Forge | NeoForge читает `neoforge.mods.toml`; формат ресурсов 1.21.1 — 34 | шаблон MDK |
| Р-32 | `ORIG/integration/JEIPlugin.java` | `@JeiPlugin`, `addIngredientInfo(..., VanillaTypes.ITEM_STACK, ...)` | API JEI 19.x для 1.21.1 | та же пара методов (`getPluginUid`, `registerRecipes(IRecipeRegistration)`) — [ПРОВЕРЕНО] javap по api-jar JEI |
| Р-33 | `ORIG/Events.java:10-11, 23` | `ItemColor`, `ItemColors`, `RegisterColorHandlersEvent` импортированы в общий класс | клиентские классы в общем коде | обработчик цвета живёт только в клиентском классе |

---

## 0.7. НЕЯСНО

### Н-1. Ветка `1.21.1` репозитория Ars Nouveau не существует

Факт: `git ls-remote --heads` показывает для 1.21 только `1.21.x`. Ветка датирована 2024-10-16 и отстаёт от выпущенных 5.13.4/5.14.0.

* Вариант А — **выбран**: логику и структуру читать в `1.21.x`, а сигнатуры брать только из sources jar 5.13.4.1438 (сверка с 5.14.0.1468). Так выполняется требование ТЗ «если метода нет в sources, значит его нет».
* Вариант Б: опираться только на ветку. Отклонён: в ней нет частей API, которые появились после октября 2024 года.

### Н-2. Собственная редкость `aeg_unique`

Цитата: `ORIG/registry/ModRegistry.java:89` — `public static final Rarity UNIQUE_RARITY = Rarity.create("aeg_unique", ChatFormatting.DARK_AQUA);`. В 1.21.1 создать новую редкость фабрикой нельзя; проверить наличие другого способа можно только компиляцией. Результат дописывается сюда после FR-01.

* Вариант А — **выбран по умолчанию**: ближайшая встроенная редкость `Rarity.RARE` (цвет «аква» вместо «тёмно-аква», редкость и механика те же). Без миксинов.
* Вариант Б: добавить собственную редкость через миксин. Отклонён: ТЗ запрещает миксины без отдельного разрешения.

Редкость `UNIQUE_RARITY` используется табличками и фрагментами; `UselessTablet` и `UselessTabletFragment` в оригинале имеют `Rarity.UNCOMMON` и не меняются.

### Н-3. Защита баулов от урона: сравнение источников урона по ссылке

Цитата: `ORIG/Events.java:85` — `(ev.getSource() == srcTbl.onFire() || ev.getSource() == srcTbl.inFire() || ev.getSource() == srcTbl.lava())`, аналогично на строках 94 и 103.

Что установлено [НЕ ПРОВЕРЕНО запуском оригинала]: источники урона в Minecraft создаются заново при каждом обращении (`damageSources().onFire()` возвращает новый объект), поэтому сравнение двух таких объектов через `==` не находит совпадений. Если это так, то в самом оригинале 1.9 огненный, земляной и водяной баулы не срабатывают, хотя их подсказки обещают защиту. Запустить оригинал 1.9 в этой песочнице нельзя (нет сборочной среды Forge 1.20.1), поэтому наблюдение оригинала отсутствует.

* Вариант А — **выбран по умолчанию**: по умолчанию (`egPortStrictBalance=true`) порт повторяет поведение оригинала; проверка включается только при `egPortStrictBalance=false`, где источник урона определяется по типу (`DamageSource.is(DamageTypes.ON_FIRE)` и так далее).
* Вариант Б: всегда определять источник по типу. Отклонён как значение по умолчанию: это меняет игровой баланс относительно 1.9 без ведома Хозяина.

### Н-4. Patchouli и GeckoLib

Факты: `META-INF/mods.toml` оригинала требует `patchouli` как обязательную зависимость, но в репозитории оригинала нет ни книги Patchouli, ни её ресурсов. Ars Nouveau 5.13.4 сам добавляет страницы для всех глифов аддонов в свою книгу: `AN513/setup/registry/Documentation.java:81-87` — `for (AbstractSpellPart spellPart : GlyphRegistry.getSpellpartMap().values()) { … addPage(new DocEntryBuilder(spellPart.getRegistryName().getNamespace(), glyphCategory(spellPart.getConfigTier()), spellPart.getLocalizationKey(), spellPart.getRegistryName()) … entry.addPage(GlyphEntry.create(spellPart));`. GeckoLib порт не вызывает.

* Вариант А — **выбран**: Patchouli не добавлять (переносить нечего), GeckoLib не объявлять прямой зависимостью — она приходит вместе с Ars Nouveau. Наличие GeckoLib и Patchouli в сборке проверяется в матрице загрузок (C).
* Вариант Б: добавить Patchouli как необязательную зависимость и создать книгу. Отклонён: содержимого книги нет в источниках, пришлось бы выдумывать тексты.

### Н-5. Смысл полей диагностической строки

ТЗ задаёт строку `[EG-PORT] Glyph cast: <glyph_id> by <player> mana=<n> tier=<n>` без расшифровки `mana` и `tier`.

* Вариант А — **выбран**: `mana` — стоимость глифа после конфига (`getCastingCost()`), `tier` — тир глифа (`getConfigTier().value`).
* Вариант Б: `mana` — мана игрока на момент каста. Отклонён: это величина технического состояния игрока, а не характеристика глифа; стоимость из строки видна нагляднее.

### Н-6. Определение нажатого Shift в подсказке предмета

Оригинал использует клиентские классы в общем коде (`ORIG/item/PassiveCast.java:144`). Способ без клиентских классов подтверждается компиляцией; результат дописывается после FR-01.

* Вариант А — **выбран по умолчанию**: штатная проверка Shift, доступная в общем коде 1.21.1, если такая есть в API.
* Вариант Б: отдельный класс в клиентском пакете, к которому общий код обращается только из `appendHoverText` (этот метод выполняется лишь на клиенте).

### Н-7. Смысл `egPortStrictBalance`

ТЗ: «если true, баланс строго как в 1.9 … Если false, разрешены локальные твики, но только через конфиг». У Ars Nouveau каждый глиф имеет собственный серверный конфиг (`general.cost`, `general.glyph_tier` и другие), которым владелец сервера может менять стоимость и тир.

* Вариант А — **выбран**: при `true` стоимость, тир и сила эффектов берутся из значений 1.9 независимо от конфига глифа; при `false` действуют значения конфига глифа Ars Nouveau.
* Вариант Б: при `true` разрешать только изменения, не дающие преимущества (дороже, слабее), и блокировать остальные. Отклонён: формулировка «строго как в 1.9» не предполагает частичных отклонений.

### Н-8. «Tablets give glyphs in Spellbook» и «рецепты Imbuement Chamber как в оригинале»

Факты: в исходнике таблички не выдают глифы — они снижают стоимость глифов своей школы на 50 маны (`ORIG/Events.java:59-60`, подсказка `tooltip.aeg.tablet`). Рецептов Imbuement Chamber в оригинале нет; эссенции — предметы Ars Nouveau.

* Вариант А — **выбран**: перенести то, что делает оригинал (скидка 50 маны; эссенции и их рецепты остаются у Ars Nouveau).
* Вариант Б: добавить табличкам выдачу глифов и собственные рецепты эссенций. Отклонён: это новая механика, которой нет в ветке 1.20.1, а повторная регистрация эссенций дала бы конфликт ID.

### Н-9. Лицензия оригинала

ТЗ и страница CurseForge указывают MIT; файл `LICENSE` в репозитории содержит текст The Unlicense; `mods.toml` оригинала содержит `license="GNU Lesser General Public License v3.0"`.

* Вариант А — **выбран**: порт распространяется по MIT, как указано в ТЗ и на странице автора; исходный файл `LICENSE` сохранён в проекте порта под именем `LICENSE_ORIGINAL.txt` без изменений, расхождение отмечено в README.
* Вариант Б: взять LGPL v3 из `mods.toml`. Отклонён: ТЗ прямо называет MIT.

### Н-10. Пустое заклинание на Spell Essence

ТЗ требует: «если заклинание пустое, Essence ничего не делает». В оригинале пустое заклинание всё равно проходит проверку `isScribedSpellValid` (строка 135 пропускает пустой список) и может включаться. Поведение оригинала с пустым заклинанием не наблюдалось.

Выбран вариант: если заклинание пустое, предмет не кастует, не проигрывает звук и не тратит прочность. Это прямое требование ТЗ (FR-05), оно отмечено в README как отличие от буквального кода оригинала.

---

## 0.8. Новые идентификаторы порта

Эти ID в оригинале не существовали; введены по требованиям ТЗ.

| Что | ID / имя | Зачем |
|---|---|---|
| Ключ конфига | `egPortDebugLogging` (false) | FR-09: включение диагностических строк |
| Ключ конфига | `egPortStrictBalance` (true) | FR-09: баланс 1.9 |
| Ключ конфига | `egPortAllowExperimentalGlyphs` (false) | FR-09: задел, в порту v1.0 не используется |
| Файл конфига | `ars_extended_glyphs-port.toml` (серверный) | три ключа выше |
| DataComponent | `ars_extended_glyphs:spell_essence` | FR-05: настройки Spell Essence |
| Команда | `/egport check`, `/egport glyph <id>` | раздел «Диагностика» ТЗ |
| Ключи lang | `aeg.passive_caster.rate`, `aeg.passive_caster.status.enabled`, `aeg.passive_caster.status.disabled`, `egport.*` | строки, зашитые в код оригинала, вынесены в lang; сообщения команды |

Ключи lang, тексты, ID предметов, глифов, рецептов, адвансментов и таблицы лута, существовавшие в оригинале, переносятся без переименований.

## 0.9. Уточнения по итогам сборки и запуска сервера

Добавлено после первой сборки и двух запусков выделенного сервера (NeoForge 21.1.268, Ars Nouveau 5.13.4).

1. **Формат ингредиентов в рецептах.** В 1.21.1 ингредиент — это `{"item": "id"}` или `{"tag": "id"}`; список альтернатив
   записывается массивом на месте ингредиента. Двойная обёртка `{"item": {"item": "id"}}` и обёртка списка в объект
   дают `JsonParseException: Failed to parse either. First: Not a json array`. Исправлено в 35 файлах рецептов.
2. **Редкость.** Хука `Item.getRarity(ItemStack)` в 1.21.1 нет. Редкость планшетов и бублов задаётся компонентом
   `DataComponents.RARITY` в `getDefaultInstance()` (итог Н-2: `Rarity.RARE`).
3. **Зачарование Spell Recursor.** Хука `canApplyAtEnchantingTable` в NeoForge 21.1 нет; ограничение «только Unbreaking»
   не перенесено.
4. **Список рецепта заклинания.** `Spell.recipe()` в Ars Nouveau 5.13.4 возвращает `Iterable<AbstractSpellPart>`,
   а не список.
5. **Настройки.** `isLoaded()` есть у `ModConfigSpec`, но не у объекта, который возвращает `getSpec()` у значения
   конфигурации. При строгом балансе значение из настройки глифа не читается.
6. **Подсказки команды.** `CommandSource.suggest` с потоком или списком строк в этой версии недоступен; подсказки
   `/egport glyph` собираются средствами Brigadier.
7. **GeckoLib.** Нужна на этапе компиляции: класс ритуального планшета Ars Nouveau наследует `GeoBlockEntity`.
   В `build.gradle` она подключена как `compileOnly` и как зависимость времени выполнения.
8. **Проверка на сервере.** Свойство JVM `egport.test=check` выполняет `/egport check` после старта сервера и
   останавливает его. Результат: 17 глифов, 18 предметов, 35 рецептов без ошибок, 0 строк `ERROR` в `server.log`.
9. **Не проверено.** Клиент, игра с игроком, другие аддоны Ars Nouveau — см. `TEST_REPORT_PORT.md`.
