package nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.mapper;

import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.dto.CalendarItemRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.dto.CalendarItemResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;

public class CalendarItemMapper {
    private CalendarItemMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static CalendarItem toDomain(CalendarItemRequest req) {
        return new CalendarItem(req.title(), req.description(), req.startAt(), req.endAt());
    }

    public static CalendarItemResponse toResponse(CalendarItem item) {
        return new CalendarItemResponse(
                item.getId(), item.getTitle(), item.getDescription(), item.getStartAt(), item.getEndAt()
        );
    }
}