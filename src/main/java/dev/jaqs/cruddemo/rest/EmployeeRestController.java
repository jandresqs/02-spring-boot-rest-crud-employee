package dev.jaqs.cruddemo.rest;

import dev.jaqs.cruddemo.entity.Employee;
import dev.jaqs.cruddemo.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeRestController {

    private EmployeeService employeeService;

    private JsonMapper jsonMapper;

    @Autowired
    public EmployeeRestController(EmployeeService employeeService, JsonMapper jsonMapper) {
        this.employeeService = employeeService;
        this.jsonMapper = jsonMapper;
    }

    // exppose "/employees" and return a list of employees
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.findAll());
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<Employee> getEmployee(@PathVariable("employeeId") Integer employeeId) {

        Employee employee = employeeService.findById(employeeId);

        if (employee == null) {
            throw new RuntimeException("Employee with id " + employeeId + " not found");
        }

        return ResponseEntity.ok(employee);

    }

    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        // just in case they pass an id JSON ... set id to 0
        employee.setId(0);
        return ResponseEntity.ok(employeeService.save(employee));
    }

    @PutMapping
    public ResponseEntity<Employee> updateEmployee(@RequestBody Employee employee) {
        return ResponseEntity.ok(employeeService.save(employee));
    }

    @PatchMapping("/{employeeId}")
    public ResponseEntity<Employee> updateEmployeeId(@PathVariable Integer employeeId,
                                                     @RequestBody Map<String, Object> patchPayload) {

        Employee employee = employeeService.findById(employeeId);

        // throw exception if null
        if (employee == null) {
            throw new RuntimeException("Employee with id " + employeeId + " not found");
        }

        // throw exception if request body contains "id" key
        if (patchPayload.containsKey("id")) {
            throw new RuntimeException("Employee id not allowed in request body - " + employeeId);
        }

        Employee patchedEmployee = jsonMapper.updateValue(employee, patchPayload);

        Employee dbEmployee = employeeService.save(patchedEmployee);

        return new ResponseEntity<Employee>(dbEmployee,  HttpStatus.OK);
    }

    @DeleteMapping("/{employeeId}")
    public ResponseEntity<HttpStatus> deleteEmployee(@PathVariable Integer employeeId) {

        Employee employee = employeeService.findById(employeeId);
        if (employee == null) {
            throw new RuntimeException("Employee with id " + employeeId + " not found");
        }
        employeeService.delete(employee);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
