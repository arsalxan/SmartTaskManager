package com.learn.smartaskmanager.service;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface GenericService<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll(Pageable pageable);
    void deleteById(ID id);
}
