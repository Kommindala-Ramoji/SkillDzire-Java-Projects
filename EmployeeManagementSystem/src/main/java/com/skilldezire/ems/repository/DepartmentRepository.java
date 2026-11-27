package com.skilldezire.ems.repository;

import com.skilldezire.ems.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Department} entities.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * Finds a department by case-insensitive name.
     *
     * @param name department name
     * @return optional matching department
     */
    Optional<Department> findByNameIgnoreCase(String name);

    /**
     * Finds a department by case-insensitive code.
     *
     * @param code department code
     * @return optional matching department
     */
    Optional<Department> findByCodeIgnoreCase(String code);

    /**
     * Checks whether a department exists with the specified name.
     *
     * @param name department name
     * @return true if found
     */
    boolean existsByNameIgnoreCase(String name);
}
