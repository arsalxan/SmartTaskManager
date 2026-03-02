package com.learn.smartaskmanager.service;

import com.learn.smartaskmanager.exception.InvalidUserException;
import com.learn.smartaskmanager.model.User;
import com.learn.smartaskmanager.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService implements GenericService<User, Long> {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String name, boolean isAdmin) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidUserException("User name cannot be empty");
        }
        User user = new User(name, isAdmin);
        return userRepository.save(user);
    }

    @Override
    public Optional<User> findById(Long userId) {
        return userRepository.findByIdAndDeletedFalse(userId);
    }

    @Override
    public List<User> findAll(Pageable pageable) {
        return userRepository.findByDeletedFalse(pageable);
    }

    @Override
    public void deleteById(Long userId) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new InvalidUserException("User not found with ID: " + userId));
        user.setDeleted(true);
        userRepository.save(user);
    }
}
