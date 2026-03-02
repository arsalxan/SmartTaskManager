package com.learn.smartaskmanager.repository;

import com.learn.smartaskmanager.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByDeletedFalse(Pageable pageable);
    Optional<User> findByIdAndDeletedFalse(Long id);
}
