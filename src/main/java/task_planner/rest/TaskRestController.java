package task_planner.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import task_planner.model.Priority;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tasks", description = "RESTful API для керування задачами планувальника (CRUD, фільтрація, пагінація, RFC 7386 / RFC 6902 PATCH)")
public class TaskRestController {

    public static final String MERGE_PATCH_MEDIA_TYPE = "application/merge-patch+json";
    public static final String JSON_PATCH_MEDIA_TYPE = "application/json-patch+json";

    private final TaskRestService restService;

    public TaskRestController(TaskRestService restService) {
        this.restService = restService;
    }

    @GetMapping
    @Operation(
            summary = "Отримати список задач з фільтрацією та пагінацією",
            description = "Повертає сторінку задач із можливістю фільтрації за статусом виконання (done), пріоритетом (priority) та підрядком у назві (search), а також сортування та пагінації."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список задач успішно отримано"),
            @ApiResponse(responseCode = "400", description = "Некоректні параметри запиту або пагінації",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<PageResponse<TaskResponse>> getTasks(
            @Parameter(description = "Фільтр за станом виконання задачі", example = "false")
            @RequestParam(required = false) Boolean done,

            @Parameter(description = "Фільтр за пріоритетом задачі", example = "HIGH")
            @RequestParam(required = false) Priority priority,

            @Parameter(description = "Пошук за підрядком у назві задачі (без урахування регістру)", example = "Spring")
            @RequestParam(required = false) String search,

            @Parameter(description = "Поле сортування: id, priority або date", example = "priority")
            @RequestParam(required = false) String sort,

            @Parameter(description = "Номер сторінки (починаючи з 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Кількість елементів на сторінці (1..100)", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(restService.findFilteredAndPaged(done, priority, search, sort, page, size));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Отримати задачу за ідентифікатором",
            description = "Повертає детальну інформацію про конкретну задачу за її числовим ідентифікатором."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Задачу знайдено"),
            @ApiResponse(responseCode = "400", description = "Некоректний формат ідентифікатора",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Задачу з вказаним id не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<TaskResponse> getTaskById(
            @Parameter(description = "Ідентифікатор задачі", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(restService.getById(id));
    }

    @PostMapping
    @Operation(
            summary = "Створити нову задачу",
            description = "Створює нову задачу після перевірки валідності даних і повертає статус 201 Created із заголовком Location та створеним ресурсом."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Задачу успішно створено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації вхідних даних",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskCreateRequest request
    ) {
        TaskResponse created = restService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Повністю оновити задачу",
            description = "Повністю замінює стан задачі з вказаним id новими даними згідно з моделлю повного оновлення (PUT)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Задачу успішно оновлено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації або некоректний id",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Задачу не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<TaskResponse> updateTask(
            @Parameter(description = "Ідентифікатор задачі", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request
    ) {
        return ResponseEntity.ok(restService.replace(id, request));
    }

    @PatchMapping(
            value = "/{id}",
            consumes = {MERGE_PATCH_MEDIA_TYPE, MediaType.APPLICATION_JSON_VALUE}
    )
    @Operation(
            summary = "Частково оновити задачу (RFC 7386 JSON Merge Patch)",
            description = "Застосовує часткове оновлення задачі за стандартом RFC 7386 (application/merge-patch+json або application/json): передаються лише поля, які потрібно змінити."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Часткове оновлення застосовано"),
            @ApiResponse(responseCode = "400", description = "Некоректні значення полів або формат JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Задачу не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<TaskResponse> mergePatchTask(
            @Parameter(description = "Ідентифікатор задачі", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Об'єкт з полями для часткового оновлення (RFC 7386)",
                    content = @Content(examples = @ExampleObject(value = "{\"done\": true, \"priority\": \"HIGH\"}"))
            )
            @RequestBody Map<String, Object> patchFields
    ) {
        return ResponseEntity.ok(restService.mergePatch(id, patchFields));
    }

    @PatchMapping(
            value = "/{id}",
            consumes = JSON_PATCH_MEDIA_TYPE
    )
    @Operation(
            summary = "Частково оновити задачу (RFC 6902 JSON Patch)",
            description = "Застосовує послідовність операцій (replace, add, remove, test) за стандартом RFC 6902 (application/json-patch+json)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Операції JSON Patch успішно виконано"),
            @ApiResponse(responseCode = "400", description = "Некоректна операція, шлях або значення",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Задачу не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Умова операції 'test' не виконана",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<TaskResponse> jsonPatchTask(
            @Parameter(description = "Ідентифікатор задачі", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Масив операцій RFC 6902",
                    content = @Content(examples = @ExampleObject(
                            value = "[{\"op\": \"replace\", \"path\": \"/done\", \"value\": true}]"
                    ))
            )
            @RequestBody List<TaskRestService.JsonPatchOperation> operations
    ) {
        return ResponseEntity.ok(restService.jsonPatch(id, operations));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Видалити задачу",
            description = "Видаляє задачу за вказаним ідентифікатором і повертає статус 204 No Content."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Задачу успішно видалено"),
            @ApiResponse(responseCode = "404", description = "Задачу не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> deleteTask(
            @Parameter(description = "Ідентифікатор задачі", example = "1")
            @PathVariable Long id
    ) {
        restService.delete(id);
        return ResponseEntity.noContent().build();
    }
}