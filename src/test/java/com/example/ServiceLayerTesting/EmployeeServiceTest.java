package com.example.ServiceLayerTesting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    EmployeeRepository employeeRepository;

    @InjectMocks
    EmployeeServiceImpl employeeService;

    @Test
    void createEmployee_validInput_success(){
        Employee input=new Employee("Vamsi",1000,"Sales");
        Employee saved=new Employee(1L,"Vamsi",1000,"Sales");

        when(employeeRepository.save(input)).thenReturn(saved);

        Employee result=employeeService.createEmployee(input);

        verify(employeeRepository).save(input);
        assertEquals("Vamsi",result.getName());
        assertEquals(1000,result.getSalary());
        assertEquals(1L,result.getId());
        assertEquals("Sales",result.getDepartment());
    }

    @Test
    void createEmployee_nullName_throwsException(){
        Employee input=new Employee(null,1000,"Sales");

        assertThrows(IllegalArgumentException.class,
                ()->employeeService.createEmployee(input));
    }

    @Test
    void getEmployeeById_validId_success(){
        Employee input=new Employee(1L,"Vamsi",2000,"IT");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(input));

        Employee result=employeeService.getEmployeeById(1L);
        verify(employeeRepository).findById(1L);
        assertEquals("Vamsi",result.getName());
        assertEquals(2000,result.getSalary());
        assertEquals(1L,result.getId());
        assertEquals("IT",result.getDepartment());
    }

    @Test
    void getEmployeeById_invalidId_throwsException(){
        Long invalidId = 99L;

        when(employeeRepository.findById(invalidId)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () ->employeeService.getEmployeeById(invalidId));

    }

    @Test
    void updateEmployee_validId_success() {
        // Arrange
        Long id = 1L;
        Employee existing = new Employee(id, "Alice",  50000,"HR");
        Employee updated = new Employee("Bob", 60000, "IT"); // no ID needed for input

        when(employeeRepository.findById(id)).thenReturn(Optional.of(existing));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Employee result = employeeService.updateEmployee(id, updated);

        // Assert
        verify(employeeRepository).findById(id);
        verify(employeeRepository).save(existing);

        assertEquals("Bob", result.getName());
        assertEquals("IT", result.getDepartment());
        assertEquals(60000, result.getSalary());
        assertEquals(id, result.getId()); // ID should remain unchanged

    }

    @Test
    void updateEmployee_invalidId_throwsException() {
        Long invalidId=99L;
        Employee updated=new Employee("Bob",60000,"IT");

        when(employeeRepository.findById(invalidId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                ()->employeeService.updateEmployee(invalidId,updated));
    }

    @Test
    void deleteEmployee_validId_success() {
        Long id=1L;
        Employee existing=new Employee(id,"Alice",50000,"HR");

        when(employeeRepository.findById(id)).thenReturn(Optional.of(existing));

        employeeService.deleteEmployee(id);

        verify(employeeRepository).findById(id);
        verify(employeeRepository).delete(existing);

    }

    @Test
    void deleteEmployee_invalidId_throwsException() {
        Long invalidId=99L;

        when(employeeRepository.findById(invalidId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                ()->employeeService.deleteEmployee(invalidId));
    }

    @Test
    void createEmployee_invalidSalary_throwsException() {
        Employee input = new Employee("Vamsi", 0, "Sales");
        assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(input));
    }
}
