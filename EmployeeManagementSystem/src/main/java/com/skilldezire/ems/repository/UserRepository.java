package com.skilldezire.ems.repository;

import com.skilldezire.ems.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link User} authentication accounts.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by unique username.
     *
     * @param username account username
     * @return optional matching user
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by unique email address.
     *
     * @param email account email
     * @return optional matching user
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether a username is already taken.
     *
     * @param username candidate username
     * @return true if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Checks whether an email address is already registered.
     *
     * @param email candidate email
     * @return true if email exists
     */
    boolean existsByEmail(String email);
}
