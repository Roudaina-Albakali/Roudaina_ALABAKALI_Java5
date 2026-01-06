package org.example.employeemanagement.DAO;

import java.util.List;

import org.example.employeemanagement.entity.Employe;

public interface IEmployeDAO {
    Employe findById(Long id);
    Employe save(Employe employe);
    List<Employe> findAll();
    void delete(Employe employe);
    List<Employe> findByDepartementId(Long departementId);
}
