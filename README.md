# BattlePass31 (Paper 1.21.11)

Полноценный плагин **Battle Pass на 31 день** для серверов **Paper 1.21.11** (Java 21, Maven).

## Основные возможности
- **Строгий график на 31 день**: награды заранее распределены по дням 1–31 в `config.yml`, без случайной выдачи.
- **Защита от дюпа и повторного получения**:
  - SQLite хранилище с `PRIMARY KEY (player_uuid, day)` и `INSERT OR IGNORE`.
  - Потокобезопасные блокировки на время выдачи награды.
  - Проверка свободного слота в инвентаре до фиксации награды.
- **GUI на 54 слота**: слоты `0..30` соответствуют дням `1..31`, визуально различаются полученные, доступные, заблокированные и истёкшие награды.
- **MiniMessage и HEX**: поддержка тегов `<gradient>`, `<#RRGGBB>`, `&#RRGGBB` и legacy-форматирования.
- **Команды и права**:
  - `/bpass` / `/bpass open` — открыть меню (`battlepass.use`)
  - `/bpass claim <day>` — забрать награду за день (`battlepass.use`)
  - `/bpass reload` — перезагрузить конфиг (`battlepass.reload`)
  - `/bpass admin [игрок]` — админ-меню выдачи/сброса наград (`battlepass.admin`)

## Сборка
```bash
mvn -B clean package
```
Готовый JAR появится в `target/BattlePass31-1.0.0.jar`. GitHub Actions (`.github/workflows/build.yml`) автоматически собирает JAR при каждом пуше и PR.

## Установка
1. Поместите `BattlePass31-1.0.0.jar` в папку `plugins/` вашего сервера Paper 1.21.11.
2. Запустите сервер и настройте `battle-pass.start-time` в `plugins/BattlePass31/config.yml`.
3. Выполните `/bpass reload` или перезапустите сервер.
