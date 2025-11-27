package org.example.covorkingbookingmonolit.service;

import jakarta.transaction.Transactional;
import org.example.covorkingbookingmonolit.entity.*;
import org.example.covorkingbookingmonolit.repository.*;
import org.example.covorkingbookingmonolit.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private WorkPlaceRepository workPlaceRepository;

    @Autowired
    private BookingStatusRepository bookingStatusRepository;

    @Autowired
    private WorkPlaceStatusRepository workPlaceStatusRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MailSender mailSender;

    private Long getUserIdFromToken(String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7).trim();
            System.out.println("token ("+token+")");
        }
        token = token.replaceAll("\\s+", "");

        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("Невалидный токен! --BookingService--");
        }
        return jwtUtil.extractUserId(token);
    }

    @Scheduled(fixedRate = 1 * 60 * 1000)
    @Transactional
    public void updateExpiredBookings() {
        int updatedCount = bookingRepository.markExpiredBookingsAsCompleted();
        if (updatedCount > 0) {
            System.out.println("Автообновление бронирований: " + updatedCount + " бронирований помечены как completed");
        }
    }

    public Booking createBooking(String token, Long placeId, String startTime, String endTime) {
        Long userId = getUserIdFromToken(token);

        if (userId == null) throw new RuntimeException("Невалидный токен!");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        WorkPlace place = workPlaceRepository.findById(placeId)
                .orElseThrow(() -> new RuntimeException("Место не найдено"));

        if (place.getStatus().getStatusId() == 2L) {
            throw new RuntimeException("Рабочее место уже забронировано!");
        }

        BookingStatus bookedStatus = bookingStatusRepository.findById(2L)
                .orElseThrow(() -> new RuntimeException("Статус бронирования не найден"));

        WorkPlaceStatus bookedPlaceStatus = workPlaceStatusRepository.findById(2L)
                .orElseThrow(() -> new RuntimeException("Статус рабочего места не найден"));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setPlace(place);
        booking.setStartTime(java.sql.Timestamp.valueOf(startTime));
        booking.setEndTime(java.sql.Timestamp.valueOf(endTime));
        booking.setStatus(bookedStatus);

        place.setStatus(bookedPlaceStatus);
        workPlaceRepository.save(place);

        // Получение информации о локации через комнату
        Room room = roomRepository.findById(place.getRoom().getRoomId())
                .orElseThrow(() -> new RuntimeException("Комната не найдена"));

        Location location = locationRepository.findById(room.getLocation().getLocationId())
                .orElseThrow(() -> new RuntimeException("Локация не найдена"));

        String locationName = location.getLocationName();

        // Отправка уведомления по email
        String userEmail = user.getEmail();
        String subject = "Подтверждение бронирования";
        String content = "Здравствуйте, " + user.getUsername() + "!"
                + "\n\nВаше бронирование было успешно создано."
                + "\nЛокация: " + locationName
                + "\nВремя начала: " + startTime
                + "\nВремя окончания: " + endTime
                + "\n\nС уважением, команда WorkSpaceHub. ";
        mailSender.sendMail(userEmail, subject, content);

        return bookingRepository.save(booking);
    }


    public void cancelBooking(String token, Long bookingId) {
        Long userId = getUserIdFromToken(token);

        if (userId == null) throw new RuntimeException("Невалидный токен!");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Бронирование не найдено"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Нет доступа к отмене бронирования!");
        }

        BookingStatus cancelledStatus = bookingStatusRepository.findById(2L) // 2L = "CANCELLED"
                .orElseThrow(() -> new RuntimeException("Статус отмены не найден"));

        WorkPlaceStatus freePlaceStatus = workPlaceStatusRepository.findById(1L) // 1L = "FREE"
                .orElseThrow(() -> new RuntimeException("Статус рабочего места не найден"));

        booking.setStatus(cancelledStatus);
        bookingRepository.save(booking);

        WorkPlace place = booking.getPlace();
        place.setStatus(freePlaceStatus);


        // Отправка уведомления на почту об отмене бронирования
        String userEmail = user.getEmail();
        String subject = "Подтверждение бронирования";
        String content = "Здравствуйте, " + user.getUsername() +"!"
                + "\nВаше бронирование отменено. "
                + "\n\nС уважением, команда WorkSpaceHub. ";
        mailSender.sendMail(userEmail, subject, content);

        workPlaceRepository.save(place);
    }


    public List<Booking> getUserBookings(String token) {
        Long userId = getUserIdFromToken(token);
        return bookingRepository.findAll().stream()
                .filter(booking -> booking.getUser().getId().equals(userId))
                .toList();
    }

    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }
}
