package com.example.ServiceLayerTesting;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EmployeeServiceImpl implements EmployeeService{

    @Autowired
    EmployeeRepository employeeRepository;

    @Override
    public Employee createEmployee(Employee employee) {
        if(employee.getName()==null || employee.getName().trim().isBlank()){
            throw new IllegalArgumentException("Employee name cannot be null or empty");
        }
        else if(employee.getSalary()<=0){
            throw new IllegalArgumentException("Employee salary must be greater than zero");
        }
        return employeeRepository.save(employee);
    }

    @Override
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Employee not found with id: "+id));
    }

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee updateEmployee(Long id, Employee updatedEmployee) {
        Employee existingEmployee=employeeRepository.findById(id)
                .orElseThrow(()-> new NoSuchElementException("Employee not found with id: "+id));

        if (updatedEmployee.getName() == null || updatedEmployee.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee name cannot be null or empty");
        }
        if (updatedEmployee.getSalary() <= 0) {
            throw new IllegalArgumentException("Salary must be greater than zero");
        }

        existingEmployee.setName(updatedEmployee.getName());
        existingEmployee.setSalary(updatedEmployee.getSalary());
        existingEmployee.setDepartment(updatedEmployee.getDepartment());
        return employeeRepository.save(existingEmployee);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee existingEmployee=employeeRepository.findById(id)
                .orElseThrow(()-> new NoSuchElementException("Employee not found with id: "+id));

        employeeRepository.delete(existingEmployee);
    }
}
