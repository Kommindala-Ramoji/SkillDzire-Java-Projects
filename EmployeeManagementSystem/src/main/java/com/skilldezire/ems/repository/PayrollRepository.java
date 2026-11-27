package com.skilldezire.ems.repository;

import com.skilldezire.ems.model.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Payroll} records.
 */
@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    /**
     * Retrieves all payroll entries for an employee.
     *
     * @param employeeId employee identifier
     * @return list of payroll entries
     */
    List<Payroll> findByEmployeeId(Long employeeId);

    /**
     * Retrieves all payroll entries for a given year and month.
     *
     * @param payYear  calendar year
     * @param payMonth calendar month (1-12)
     * @return matching payroll records
     */
    List<Payroll> findByPayYearAndPayMonth(Integer payYear, Integer payMonth);

    /**
     * Finds a specific payroll record for an employee in a given pay period.
     *
     * @param employeeId employee identifier
     * @param payYear    calendar year
     * @param payMonth   calendar month (1-12)
     * @return optional matching payroll record
     */
    Optional<Payroll> findByEmployeeIdAndPayYearAndPayMonth(Long employeeId, Integer payYear, Integer payMonth);
}
