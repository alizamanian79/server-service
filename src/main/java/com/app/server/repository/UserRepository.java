package com.app.server.repository;


import com.app.server.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.PagingAndSortingRepository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>,PagingAndSortingRepository<User, Long> {
    Optional<User> findUserByUsername(String username);
    Optional<User> findUserById(Long id);

    Page<User> findAll(Pageable pageable);
}
