package org.example.employeemanagement;

import java.util.List;

import org.example.employeemanagement.entity.Departement;
import org.example.employeemanagement.repository.DepartementRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
public class DepartementRepositoryTest {

    @Autowired
    private DepartementRepository departementRepository;

    @Test
    void testSaveDepartement() {
        Departement departement = Departement.builder()
                .nom("Informatique")
                .description("Departement It")
                .build();

        Departement saved = departementRepository.save(departement);

        Assertions.assertNotNull(saved.getId());
        Assertions.assertEquals("Informatique", saved.getNom());
    }

    @Test
    void testFindById() {
        Departement departement = departementRepository.save(
                Departement.builder().nom("Ressources Humaines").description("Departement RH").build()
        );

        Departement found = departementRepository.findById(departement.getId()).orElse(null);

        Assertions.assertNotNull(found);
        Assertions.assertEquals("Ressources Humaines", found.getNom());
    }

    @Test
    void testFindAll() {
        departementRepository.save(Departement.builder().nom("A").build());
        departementRepository.save(Departement.builder().nom("B").build());

        List<Departement> list = departementRepository.findAll();

        Assertions.assertEquals(2, list.size());
    }

    @Test
    void testDelete() {
        Departement cat = departementRepository.save(Departement.builder().nom("Delete").build());

        departementRepository.deleteById(cat.getId());

        Assertions.assertTrue(departementRepository.findById(cat.getId()).isEmpty());
    }
}
