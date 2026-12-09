package com.farm.repository;
import com.farm.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
/** Хранит учётные записи и ищет по нормализованной уникальной почте. */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
