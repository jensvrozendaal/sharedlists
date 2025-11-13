// src/main/java/.../controller/calendar/item/CalendarItemController.java
package nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.item;

import jakarta.validation.Valid;
import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.dto.CalendarItemRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.dto.CalendarItemResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.mapper.CalendarItemMapper;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.service.CalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/calendar/item")
@Validated
public class CalendarItemController {

    private final CalendarService service;

    public CalendarItemController(CalendarService service) {
        this.service = service;
    }


    /**
     * Create a new calendar item
     * Example:<br>
     * POST /api/calendar/item<br>
     * Body:<br>
     * <code>
     * {<br>
     * "title": "Meeting with team",<br>
     * "description": "Discuss project updates",<br>
     * "startAt": "2023-10-01T10:00:00Z",<br>
     * "endAt": "2023-10-01T11:00:00Z"<br>
     * }</code>
     **/
    @PostMapping
    public ResponseEntity<CalendarItem> add(@Valid @RequestBody CalendarItemRequest body) {
        CalendarItem saved = service.create(
                body.title(), body.description(), body.startAt(), body.endAt()
        );
        CalendarItemResponse response = CalendarItemMapper.toResponse(saved);
        return ResponseEntity
                .created(URI.create("/api/calendar/item/" + response.id()))
                .body(saved);
    }


    /**
     * Get a single calendar item by id
     **/
    @GetMapping("/{id}")
    public ResponseEntity<CalendarItemResponse> get(@PathVariable UUID id) {
        CalendarItem item = service.get(id);
        return ResponseEntity.ok(CalendarItemMapper.toResponse(item));
    }

    /**
     * Get all calendar items in a given range using ISO format
     * Example:<br>
     * GET /api/calendar/item?from=2023-01-01T00:00:00Z&to=2023-12-31T23:59:59Z
     **/
    @GetMapping
    public ResponseEntity<List<CalendarItemResponse>> getByRange(@RequestParam Instant from, @RequestParam Instant to) {
        List<CalendarItemResponse> result = service.findInRange(from, to)
                .stream().map(CalendarItemMapper::toResponse).toList();
        return ResponseEntity.ok(result);
    }


    /**
     * Delete a single calendar item by id
     * Example:<br>
     * DELETE /api/calendar/item/12345678-1234-1234-1234-123456789012
     **/
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        System.out.println("Deleting calendar item with id: %s%n" + id);
        if (service.get(id) == null) {
            return ResponseEntity.notFound().build();
        }
        service.delete(id);
        if (service.get(id) == null) {
            System.out.println("Calendar item with id: %s%n" + id + " was deleted");
            return ResponseEntity.noContent().build();
        }
        System.out.println("Calendar item with id: %s%n" + id + " was  NOT  deleted");
        return ResponseEntity.badRequest().build();
    }

    /**
     * Get all calendar items
     * Example:<br>
     * GET /api/calendar/item
     **/
    @GetMapping("/all")
    public ResponseEntity<List<CalendarItemResponse>> getAll() {
        List<CalendarItemResponse> result = service.findAll()
                .stream().map(CalendarItemMapper::toResponse).toList();
        return ResponseEntity.ok(result);
    }

    /**
     * Update calendar item
     * Example:<br>
     * PUT /api/calendar/item?from=2023-01-01T00:00:00Z&to=2023-12-31T23:59:59Z
     **/
    @PutMapping("/{id}")
    public ResponseEntity<CalendarItemResponse> update(@PathVariable UUID id, @Valid @RequestBody CalendarItemRequest body) {
        if (service.get(id) == null) {
            return ResponseEntity.notFound().build();
        }
        CalendarItem updated = service.create(
                body.title(), body.description(), body.startAt(), body.endAt()
        );
        CalendarItemResponse response = CalendarItemMapper.toResponse(updated);
        return ResponseEntity
                .created(URI.create("/api/calendar/item/" + response.id()))
                .body(response);
    }
}
