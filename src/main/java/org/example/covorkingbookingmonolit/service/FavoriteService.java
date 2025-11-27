package org.example.covorkingbookingmonolit.service;

import org.example.covorkingbookingmonolit.entity.FavoriteLocation;
import org.example.covorkingbookingmonolit.entity.Location;
import org.example.covorkingbookingmonolit.entity.User;
import org.example.covorkingbookingmonolit.repository.FavoriteLocationRepository;
import org.example.covorkingbookingmonolit.repository.LocationRepository;
import org.example.covorkingbookingmonolit.repository.UserRepository;
import org.example.covorkingbookingmonolit.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteService {
    @Autowired
    private FavoriteLocationRepository favoriteLocationRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private Long getUserIdFromToken(String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("Невалидный токен!");
        }
        return jwtUtil.extractUserId(token);
    }

    public void addToFavorites(String token, Long locationId) {
        Long userId = getUserIdFromToken(token);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Локация не найдена"));

        if (favoriteLocationRepository.existsByUserIdAndLocation_LocationId(userId, locationId)) {
            throw new RuntimeException("Эта локация уже в вашем избранном");
        }

        FavoriteLocation favoriteLocation = new FavoriteLocation();
        favoriteLocation.setUser(user);
        favoriteLocation.setLocation(location);

        favoriteLocationRepository.save(favoriteLocation);
    }

    public void removeFromFavorites(String token, Long locationId) {
        Long userId = getUserIdFromToken(token);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Локация не найдена"));

        if (!favoriteLocationRepository.existsByUserIdAndLocation_LocationId(userId, locationId)) {
            throw new RuntimeException("Эта локация не найдена в вашем избранном");
        }

        FavoriteLocation favoriteLocation = favoriteLocationRepository
                .findByUserIdAndLocation_LocationId(userId, locationId);

        if (favoriteLocation == null) {
            throw new RuntimeException("Ошибка при получении записи");
        }

        favoriteLocationRepository.delete(favoriteLocation);
    }

    public List<Location> getUserFavorites(String token) {
        Long userId = getUserIdFromToken(token);

        List<FavoriteLocation> favorites = favoriteLocationRepository.findAllByUserId(userId);
        return favorites.stream()
                .map(FavoriteLocation::getLocation)
                .toList();
    }
}
