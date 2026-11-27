package com.skilldezire.ems.controller;

import com.skilldezire.ems.model.Payroll;
import com.skilldezire.ems.service.PayrollService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing payroll generation and query endpoints.
 */
@RestController
@RequestMapping("/api/payrolls")
@RequiredArgsConstructor
@Tag(name = "Payroll", description = "Monthly payroll processing and salary history APIs")
public class PayrollController {

    private final PayrollService payrollService;

    /**
     * Generates and persists a monthly payroll record for an employee.
     *
     * @param employeeId target employee identifier
     * @param payroll    validated payroll payload
     * @return HTTP 201 with created payroll record
     */
    @PostMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Process payroll", description = "Creates a monthly payroll entry for an employee (ADMIN or HR only)")
    public ResponseEntity<Payroll> processPayroll(
            @PathVariable Long employeeId,
            @Valid @RequestBody Payroll payroll) {
        Payroll created = payrollService.processPayroll(employeeId, payroll);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Lists all payroll records across the organization.
     *
     * @return HTTP 200 with all payroll records
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "List all payrolls", description = "Returns all payroll entries (ADMIN or HR only)")
    public ResponseEntity<List<Payroll>> getAllPayrolls() {
        return ResponseEntity.ok(payrollService.getAllPayrolls());
    }

    /**
     * Retrieves a single payroll record by ID.
     *
     * @param id payroll identifier
     * @return HTTP 200 with matching payroll
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get payroll by ID", description = "Fetches a single payroll record")
    public ResponseEntity<Payroll> getPayrollById(@PathVariable Long id) {
        return ResponseEntity.ok(payrollService.getPayrollById(id));
    }

    /**
     * Retrieves all payroll records for a given employee.
     *
     * @param employeeId employee identifier
     * @return HTTP 200 with the employee's payroll history
     */
    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get payrolls by employee", description = "Returns payroll history for a specific employee")
    public ResponseEntity<List<Payroll>> getPayrollsByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(payrollService.getPayrollsByEmployee(employeeId));
    }

    /**
     * Retrieves payroll records for a specific calendar year and month.
     *
     * @param year  pay year
     * @param month pay month (1-12)
     * @return HTTP 200 with matching payroll records
     */
    @GetMapping("/period")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Get payrolls by period", description = "Returns payroll records for a specific year and month (ADMIN or HR only)")
    public ResponseEntity<List<Payroll>> getPayrollsByPeriod(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        return ResponseEntity.ok(payrollService.getPayrollsByPeriod(year, month));
    }

    /**
     * Updates the status of a payroll record (e.g., PAID).
     *
     * @param id     payroll identifier
     * @param status updated status label
     * @return HTTP 200 with updated payroll record
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @Operation(summary = "Update payroll status", description = "Updates payroll disbursement status (ADMIN or HR only)")
    public ResponseEntity<Payroll> updatePayrollStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(payrollService.updatePayrollStatus(id, status));
    }

    /**
     * Deletes a payroll record by ID.
     *
     * @param id payroll identifier
     * @return HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete payroll", description = "Deletes a payroll entry (ADMIN only)")
    public ResponseEntity<Void> deletePayroll(@PathVariable Long id) {
        payrollService.deletePayroll(id);
        return ResponseEntity.noContent().build();
    }
}
