package org.example.employeemanagement.controller;

import java.util.List;

import org.example.employeemanagement.DTO.DepartementDTO;
import org.example.employeemanagement.DTO.EmployeDTO;
import org.example.employeemanagement.service.imp.DepartementService;
import org.example.employeemanagement.service.imp.EmployeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/departements")// tous les routes  doit commancer par http://
public class DepartementController {

    private final DepartementService departementService;
    private final EmployeService employeService; 

    public DepartementController(DepartementService departementService, EmployeService employeService) {
        this.departementService = departementService;
        this.employeService = employeService;

    }

    // CREATE
    @PostMapping
    public ResponseEntity<DepartementDTO> createDepartement(@RequestBody DepartementDTO dto) {
        DepartementDTO created = departementService.createDepartement(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<DepartementDTO>> getAllDepartements() {
        List<DepartementDTO> departements = departementService.getAllDepartements();
        return new ResponseEntity<>(departements, HttpStatus.OK);
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<DepartementDTO> getDepartementById(@PathVariable Long id) {
        DepartementDTO departement = departementService.getDepartementById(id);
        return new ResponseEntity<>(departement, HttpStatus.OK);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<DepartementDTO> updateDepartement(
            @PathVariable Long id,
            @RequestBody DepartementDTO dto
    ) {
        DepartementDTO updated = departementService.updateDepartement(id, dto);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartement(@PathVariable Long id) {
        departementService.deleteDepartement(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    @GetMapping("/{id}/employes")  
    public ResponseEntity<List<EmployeDTO>> getEmployesByDepartement(@PathVariable Long id) {
        List<EmployeDTO> employes = employeService.getEmployesByDepartement(id);
        return new ResponseEntity<>(employes, HttpStatus.OK);
    }
}
