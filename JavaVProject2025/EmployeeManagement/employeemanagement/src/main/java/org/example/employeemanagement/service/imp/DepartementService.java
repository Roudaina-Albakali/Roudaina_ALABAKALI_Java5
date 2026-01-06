package org.example.employeemanagement.service.imp;

import java.util.ArrayList;
import java.util.List;

import org.example.employeemanagement.DAO.IDepartementDAO;
import org.example.employeemanagement.DTO.DepartementDTO;
import org.example.employeemanagement.entity.Departement;
import org.example.employeemanagement.service.IDepartementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DepartementService implements IDepartementService {

    private final IDepartementDAO departementDAO;

    public DepartementService(IDepartementDAO departementDAO) {
        this.departementDAO = departementDAO;
    }

    @Override
    public DepartementDTO createDepartement(DepartementDTO dto) {
        Departement departement = mapToEntity(dto);
        Departement saved = departementDAO.save(departement);
        return mapToDTO(saved);
    }

 
    @Override
    public DepartementDTO getDepartementById(Long id) {
        Departement departement= departementDAO.findById(id);
        return mapToDTO(departement);
    }

    @Override
    public DepartementDTO updateDepartement(Long id, DepartementDTO dto) {
        Departement existing = departementDAO.findById(id);

        if (dto.getNom() != null) existing.setNom(dto.getNom());
        if (dto.getDescription() != null) existing.setDescription(dto.getDescription());

        Departement updated = departementDAO.save(existing);// puis je suavgarde
        return mapToDTO(updated);
    }

    @Override
    public List<DepartementDTO> getAllDepartements() {
        List<Departement> departements = departementDAO.findAll();
        List<DepartementDTO> result = new ArrayList<>();

        for (Departement departement: departements) {
            result.add(mapToDTO(departement));
        }

        return result;
    }

    // DELETE
    @Override
    public void deleteDepartement(Long id) {
        Departement departement= departementDAO.findById(id);
        departementDAO.delete(departement);
    }

    // ------------------- MAPPERS -------------------
   
    private DepartementDTO mapToDTO(Departement departement) {
        DepartementDTO dto = new DepartementDTO();

        dto.setId(departement.getId());
        dto.setNom(departement.getNom());
        dto.setDescription(departement.getDescription());

        return dto;
    }
    
    private Departement mapToEntity(DepartementDTO dto) {
        Departement departement = new Departement();

        departement.setId(dto.getId());
        departement.setNom(dto.getNom());
        departement.setDescription(dto.getDescription());

        return departement;
    }
}
