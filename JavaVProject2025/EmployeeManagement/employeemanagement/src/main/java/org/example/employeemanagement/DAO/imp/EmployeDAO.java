package org.example.employeemanagement.DAO.imp;

import java.util.List;

import org.example.employeemanagement.DAO.IEmployeDAO;
import org.example.employeemanagement.entity.Employe;
import org.example.employeemanagement.repository.EmployeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EmployeDAO implements IEmployeDAO {

    private final EmployeRepository employeRepository;

    @Autowired
    public EmployeDAO(EmployeRepository employeRepository) {
        this.employeRepository = employeRepository;
    }


    @Override
    public Employe findById(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employe with id " + id + " not found"));
    }

    @Override
    public Employe save(Employe employe) {
        return employeRepository.save(employe);
    }

    @Override
    public List<Employe> findAll() {
        return employeRepository.findAll();
    }

    @Override
    public void delete(Employe employe) {
        employeRepository.delete(employe);
    }
    @Override
    public List<Employe> findByDepartementId(Long departementId){
        return employeRepository.findByDepartementId(departementId);
    }

}
