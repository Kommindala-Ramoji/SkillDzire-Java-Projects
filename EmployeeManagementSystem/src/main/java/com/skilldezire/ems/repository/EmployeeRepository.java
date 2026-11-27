package com.skilldezire.ems.repository;

import com.skilldezire.ems.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Employee} entities.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Finds an employee by unique work email.
     *
     * @param email the employee email
     * @return optional matching employee
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Finds an employee by unique employee code.
     *
     * @param employeeCode the employee code
     * @return optional matching employee
     */
    Optional<Employee> findByEmployeeCode(String employeeCode);

    /**
     * Checks whether an employee already uses the given email.
     *
     * @param email the email address to verify
     * @return true if an employee exists with the email
     */
    boolean existsByEmail(String email);

    /**
     * Checks whether an employee already uses the given employee code.
     *
     * @param employeeCode the employee code to verify
     * @return true if an employee exists with the code
     */
    boolean existsByEmployeeCode(String employeeCode);

    /**
     * Lists all employees belonging to a specific department.
     *
     * @param departmentId the department identifier
     * @return employees in the department
     */
    List<Employee> findByDepartmentId(Long departmentId);

    /**
     * Lists all currently active employees.
     *
     * @return active employees
     */
    List<Employee> findByActiveTrue();
}
