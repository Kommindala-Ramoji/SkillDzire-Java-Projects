package com.skilldezire.ems.service;

import com.skilldezire.ems.exception.ResourceNotFoundException;
import com.skilldezire.ems.model.Department;
import com.skilldezire.ems.model.Employee;
import com.skilldezire.ems.repository.DepartmentRepository;
import com.skilldezire.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business service for managing employee profiles and department assignments.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    /**
     * Creates a new employee record, optionally associating it with an existing department.
     *
     * @param employee     employee payload to persist
     * @param departmentId optional department identifier
     * @return saved {@link Employee} entity
     */
    public Employee createEmployee(Employee employee, Long departmentId) {
        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new IllegalArgumentException("Employee already exists with email: " + employee.getEmail());
        }
        if (employeeRepository.existsByEmployeeCode(employee.getEmployeeCode())) {
            throw new IllegalArgumentException("Employee already exists with code: " + employee.getEmployeeCode());
        }

        if (departmentId != null) {
            Department department = findDepartmentOrThrow(departmentId);
            employee.setDepartment(department);
        }

        return employeeRepository.save(employee);
    }

    /**
     * Retrieves all employee records.
     *
     * @return list of all employees
     */
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    /**
     * Retrieves all currently active employees.
     *
     * @return list of active employees
     */
    @Transactional(readOnly = true)
    public List<Employee> getActiveEmployees() {
        return employeeRepository.findByActiveTrue();
    }

    /**
     * Retrieves an employee by primary key.
     *
     * @param id employee identifier
     * @return matching {@link Employee}
     */
    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {
        return findEmployeeOrThrow(id);
    }

    /**
     * Lists all employees belonging to a given department.
     *
     * @param departmentId department identifier
     * @return list of employees in the department
     */
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByDepartment(Long departmentId) {
        findDepartmentOrThrow(departmentId);
        return employeeRepository.findByDepartmentId(departmentId);
    }

    /**
     * Updates an existing employee's details and optional department assignment.
     *
     * @param id              target employee identifier
     * @param updatedEmployee updated field values
     * @param departmentId    optional new department identifier
     * @return updated {@link Employee} entity
     */
    public Employee updateEmployee(Long id, Employee updatedEmployee, Long departmentId) {
        Employee existing = findEmployeeOrThrow(id);

        if (!existing.getEmail().equalsIgnoreCase(updatedEmployee.getEmail())
                && employeeRepository.existsByEmail(updatedEmployee.getEmail())) {
            throw new IllegalArgumentException("Email is already assigned to another employee: " + updatedEmployee.getEmail());
        }
        if (!existing.getEmployeeCode().equalsIgnoreCase(updatedEmployee.getEmployeeCode())
                && employeeRepository.existsByEmployeeCode(updatedEmployee.getEmployeeCode())) {
            throw new IllegalArgumentException("Employee code is already in use: " + updatedEmployee.getEmployeeCode());
        }

        existing.setEmployeeCode(updatedEmployee.getEmployeeCode());
        existing.setFirstName(updatedEmployee.getFirstName());
        existing.setLastName(updatedEmployee.getLastName());
        existing.setEmail(updatedEmployee.getEmail());
        existing.setPhone(updatedEmployee.getPhone());
        existing.setDesignation(updatedEmployee.getDesignation());
        existing.setBaseSalary(updatedEmployee.getBaseSalary());
        existing.setHireDate(updatedEmployee.getHireDate());
        existing.setActive(updatedEmployee.isActive());

        if (departmentId != null) {
            existing.setDepartment(findDepartmentOrThrow(departmentId));
        }

        return employeeRepository.save(existing);
    }

    /**
     * Marks an employee as inactive without deleting historical records.
     *
     * @param id employee identifier
     * @return deactivated {@link Employee}
     */
    public Employee deactivateEmployee(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        employee.setActive(false);
        return employeeRepository.save(employee);
    }

    /**
     * Permanently deletes an employee record by ID.
     *
     * @param id employee identifier
     */
    public void deleteEmployee(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        employeeRepository.delete(employee);
    }

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
    }

    private Department findDepartmentOrThrow(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId));
    }
}
