package com.app.service;

import com.app.domain.UserEntity;
import com.app.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity resolve(String emailHeader) {
        String email = (emailHeader == null || emailHeader.isBlank()) ? "demo@local.dev" : emailHeader;
        return userRepository.findByEmail(email).orElseGet(() -> {
            UserEntity user = new UserEntity();
            user.setEmail(email);
            user.setDisplayName(email.split("@")[0]);
            return userRepository.save(user);
        });
    }
}
