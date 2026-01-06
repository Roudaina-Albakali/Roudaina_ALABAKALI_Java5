
package org.example.employeemanagement.controller;

import java.util.List;

import org.example.employeemanagement.DTO.EmployeDTO;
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

@RestController//retourne json
@RequestMapping("/api/products")// l'url de bd 
public class EmployeController {

    private final EmployeService employeService;

    public EmployeController(EmployeService employeService) {
        this.employeService = employeService;
    }


    @PostMapping
    public ResponseEntity<EmployeDTO> createEmploye(@RequestBody EmployeDTO dto) {
        EmployeDTO created = employeService.createEmploye(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EmployeDTO>> getAllProducts() {
        List<EmployeDTO> employes = employeService.getAllEmployes();
        return new ResponseEntity<>(employes, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeDTO> getEmployeById(@PathVariable Long id) {
        EmployeDTO employe = employeService.getEmployeById(id);
        return new ResponseEntity<>(employe, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeDTO> updateEmploye(
            @PathVariable Long id,
            @RequestBody EmployeDTO dto
    ) {
        EmployeDTO updated = employeService.updateEmploye(id, dto);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmploye(@PathVariable Long id) {
        employeService.deleteEmployeById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

   

    @GetMapping("/departement/{departementId}")
    public ResponseEntity<List<EmployeDTO>> getEmployesByDeparteme(@PathVariable Long departementId) {
        List<EmployeDTO> list = employeService.getEmployesByDepartement(departementId);
        return new ResponseEntity<>(list, HttpStatus.OK);
    }
}
