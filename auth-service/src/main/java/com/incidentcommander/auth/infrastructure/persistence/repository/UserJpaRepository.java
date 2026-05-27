package com.incidentcommander.auth.infrastructure.persistence.repository;

import com.incidentcommander.auth.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link UserEntity}.
 *
 * <p>Derived query methods are backed by Hibernate; all queries target the
 * {@code auth.users} table as declared on the entity.
 */
@Repository
public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

    /**
     * Looks up a user by their unique username.
     *
     * @param username the username to search for (case-sensitive)
     * @return an {@link Optional} containing the matching entity, or empty if not found
     */
    Optional<UserEntity> findByUsername(String username);

    /**
     * Looks up a user by their unique email address.
     *
     * @param email the email address to search for (case-sensitive)
     * @return an {@link Optional} containing the matching entity, or empty if not found
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * Checks whether a user with the given username already exists.
     *
     * @param username the username to check
     */
    boolean existsByUsername(String username);

    /**
     * Checks whether a user with the given email already exists.
     *
     * @param email the email to check
     */
    boolean existsByEmail(String email);
}
