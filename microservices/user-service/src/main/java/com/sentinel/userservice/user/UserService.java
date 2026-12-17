package com.sentinel.userservice.user;

import com.sentinel.userservice.common.exception.DuplicateEmailException;
import com.sentinel.userservice.common.exception.UserNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User create(String email, String firstName, String lastName) {

        if (userRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new DuplicateEmailException(email);
        }

        User user = User.create(email, firstName, lastName);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User get(UUID userId) {
        return findUser(userId);
    }

    @Transactional
    public User updateStatus(UUID userId, UserStatus status) {

        User user = findUser(userId);

        user.changeStatus(status);

        return user;
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }
}