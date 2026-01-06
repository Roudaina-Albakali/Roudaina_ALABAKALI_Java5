package org.example.employeemanagement.service;

import java.util.List;

import org.example.employeemanagement.DTO.EmployeDTO;

public interface IEmployeService {

    EmployeDTO createEmploye(EmployeDTO dto);

    EmployeDTO getEmployeById(Long id);

    EmployeDTO updateEmploye(Long id, EmployeDTO dto);

    List<EmployeDTO> getAllEmployes();

    void deleteEmployeById(Long id);

    List<EmployeDTO> getEmployesByDepartement(Long departementId);

}
