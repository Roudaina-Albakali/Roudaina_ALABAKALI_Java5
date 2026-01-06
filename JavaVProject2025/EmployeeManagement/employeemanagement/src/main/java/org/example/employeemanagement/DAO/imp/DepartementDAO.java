package org.example.employeemanagement.DAO.imp;

import java.util.List;

import org.example.employeemanagement.DAO.IDepartementDAO;
import org.example.employeemanagement.entity.Departement;
import org.example.employeemanagement.repository.DepartementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DepartementDAO implements IDepartementDAO {

    private final DepartementRepository departementRepository;

    @Autowired
    public DepartementDAO(DepartementRepository departementRepository) {
        this.departementRepository = departementRepository;
    }

    @Override
    public Departement findById(Long id) {
        return departementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Departement with id " + id + " not found"));
    }

    @Override
    public Departement save(Departement departement) {//enregister/ 
        return departementRepository.save(departement);
    }

    @Override
    public List<Departement> findAll() {
        return departementRepository.findAll();
    }

    @Override
    public void delete(Departement departement) {
        departementRepository.delete(departement);
    }
}
