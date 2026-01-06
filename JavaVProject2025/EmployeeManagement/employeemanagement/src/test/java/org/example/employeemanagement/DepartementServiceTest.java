package org.example.employeemanagement;

import java.util.Arrays;
import java.util.List;

import org.example.employeemanagement.DAO.IDepartementDAO;
import org.example.employeemanagement.DTO.DepartementDTO;
import org.example.employeemanagement.entity.Departement;
import org.example.employeemanagement.service.imp.DepartementService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class DepartementServiceTest {

    @Mock
    private IDepartementDAO departementDAO;

    @InjectMocks
    private DepartementService departementService;

    private Departement departement;
    private DepartementDTO departementDTO;

    @BeforeEach
    void setUp() {
        departement = Departement.builder()
                .id(1L)
                .nom("Informatique")
                .description("Departement IT")
                .build();

        departementDTO = DepartementDTO.builder()
                .id(1L)
                .nom("Informatique")
                .description("Departement IT")
                .build();
    }

    @Test
    void testCreateDepartement() {
        when(departementDAO.save(any(Departement.class))).thenReturn(departement);

        DepartementDTO created = departementService.createDepartement(departementDTO);

        assertNotNull(created);
        assertEquals(departement.getId(), created.getId());
        assertEquals("Informatique", created.getNom());

        verify(departementDAO, times(1)).save(any(Departement.class));
    }

    @Test
    void testGetDepartementById() {
        when(departementDAO.findById(1L)).thenReturn(departement);

        DepartementDTO found = departementService.getDepartementById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
        assertEquals("Informatique", found.getNom());

        verify(departementDAO, times(1)).findById(1L);
    }

    @Test
    void testGetAllDepartements() {
        when(departementDAO.findAll()).thenReturn(Arrays.asList(departement));

        List<DepartementDTO> list = departementService.getAllDepartements();

        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals("Informatique", list.get(0).getNom());

        verify(departementDAO, times(1)).findAll();
    }

    @Test
    void testUpdateDepartement() {
        when(departementDAO.findById(1L)).thenReturn(departement);
        when(departementDAO.save(any(Departement.class))).thenReturn(departement);

        DepartementDTO updateDTO = DepartementDTO.builder()
                .nom("Ressources Humaines")
                .description("Departement RH et gestion du personnel")
                .build();

        DepartementDTO updated = departementService.updateDepartement(1L, updateDTO);

        assertNotNull(updated);
        assertEquals("Ressources Humaines", updated.getNom());
        assertEquals("Departement RH et gestion du personnel", updated.getDescription());

        verify(departementDAO, times(1)).findById(1L);
        verify(departementDAO, times(1)).save(any(Departement.class));
    }

    @Test
    void testDeleteDepartement() {
        when(departementDAO.findById(1L)).thenReturn(departement);
        doNothing().when(departementDAO).delete(departement);

        departementService.deleteDepartement(1L);

        verify(departementDAO, times(1)).findById(1L);
        verify(departementDAO, times(1)).delete(departement);
    }
} 
    
