# Лабораторная работа №2 (ПИС)

**Вариант №7:** «Нотариальная контора»  
**Сущность:** `Client` / `ClientShort`  
**Язык:** Java 21 + PostgreSQL 17 (чистый JDBC без фреймворков) + Checkstyle

## Паттерны, применённые в ЛР2
- **Стратегия (Strategy)** вместо наследования — `ClientRepFile` делегирует формат файла интерфейсу `FileStorageStrategy` (`JsonFileStrategy`, `YamlFileStrategy`).
- **Одиночка (Singleton) + делегация** — `DatabaseConnection` для работы с PostgreSQL.
- **Адаптер (Adapter)** — `ClientRepDBAdapter` включает `ClientRepDB` в общий интерфейс `ClientRepository`.
- **Декоратор (Decorator)** — `ClientRepDBDecorator` и `ClientRepFileDecorator` добавляют фильтрацию и сортировку в `getKNShortList` и `getCount`.

## Документация
- [Диаграмма классов UML](docs/CLASS_DIAGRAM.md)
- [Ответы на теоретические вопросы (a–j)](docs/THEORY_ANSWERS.md)
- [SQL-скрипт инициализации таблицы `clients`](sql/init.sql)

## Запуск
```bash
javac -encoding UTF-8 -cp "lib/postgresql-42.7.5.jar" -d out \
  src/utils/*.java src/models/*.java src/mappers/*.java src/db/*.java src/repositories/*.java src/Main.java
java -Dfile.encoding=UTF-8 -cp "out:lib/postgresql-42.7.5.jar" Main
checkstyle -c checkstyle.xml src
```
