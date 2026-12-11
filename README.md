# Планувальник задач

**Spring Framework, Лабораторна робота №2.** Тема: створення та зв'язування компонентів.
**Варіант 20:** Планувальник задач.

## Функціонал
- створення, редагування та видалення задач
- відмітка задачі як «виконана»
- сортування за пріоритетом та за датою
- сторінка `/beans` з демонстрацією singleton і prototype

## Технології
Java 21, Spring Boot, Spring Web, Thymeleaf, Maven

## Відповідність вимогам лабораторної

| Вимога | Де реалізовано |
|---|---|
| `@Repository` (заглушка) | `InMemoryTaskRepository` (дані зберігаються в пам'яті) |
| `@Service` | `TaskService` |
| `@Controller` + Thymeleaf | `TaskController`, шаблони в `resources/templates` |
| `@Component` | `AuditLogger`, `TaskValidator` |
| `@Bean` | `AppConfig` (`DateTimeFormatter`, `OperationStamp`) |
| singleton | `AuditLogger`, `TaskService` (за замовчуванням) |
| prototype | `OperationStamp` (`@Scope("prototype")`) |
| ін'єкція через конструктор | `TaskService` (`TaskRepository`), `TaskController` |
| ін'єкція через сетер | `TaskService.setValidator(...)` |
| ін'єкція в поле | `TaskService.auditLogger` (`@Autowired`) |

## Структура проєкту
- `model`: `Task`, `Priority`
- `repository`: `TaskRepository`, `InMemoryTaskRepository`
- `service`: `TaskService`, `TaskValidator`, `AuditLogger`, `OperationStamp`
- `controller`: `TaskController`
- `config`: `AppConfig`

## Запуск
1. Клонувати репозиторій.
2. Запустити `TaskPlannerApplication` з IDE або виконати `./mvnw spring-boot:run`.
3. Відкрити http://localhost:8080