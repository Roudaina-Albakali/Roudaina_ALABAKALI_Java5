package org.example.employeemanagement.service.imp;

import java.util.ArrayList;
import java.util.List;

import org.example.employeemanagement.DAO.IEmployeDAO;
import org.example.employeemanagement.DAO.IDepartementDAO;
import org.example.employeemanagement.DTO.EmployeDTO;
import org.example.employeemanagement.entity.Employe;
import org.example.employeemanagement.entity.Departement;
import org.example.employeemanagement.service.IEmployeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional  // Si quelque chose échoue, la BD annule (rollback)
public class EmployeService implements IEmployeService {

    private final IEmployeDAO employeDAO;
    private final IDepartementDAO departementDAO;

    public EmployeService(IEmployeDAO employeDAO, IDepartementDAO departementDAO) {
        this.employeDAO = employeDAO;
        this.departementDAO = departementDAO;
    }

    @Override
    public EmployeDTO createEmploye(EmployeDTO dto) {
        Employe employe = mapToEntity(dto);
        Employe saved = employeDAO.save(employe);
        return mapToDTO(saved);
    }

    @Override 
    public EmployeDTO getEmployeById(Long id) {  // ✏️ CORRIGÉ : "Employe" au lieu de "Employet"
        Employe employe = employeDAO.findById(id);
        return mapToDTO(employe);
    }

    @Override 
    public EmployeDTO updateEmploye(Long id, EmployeDTO dto) {
        Employe existing = employeDAO.findById(id);

        if (dto.getNom() != null) existing.setNom(dto.getNom());
        if (dto.getPrenom() != null) existing.setPrenom(dto.getPrenom());
        if (dto.getEmail() != null) existing.setEmail(dto.getEmail());
        if (dto.getSalaire() != null) existing.setSalaire(dto.getSalaire());

        if (dto.getDepartementId() != null) {
            Departement departement = departementDAO.findById(dto.getDepartementId());
            existing.setDepartement(departement);
        }

        Employe updated = employeDAO.save(existing);  // ✏️ CORRIGÉ : employeDAO minuscule
        return mapToDTO(updated);
    }

    @Override
    public List<EmployeDTO> getAllEmployes() {  
        List<Employe> employes = employeDAO.findAll();  
        List<EmployeDTO> result = new ArrayList<>();

        for (Employe employe : employes) {  
            result.add(mapToDTO(employe)); 
        }

        return result;
    }

    @Override
    public void deleteEmployeById(Long id) {
        Employe employe = employeDAO.findById(id);
        employeDAO.delete(employe);
    }

    @Override
    public List<EmployeDTO> getEmployesByDepartement(Long departementId) {  
        List<Employe> employes = employeDAO.findByDepartementId(departementId); 
        List<EmployeDTO> result = new ArrayList<>();

        for (Employe employe : employes) {
            result.add(mapToDTO(employe));
        }

        return result;
    }

    // Méthode pour transformer ENTITÉ -> DTO
    private EmployeDTO mapToDTO(Employe employe) {
        EmployeDTO dto = new EmployeDTO();

        dto.setId(employe.getId());
        dto.setNom(employe.getNom());
        dto.setPrenom(employe.getPrenom());
        dto.setEmail(employe.getEmail());
        dto.setSalaire(employe.getSalaire());

        if (employe.getDepartement() != null) {
            dto.setDepartementId(employe.getDepartement().getId());
        }

        return dto;
    }

    // Méthode pour transformer DTO -> ENTITÉ
    private Employe mapToEntity(EmployeDTO dto) {
        Employe employe = new Employe();

        employe.setId(dto.getId());
        employe.setNom(dto.getNom());
        employe.setPrenom(dto.getPrenom());
        employe.setEmail(dto.getEmail());
        employe.setSalaire(dto.getSalaire());

        if (dto.getDepartementId() != null) {
            Departement departement = departementDAO.findById(dto.getDepartementId());
            employe.setDepartement(departement);
        }

        return employe;
    }
}