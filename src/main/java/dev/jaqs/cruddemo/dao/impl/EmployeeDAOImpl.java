package dev.jaqs.cruddemo.dao.impl;

import dev.jaqs.cruddemo.dao.EmployeeDAO;
import dev.jaqs.cruddemo.entity.Employee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EmployeeDAOImpl implements EmployeeDAO {

    // define field for entityManager
    EntityManager entityManager;

    // set up constructor injection

    @Autowired
    public EmployeeDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Employee> findAll() {
        // create a query
        TypedQuery<Employee> query = entityManager.createQuery("SELECT e FROM Employee e", Employee.class);
        // execute a query and get result list
        List<Employee> employees = query.getResultList();
        // return the employees
        return employees;
    }

    @Override
    public Employee findById(int id) {

        // get the employee
        Employee employee = entityManager.find(Employee.class, id);

        // return the employee
        return employee;
    }

    // this method saves or updates
    // if id == 0 saves else updates
    @Override
    public Employee save(Employee employee) {
        // save employee
        Employee dbEmployee = entityManager.merge(employee);
        // return employee
        return dbEmployee;
    }

    @Override
    public void delete(Employee employee) {
        // find the employee
        Employee dbEmployee = entityManager.find(Employee.class, employee.getId());
        // delete employee
        if (dbEmployee != null) {
            entityManager.remove(employee);
        } else {
            System.out.println("Employee with id " + employee.getId() + " not found");
        }
    }
}
