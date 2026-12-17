package com.farm.repository;
import com.farm.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Хранит учётные записи и ищет по нормализованной уникальной почте.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Находит учётную запись по нормализованной почте.
     * @param email электронная почта
     * @return результат выборки с учётом условий метода
     */
    Optional<User> findByEmail(String email);
    /**
     * Проверяет наличие учётной записи с указанной почтой.
     * @param email электронная почта
     * @return true, если проверяемое условие выполнено; иначе false
     */
    boolean existsByEmail(String email);
}
