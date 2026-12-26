# Ответы на теоретические вопросы к защите ЛР2

### a. Опишите, как вы понимаете утверждение «Используйте делегацию вместо наследования», приведите тривиальный пример
Наследование создаёт жёсткую связь между родителем и потомком на этапе компиляции (изменение родителя ломает потомков, нельзя сменить поведение во время работы программы).
**Делегация** — передача выполнения задачи другому объекту, хранящемуся внутри как поле. Это делает классы слабо связанными и гибкими.

```java
class Printer {
    void print(String text) { System.out.println(text); }
}

class Report {
    private final Printer printer = new Printer(); // делегация
    void show() { printer.print("Отчёт готов"); }
}
```
*Примеры из нашей ЛР2:*
1. `ClientRepFile` не имеет наследников для каждого формата, а **делегирует** парсинг/сериализацию полю `FileStorageStrategy` (`JsonFileStrategy` или `YamlFileStrategy`).
2. `ClientRepDB` не наследует `DatabaseConnection`, а **делегирует** ему выполнение SQL-запросов.

---

### b. Что такое отношение ассоциации в ООП? Разновидности ассоциации
**Ассоциация** — связь между независимыми классами, когда один объект знает о другом и вызывает его методы.
Разновидности:
1. **Простая ассоциация (`-->`)** — независимая связь (клиент и нотариус).
2. **Агрегация (`o--`)** — «целое–часть» со **слабой связью**: часть передаётся извне и живёт отдельно от целого (`ClientRepFile` и `FileStorageStrategy`, `ClientRepDBAdapter` и `ClientRepDB`).
3. **Композиция (`*--`)** — «целое–часть» с **жёсткой связью**: часть создаётся внутри целого и уничтожается вместе с ним.

---

### c. Опишите проблему и место применения паттерна «Стратегия» как пример делегации
**Проблема:** нужно выполнять одну и ту же задачу (хранение клиентов в файле) разными алгоритмами (JSON, YAML, XML). Наследование прибивает формат к классу и плодит дублирующиеся подклассы; ветвления `if/else` нарушают Open/Closed.
**Решение (Стратегия):** вынести алгоритм формата за интерфейс `FileStorageStrategy`, реализовать `JsonFileStrategy` и `YamlFileStrategy`, а в `ClientRepFile` хранить ссылку на стратегию и **делегировать** ей `parse` и `serialize`. Формат можно даже сменить на лету через `setStrategy(...)`.

---

### d. Тривиальный пример наследования и реализации паттерна «Стратегия», объясните разницу
**Наследование (жёстко фиксируется при компиляции):**
```java
abstract class FileRepo { abstract void save(); }
class JsonRepo extends FileRepo { void save() { /* JSON */ } }
```
**Стратегия (делегация, можно подменить на лету):**
```java
interface FormatStrategy { void save(); }
class JsonStrategy implements FormatStrategy { public void save() { /* JSON */ } }
class FileRepo {
    private FormatStrategy strategy;
    FileRepo(FormatStrategy strategy) { this.strategy = strategy; }
    void setStrategy(FormatStrategy strategy) { this.strategy = strategy; }
    void save() { strategy.save(); }
}
```
**Разница:** при наследовании способ сохранения прибит к классу навсегда; со Стратегией класс один (`ClientRepFile`), а алгоритм меняется подстановкой нужной стратегии (принцип делегации и Open/Closed).

---

### e. Приведите пример ситуации, когда нет необходимости в применении паттерна
Когда логика проста, уникальна и не предполагает вариантов расширения — например, утилита `ValidationUtils.isBlank(...)`. Паттерн ради паттерна (оверинжиниринг) только усложнит код без пользы.

---

### f. Какой класс отвечает за работу с БД? Как осуществляется работа?
За подключение и выполнение SQL-запросов отвечает **`db.DatabaseConnection`** (паттерн **Одиночка**), а бизнес-запросы сущности `Client` находятся в **`repositories.ClientRepDB`**, который делегирует их `DatabaseConnection`.
Работа идёт через чистый **JDBC (`java.sql.*`)** без ORM/фреймворков: `DriverManager.getConnection(...)` → `PreparedStatement` (параметризованные SQL-запросы) → `executeQuery()` / `executeUpdate()`.

---

### g. В каком формате объект указанного класса возвращает результат SQL-запроса `SELECT`?
На уровне JDBC `PreparedStatement.executeQuery()` возвращает **`java.sql.ResultSet`** — курсор по строкам таблицы (`rs.next()`, `rs.getInt(...)`, `rs.getString(...)`).
В `DatabaseConnection` методы `queryList(...)` и `queryOne(...)` сразу преобразуют `ResultSet` через `RowMapper<T>` в доменные объекты **`List<ClientShort>`**, **`Client`** или **`Integer`**.

---

### h. Опишите проблему и место паттерна «Одиночка» (Singleton) в разработке
**Проблема:** ресурсы вроде менеджера подключения к БД, конфига или логгера должны существовать в **одном экземпляре** на всё приложение, чтобы не плодить лишние сетевые соединения и не расходовать память.
**Решение:** скрыть конструктор (`private`) и выдавать единственный экземпляр через `static getInstance()`.

---

### i. Пример реализации паттерна «Одиночка» и способ проверки корректности его работы
```java
public final class DatabaseConnection {
    private static volatile DatabaseConnection instance;
    private DatabaseConnection() {}

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
}
```
**Проверка корректности:** сравнить ссылки двух вызовов через `==`:
`DatabaseConnection.getInstance() == DatabaseConnection.getInstance()` должно вернуть `true`, а `new DatabaseConnection()` извне не должно компилироваться.

---

### j. В чём необходимость использования полей и методов класса (`static`)? Приведите два практических примера
Статические поля и методы принадлежат самому классу и доступны без создания объекта `new`.
1. **Паттерн Одиночка** (`DatabaseConnection.instance` и `DatabaseConnection.getInstance()`): статическое поле хранит единственный экземпляр, а статический метод отдаёт его глобально.
2. **Валидация и stateless-утилиты** (`Client.validateInn(...)`, `ValidationUtils.checkLength(...)`, `ClientMapper.toShort(...)`): не требуют состояния конкретного объекта и вызываются до создания экземпляра.
