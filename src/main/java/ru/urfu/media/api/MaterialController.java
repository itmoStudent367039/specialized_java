package ru.urfu.media.api;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.urfu.media.service.MaterialService;
import java.util.List;

public abstract class MaterialController<I, O> {
    private final MaterialService<?, I, O> service;

    protected MaterialController(MaterialService<?, I, O> service) {
        this.service = service;
    }

    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrors.Error.class)))
    @ApiResponse(responseCode = "201", useReturnTypeSchema = true)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public O create(@Valid @RequestBody I input) {
        return service.create(input);
    }

    @GetMapping
    public List<O> list() {
        return service.list();
    }

    @ApiResponse(responseCode = "404", description = "Material not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrors.Error.class)))
    @ApiResponse(responseCode = "200", useReturnTypeSchema = true)
    @GetMapping("/{id}")
    public O get(@PathVariable long id) {
        return service.get(id);
    }

    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrors.Error.class)))
    @ApiResponse(responseCode = "404", description = "Material not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrors.Error.class)))
    @ApiResponse(responseCode = "200", useReturnTypeSchema = true)
    @PutMapping("/{id}")
    public O update(@PathVariable long id, @Valid @RequestBody I input) {
        return service.update(id, input);
    }

    @ApiResponse(responseCode = "404", description = "Material not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrors.Error.class)))
    @ApiResponse(responseCode = "204", useReturnTypeSchema = true)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
