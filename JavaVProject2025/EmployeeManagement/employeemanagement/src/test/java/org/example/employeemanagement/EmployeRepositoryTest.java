package org.example.employeemanagement;

import java.util.List;

import org.example.employeemanagement.entity.Departement;
import org.example.employeemanagement.entity.Employe;
import org.example.employeemanagement.repository.DepartementRepository;
import org.example.employeemanagement.repository.EmployeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
public class EmployeRepositoryTest {

    @Autowired
    private EmployeRepository employeRepository;

    @Autowired
    private DepartementRepository departementRepository;

    private Employe createEmploye() {
        Departement departement = departementRepository.save(
                Departement.builder()
                        .nom("Informatique")
                        .description("Département IT")
                        .build()
        );

        return Employe.builder()
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@exemple.com")
                .salaire(3500.00)
                .departement(departement)
                .build();
    }

    @Test
    void testSaveEmploye() {
        Employe employe = createEmploye();

        Employe saved = employeRepository.save(employe);

        Assertions.assertNotNull(saved.getId());
        Assertions.assertEquals("Dupont", saved.getNom());
        Assertions.assertEquals("Jean", saved.getPrenom());
        Assertions.assertEquals("jean.dupont@exemple.com", saved.getEmail());
        Assertions.assertEquals(3500.00, saved.getSalaire());
    }

    @Test
    void testFindById() {
        Employe saved = employeRepository.save(createEmploye());

        Employe found = employeRepository.findById(saved.getId()).orElse(null);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(saved.getNom(), found.getNom());
        Assertions.assertEquals(saved.getEmail(), found.getEmail());

    }

    @Test
    void testFindAll() {
        employeRepository.save(createEmploye());
        employeRepository.save(createEmploye());

        List<Employe> list = employeRepository.findAll();

        Assertions.assertEquals(2, list.size());
    }

    @Test
    void testDelete() {
        Employe saved = employeRepository.save(createEmploye());

        employeRepository.deleteById(saved.getId());

        Assertions.assertTrue(employeRepository.findById(saved.getId()).isEmpty());
    }
    @Test
    void testFindByDepartementId() { 
        Departement dept = departementRepository.save(
                Departement.builder()
                        .nom("Ressources Humaines")
                        .description("Département RH")
                        .build()
        );

        Employe e1 = employeRepository.save(
                Employe.builder()
                        .nom("Martin")
                        .prenom("Marie")
                        .email("marie.martin@example.com")
                        .salaire(4000.0)
                        .departement(dept)
                        .build()
        );

        Employe e2 = employeRepository.save(
                Employe.builder()
                        .nom("Bernard")
                        .prenom("Paul")
                        .email("paul.bernard@example.com")
                        .salaire(3800.0)
                        .departement(dept)
                        .build()
        );

        List<Employe> employes = employeRepository.findByDepartementId(dept.getId());

        Assertions.assertEquals(2, employes.size());
        Assertions.assertTrue(employes.stream().anyMatch(e -> e.getNom().equals("Martin")));
        Assertions.assertTrue(employes.stream().anyMatch(e -> e.getNom().equals("Bernard")));
    }

}
