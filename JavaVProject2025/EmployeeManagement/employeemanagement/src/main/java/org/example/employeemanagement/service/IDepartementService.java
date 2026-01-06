package org.example.employeemanagement.service;

import java.util.List;

import org.example.employeemanagement.DTO.DepartementDTO;

public interface IDepartementService {

    DepartementDTO createDepartement(DepartementDTO dto);

    DepartementDTO getDepartementById(Long id);

    DepartementDTO updateDepartement(Long id, DepartementDTO dto);

    List<DepartementDTO> getAllDepartements();

    void deleteDepartement(Long id);
}
