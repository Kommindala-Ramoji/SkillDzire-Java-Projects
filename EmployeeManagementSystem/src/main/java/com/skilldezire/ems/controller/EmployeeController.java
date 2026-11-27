package com.skilldezire.ems.controller;

import com.skilldezire.ems.model.Employee;
import com.skilldezire.ems.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller providing CRUD and status-management endpoints for employees.
 */
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee directory and lifecycle management APIs")
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * Creates a new employee profile.
     *
     * @param employee     validated employee payload
     * @param departmentId optional department identifier
     * @return HTTP 201 with the created employee
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Create employee", description = "Creates a new employee record (ADMIN or HR only)")
    public ResponseEntity<Employee> createEmployee(
            @Valid @RequestBody Employee employee,
            @RequestParam(required = false) Long departmentId) {
        Employee created = employeeService.createEmployee(employee, departmentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Retrieves all employees.
     *
     * @return HTTP 200 with list of employees
     */
    @GetMapping
    @Operation(summary = "List all employees", description = "Returns all employees in the organization")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    /**
     * Retrieves all active employees.
     *
     * @return HTTP 200 with list of active employees
     */
    @GetMapping("/active")
    @Operation(summary = "List active employees", description = "Returns only active employee records")
    public ResponseEntity<List<Employee>> getActiveEmployees() {
        return ResponseEntity.ok(employeeService.getActiveEmployees());
    }

    /**
     * Retrieves an employee by ID.
     *
     * @param id employee identifier
     * @return HTTP 200 with matching employee
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID", description = "Fetches a single employee profile by ID")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    /**
     * Lists employees assigned to a specific department.
     *
     * @param departmentId department identifier
     * @return HTTP 200 with employees in that department
     */
    @GetMapping("/department/{departmentId}")
    @Operation(summary = "List employees by department", description = "Returns employees belonging to a department")
    public ResponseEntity<List<Employee>> getEmployeesByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(employeeService.getEmployeesByDepartment(departmentId));
    }

    /**
     * Updates an existing employee profile.
     *
     * @param id           target employee identifier
     * @param employee     validated updated employee data
     * @param departmentId optional new department identifier
     * @return HTTP 200 with updated employee
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Update employee", description = "Updates an existing employee record (ADMIN or HR only)")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody Employee employee,
            @RequestParam(required = false) Long departmentId) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, employee, departmentId));
    }

    /**
     * Soft-deactivates an employee without removing historical records.
     *
     * @param id employee identifier
     * @return HTTP 200 with deactivated employee
     */
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Deactivate employee", description = "Marks an employee as inactive (ADMIN or HR only)")
    public ResponseEntity<Employee> deactivateEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.deactivateEmployee(id));
    }

    /**
     * Permanently deletes an employee record.
     *
     * @param id employee identifier
     * @return HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete employee", description = "Permanently deletes an employee record (ADMIN only)")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
