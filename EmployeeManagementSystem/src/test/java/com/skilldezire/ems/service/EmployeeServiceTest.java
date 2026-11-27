package com.skilldezire.ems.service;

import com.skilldezire.ems.exception.ResourceNotFoundException;
import com.skilldezire.ems.model.Department;
import com.skilldezire.ems.model.Employee;
import com.skilldezire.ems.repository.DepartmentRepository;
import com.skilldezire.ems.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link EmployeeService} using JUnit 5 and Mockito.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Department engineeringDept;
    private Employee sampleEmployee;

    @BeforeEach
    void setUp() {
        engineeringDept = Department.builder()
                .id(1L)
                .name("Engineering")
                .code("ENG")
                .description("Software Engineering Department")
                .build();

        sampleEmployee = Employee.builder()
                .id(10L)
                .employeeCode("EMP-1001")
                .firstName("Aarav")
                .lastName("Sharma")
                .email("aarav.sharma@skilldezire.com")
                .phone("+91-9876543210")
                .designation("Backend Engineer")
                .baseSalary(new BigDecimal("85000.00"))
                .hireDate(LocalDate.of(2024, 3, 15))
                .active(true)
                .department(engineeringDept)
                .build();
    }

    @Test
    @DisplayName("createEmployee persists employee with assigned department")
    void createEmployee_WithValidDepartment_SavesEmployee() {
        when(employeeRepository.existsByEmail(sampleEmployee.getEmail())).thenReturn(false);
        when(employeeRepository.existsByEmployeeCode(sampleEmployee.getEmployeeCode())).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(engineeringDept));
        when(employeeRepository.save(any(Employee.class))).thenReturn(sampleEmployee);

        Employee saved = employeeService.createEmployee(sampleEmployee, 1L);

        assertNotNull(saved);
        assertEquals("EMP-1001", saved.getEmployeeCode());
        assertEquals("Engineering", saved.getDepartment().getName());
        verify(employeeRepository).save(sampleEmployee);
    }

    @Test
    @DisplayName("createEmployee throws IllegalArgumentException when email already exists")
    void createEmployee_DuplicateEmail_ThrowsException() {
        when(employeeRepository.existsByEmail(sampleEmployee.getEmail())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.createEmployee(sampleEmployee, 1L)
        );

        assertTrue(ex.getMessage().contains("email"));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("getEmployeeById returns employee when found")
    void getEmployeeById_ExistingId_ReturnsEmployee() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));

        Employee found = employeeService.getEmployeeById(10L);

        assertEquals(10L, found.getId());
        assertEquals("Aarav", found.getFirstName());
    }

    @Test
    @DisplayName("getEmployeeById throws ResourceNotFoundException when absent")
    void getEmployeeById_MissingId_ThrowsResourceNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    @Test
    @DisplayName("getAllEmployees delegates to repository and returns list")
    void getAllEmployees_ReturnsEmployeeList() {
        when(employeeRepository.findAll()).thenReturn(List.of(sampleEmployee));

        List<Employee> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        assertEquals("aarav.sharma@skilldezire.com", result.get(0).getEmail());
    }

    @Test
    @DisplayName("updateEmployee modifies fields and persists updated entity")
    void updateEmployee_ValidInput_UpdatesFields() {
        Employee updates = Employee.builder()
                .employeeCode("EMP-1001")
                .firstName("Aarav")
                .lastName("Verma")
                .email("aarav.sharma@skilldezire.com")
                .phone("+91-9999999999")
                .designation("Senior Backend Engineer")
                .baseSalary(new BigDecimal("105000.00"))
                .hireDate(LocalDate.of(2024, 3, 15))
                .active(true)
                .build();

        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(engineeringDept));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        Employee result = employeeService.updateEmployee(10L, updates, 1L);

        assertEquals("Verma", result.getLastName());
        assertEquals("Senior Backend Engineer", result.getDesignation());
        assertEquals(new BigDecimal("105000.00"), result.getBaseSalary());
    }

    @Test
    @DisplayName("deactivateEmployee sets active flag to false")
    void deactivateEmployee_MarksInactive() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        Employee deactivated = employeeService.deactivateEmployee(10L);

        assertFalse(deactivated.isActive());
        verify(employeeRepository).save(sampleEmployee);
    }

    @Test
    @DisplayName("deleteEmployee removes existing employee")
    void deleteEmployee_ExistingId_DeletesRecord() {
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(sampleEmployee));

        employeeService.deleteEmployee(10L);

        verify(employeeRepository).delete(sampleEmployee);
    }
}
