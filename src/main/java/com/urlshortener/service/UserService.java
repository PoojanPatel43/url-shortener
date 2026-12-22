package com.urlshortener.service;

import com.urlshortener.dto.UpdateUserRequest;
import com.urlshortener.dto.UserResponse;
import com.urlshortener.entity.User;
import com.urlshortener.exception.BadRequestException;
import com.urlshortener.exception.ResourceNotFoundException;
import com.urlshortener.repository.RefreshTokenRepository;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UrlRepository urlRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(User user) {
        log.debug("Fetching profile for user: {}", user.getId());
        return mapToUserResponse(findById(user.getId()));
    }

    @Transactional
    public UserResponse updateUser(User user, UpdateUserRequest request) {
        User fullUser = findById(user.getId());
        boolean changed = false;

        if (request.getName() != null && !request.getName().isBlank()) {
            fullUser.setName(request.getName().trim());
            changed = true;
        }

        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (request.getCurrentPassword() == null || request.getCurrentPassword().isBlank()) {
                throw new BadRequestException("Current password is required to change password");
            }

            if (!passwordEncoder.matches(request.getCurrentPassword(), fullUser.getPassword())) {
                log.warn("Failed password change attempt for user: {}", fullUser.getEmail());
                throw new BadRequestException("Current password is incorrect");
            }

            if (passwordEncoder.matches(request.getNewPassword(), fullUser.getPassword())) {
                throw new BadRequestException("New password must be different from current password");
            }

            fullUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
            refreshTokenRepository.deleteByUser(fullUser);
            log.info("Password updated and refresh tokens revoked for user: {}", fullUser.getEmail());
            changed = true;
        }

        if (changed) {
            userRepository.save(fullUser);
            log.info("User profile updated: {}", fullUser.getEmail());
        }

        return mapToUserResponse(fullUser);
    }

    public UserResponse mapToUserResponse(User user) {
        long totalUrls = urlRepository.countByUser(user);
        long totalClicks = urlRepository.getTotalClicksByUser(user);

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .enabled(user.getEnabled())
                .totalUrls(totalUrls)
                .totalClicks(totalClicks)
                .createdAt(user.getCreatedAt())
                .build();
    }

    @Transactional
    public void deleteUser(User user) {
        User fullUser = findById(user.getId());
        userRepository.delete(fullUser);
        log.info("User deleted: {}", fullUser.getEmail());
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
