package com.ticketing.ticketing_service.event;

import com.ticketing.ticketing_service.common.exception.BusinessValidationException;
import com.ticketing.ticketing_service.common.exception.ResourceNotFoundException;
import com.ticketing.ticketing_service.event.dto.CreateEventRequest;
import com.ticketing.ticketing_service.event.dto.CreateSeatsBatchRequest;
import com.ticketing.ticketing_service.event.dto.EventResponse;
import com.ticketing.ticketing_service.event.dto.SeatResponse;
import com.ticketing.ticketing_service.user.Role;
import com.ticketing.ticketing_service.user.User;
import com.ticketing.ticketing_service.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;

    public EventService(EventRepository eventRepository, SeatRepository seatRepository, UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public EventResponse createEvent(CreateEventRequest createEventRequest) {
        User organizer = userRepository.findById(createEventRequest.organizerId())
                .orElseThrow(() -> new ResourceNotFoundException
                        ("Organizer not found with id: " + createEventRequest.organizerId()));

        if (organizer.getRole() != Role.ORGANIZER) {
            throw new BusinessValidationException("User with id " + organizer.getId() + " is not an organizer");
        }

        Event event = Event.builder()
                .organizer(organizer)
                .title(createEventRequest.title())
                .description(createEventRequest.description())
                .venue(createEventRequest.venue())
                .startsAt(createEventRequest.startsAt())
                .status(EventStatus.DRAFT)
                .build();

        Event savedEvent = eventRepository.save(event);

        return toEventResponse(savedEvent);
    }

    @Transactional
    public List<SeatResponse> createSeatsBatch(UUID eventId, CreateSeatsBatchRequest createSeatsBatchRequest) {
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new ResourceNotFoundException
                ("Event not found with id: " + eventId));

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BusinessValidationException("Event with id " + event.getId() + " is not status draft");
        }

        List<Seat> seatsList = new ArrayList<>();

        for (int row = 1; row <= createSeatsBatchRequest.rowCount(); row++) {
            for (int seat = 1; seat <= createSeatsBatchRequest.seatsPerRow(); seat++) {
                seatsList.add(Seat.builder()
                        .event(event)
                        .sector(createSeatsBatchRequest.sector())
                        .rowNum(row)
                        .seatNum(seat)
                        .price(createSeatsBatchRequest.price())
                        .status(SeatStatus.AVAILABLE)
                        .build());
            }
        }

        List<Seat> savedSeats = seatRepository.saveAll(seatsList);

        return savedSeats.stream().map(this::toSeatResponse).toList();
    }

    @Transactional
    public EventResponse publishEvent(UUID eventId) {
        Event event = eventRepository.findById(eventId).orElseThrow(() -> new ResourceNotFoundException
                ("Event not found with id: " + eventId));

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BusinessValidationException("Event with id " + event.getId() + " is not status draft");
        }
        if (!seatRepository.existsByEventId(eventId)) {
            throw new BusinessValidationException("Seats not exists in event with id " + event.getId());
        }

        event.setStatus(EventStatus.PUBLISHED);
        Event savedEvent = eventRepository.save(event);
        return toEventResponse(savedEvent);

    }

    @Transactional(readOnly = true)
    public List<EventResponse> getPublishedEvents() {
        List<Event> eventList = eventRepository.findAllByStatus(EventStatus.PUBLISHED);
        return eventList.stream().map(this::toEventResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getEventSeats(UUID eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event with id " + eventId + " not exists");
        }

        List<Seat> seatList = seatRepository.findAllByEventIdOrderBySectorAscRowNumAscSeatNumAsc(eventId);
        return seatList.stream().map(this::toSeatResponse).toList();
    }

    private EventResponse toEventResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getOrganizer().getId(),
                event.getTitle(),
                event.getDescription(),
                event.getVenue(),
                event.getStartsAt(),
                event.getStatus());
    }

    private SeatResponse toSeatResponse(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getSector(),
                seat.getRowNum(),
                seat.getSeatNum(),
                seat.getPrice(),
                seat.getStatus()
        );
    }
}
