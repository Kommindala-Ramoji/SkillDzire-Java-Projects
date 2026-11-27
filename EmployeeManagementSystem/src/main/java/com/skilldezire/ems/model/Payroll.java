package com.skilldezire.ems.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a monthly salary disbursement record associated with an employee.
 */
@Entity
@Table(name = "payrolls")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @NotNull(message = "Pay month is required")
    @Min(value = 1, message = "Pay month must be between 1 and 12")
    @Max(value = 12, message = "Pay month must be between 1 and 12")
    @Column(name = "pay_month", nullable = false)
    private Integer payMonth;

    @NotNull(message = "Pay year is required")
    @Min(value = 2000, message = "Pay year must be 2000 or later")
    @Column(name = "pay_year", nullable = false)
    private Integer payYear;

    @NotNull(message = "Basic pay is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Basic pay must be non-negative")
    @Column(name = "basic_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal basicPay;

    @NotNull(message = "Allowances are required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Allowances must be non-negative")
    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal allowances = BigDecimal.ZERO;

    @NotNull(message = "Deductions are required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Deductions must be non-negative")
    @Builder.Default
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal deductions = BigDecimal.ZERO;

    @Column(name = "net_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal netPay;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Builder.Default
    @Column(nullable = false, length = 30)
    private String status = "PROCESSED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Ensures net pay and creation timestamp are populated prior to database insert.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.allowances == null) {
            this.allowances = BigDecimal.ZERO;
        }
        if (this.deductions == null) {
            this.deductions = BigDecimal.ZERO;
        }
        if (this.netPay == null && this.basicPay != null) {
            this.netPay = this.basicPay.add(this.allowances).subtract(this.deductions);
        }
    }
}
