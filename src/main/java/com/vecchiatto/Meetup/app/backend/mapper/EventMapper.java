package com.vecchiatto.Meetup.app.backend.mapper;

import com.vecchiatto.Meetup.app.backend.dto.response.EventResponse;
import com.vecchiatto.Meetup.app.backend.entity.Event;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EventMapper {

    public EventResponse toResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .location(event.getLocation())
                .eventDate(event.getEventDate())
                .maxAttendees(event.getMaxAttendees())
                .attendeeCount(event.getAttendeeCount())
                .full(event.isFull())
                .status(event.getStatus())
                .organizerId(event.getOrganizer() != null ? event.getOrganizer().getId() : null)
                .organizerUsername(event.getOrganizer() != null ? event.getOrganizer().getUsername() : null)
                .categoryId(event.getCategory() != null ? event.getCategory().getId() : null)
                .categoryName(event.getCategory() != null ? event.getCategory().getName() : null)
                .createdAt(event.getCreatedAt())
                .build();
    }

    public List<EventResponse> toResponseList(List<Event> events) {
        return events.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}