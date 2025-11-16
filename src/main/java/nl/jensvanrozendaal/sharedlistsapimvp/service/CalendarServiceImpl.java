package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.CalendarItemJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CalendarServiceImpl implements CalendarService {

    private final CalendarItemJpaRepository repository;

    public CalendarServiceImpl(CalendarItemJpaRepository repository) {
        this.repository = repository;
    }

    public CalendarItem update(UUID id, String title, String description, Instant start, Instant end) {
        CalendarItem item = get(id);
        if (item == null) {
            throw new IllegalArgumentException("Calendar item not found with id: " + id);
        }
        item.setTitle(title);
        item.setDescription(description);
        item.setStartAt(start);
        item.setEndAt(end);
        return repository.save(item);
    }

    @Override
    public CalendarItem get(UUID id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public CalendarItem create(String title, String description, Instant start, Instant end) {
        // Validatie
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end time cannot be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Maak nieuw item
        CalendarItem item = new CalendarItem(title, description, start, end);

        // Opslaan in database
        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarItem> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarItem> findInRange(Instant from, Instant to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("From and to cannot be null");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("From must be before to");
        }

        return repository.findByRange(from, to);
    }

    @Override
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Calendar item not found with id: " + id);
        }
        repository.deleteById(id);
    }
}