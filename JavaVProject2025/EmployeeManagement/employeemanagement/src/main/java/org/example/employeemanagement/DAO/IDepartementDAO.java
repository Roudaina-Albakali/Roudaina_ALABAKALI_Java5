package org.example.employeemanagement.DAO;

import java.util.List;

import org.example.employeemanagement.entity.Departement;

public interface IDepartementDAO {
    Departement findById(Long id);
    Departement save(Departement departement);
    List<Departement> findAll();
    void delete(Departement departement);
}
