package com.skilldezire.ems.service;

import com.skilldezire.ems.exception.ResourceNotFoundException;
import com.skilldezire.ems.model.Employee;
import com.skilldezire.ems.model.Payroll;
import com.skilldezire.ems.repository.EmployeeRepository;
import com.skilldezire.ems.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Business service for calculating, recording, and querying employee payrolls.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;

    /**
     * Processes a monthly payroll record for an employee and computes net pay.
     *
     * @param employeeId     target employee identifier
     * @param payrollRequest payroll inputs (month, year, allowances, deductions, optional basic pay)
     * @return persisted {@link Payroll} record
     */
    public Payroll processPayroll(Long employeeId, Payroll payrollRequest) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));

        payrollRepository.findByEmployeeIdAndPayYearAndPayMonth(
                        employeeId, payrollRequest.getPayYear(), payrollRequest.getPayMonth())
                .ifPresent(existing -> {
                    throw new IllegalStateException(String.format(
                            "Payroll already processed for employee %d for %d-%02d",
                            employeeId, payrollRequest.getPayYear(), payrollRequest.getPayMonth()));
                });

        BigDecimal basicPay = payrollRequest.getBasicPay() != null
                ? payrollRequest.getBasicPay()
                : employee.getBaseSalary();
        BigDecimal allowances = payrollRequest.getAllowances() != null
                ? payrollRequest.getAllowances()
                : BigDecimal.ZERO;
        BigDecimal deductions = payrollRequest.getDeductions() != null
                ? payrollRequest.getDeductions()
                : BigDecimal.ZERO;

        BigDecimal netPay = basicPay.add(allowances).subtract(deductions);
        if (netPay.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Net pay cannot be negative");
        }

        Payroll payroll = Payroll.builder()
                .employee(employee)
                .payMonth(payrollRequest.getPayMonth())
                .payYear(payrollRequest.getPayYear())
                .basicPay(basicPay)
                .allowances(allowances)
                .deductions(deductions)
                .netPay(netPay)
                .paymentDate(payrollRequest.getPaymentDate() != null
                        ? payrollRequest.getPaymentDate()
                        : LocalDate.now())
                .status(payrollRequest.getStatus() != null && !payrollRequest.getStatus().isBlank()
                        ? payrollRequest.getStatus()
                        : "PROCESSED")
                .build();

        return payrollRepository.save(payroll);
    }

    /**
     * Retrieves all payroll records.
     *
     * @return list of payroll entries
     */
    @Transactional(readOnly = true)
    public List<Payroll> getAllPayrolls() {
        return payrollRepository.findAll();
    }

    /**
     * Retrieves a payroll record by ID.
     *
     * @param id payroll identifier
     * @return matching {@link Payroll}
     */
    @Transactional(readOnly = true)
    public Payroll getPayrollById(Long id) {
        return findPayrollOrThrow(id);
    }

    /**
     * Retrieves payroll history for a specific employee.
     *
     * @param employeeId employee identifier
     * @return employee's payroll records
     */
    @Transactional(readOnly = true)
    public List<Payroll> getPayrollsByEmployee(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee", "id", employeeId);
        }
        return payrollRepository.findByEmployeeId(employeeId);
    }

    /**
     * Retrieves all payroll records for a given year and month.
     *
     * @param year  calendar year
     * @param month calendar month (1-12)
     * @return matching payroll records
     */
    @Transactional(readOnly = true)
    public List<Payroll> getPayrollsByPeriod(Integer year, Integer month) {
        return payrollRepository.findByPayYearAndPayMonth(year, month);
    }

    /**
     * Updates the processing status of an existing payroll record.
     *
     * @param id     payroll identifier
     * @param status new status value (e.g., PAID, CANCELLED)
     * @return updated {@link Payroll}
     */
    public Payroll updatePayrollStatus(Long id, String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Payroll status must not be blank");
        }
        Payroll payroll = findPayrollOrThrow(id);
        payroll.setStatus(status.trim().toUpperCase());
        return payrollRepository.save(payroll);
    }

    /**
     * Deletes a payroll record by ID.
     *
     * @param id payroll identifier
     */
    public void deletePayroll(Long id) {
        Payroll payroll = findPayrollOrThrow(id);
        payrollRepository.delete(payroll);
    }

    private Payroll findPayrollOrThrow(Long id) {
        return payrollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll", "id", id));
    }
}
