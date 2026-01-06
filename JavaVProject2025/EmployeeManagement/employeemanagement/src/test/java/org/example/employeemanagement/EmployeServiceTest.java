package org.example.employeemanagement;
import java.util.Arrays;  
import java.util.List;     
import org.example.employeemanagement.DAO.IDepartementDAO;
import org.example.employeemanagement.DAO.IEmployeDAO;
import org.example.employeemanagement.DTO.EmployeDTO;
import org.example.employeemanagement.entity.Departement;
import org.example.employeemanagement.entity.Employe;
import org.example.employeemanagement.service.imp.EmployeService;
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
public class EmployeServiceTest {

    @Mock
    private IEmployeDAO employeDAO;

    @Mock
    private IDepartementDAO departementDAO;

    @InjectMocks
    private EmployeService employeService;

    private Departement departement;
    private Employe employe;
    private EmployeDTO employeDTO;

    @BeforeEach
    void setUp() {
        departement = new Departement();
        departement.setId(1L);
        departement.setNom("Informatique");
        departement.setDescription("Departement IT");

        employe = Employe.builder()
                .id(1L)
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@exemple.com")
                .salaire(3500.0)
                .departement(departement)
                .build();

        employeDTO = EmployeDTO.builder()
                .id(1L)
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@exemple.com")
                .salaire(3500.0)
                .departementId(1L)
                .build();
    }

    @Test
    void testCreateEmploye() {
        when(departementDAO.findById(1L)).thenReturn(departement);
        when(employeDAO.save(any(Employe.class))).thenReturn(employe);

        EmployeDTO created = employeService.createEmploye(employeDTO);

        assertNotNull(created);
        assertEquals(employe.getId(), created.getId());
        assertEquals("Dupont", created.getNom());
        assertEquals("Jean", created.getPrenom());
        assertEquals("Jean.Dupont@exemple.com", created.getEmail());



        verify(departementDAO, times(1)).findById(1L);
        verify(employeDAO, times(1)).save(any(Employe.class));
    }

    @Test
    void testGetEmployeById() {
        when(employeDAO.findById(1L)).thenReturn(employe);

        EmployeDTO found = employeService.getEmployeById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
        assertEquals("Dupont", found.getNom());
        assertEquals("Jean.Dupont@exemple.com", found.getEmail());

        verify(employeDAO, times(1)).findById(1L);
    }

    // UPDATE : test update product
    @Test
    void testUpdateEmploye() {
        when(employeDAO.findById(1L)).thenReturn(employe);
        when(departementDAO.findById(1L)).thenReturn(departement);
        when(employeDAO.save(any(Employe.class))).thenReturn(employe);

        EmployeDTO updateDTO = EmployeDTO.builder()
                .nom("pierre")
                .prenom("dupont")
                .email("pierre.dupont")
                .salaire(4000.0)
                .departementId(1L)
                .build();

        EmployeDTO updated = employeService.updateEmploye(1L, updateDTO);

        assertNotNull(updated);
        assertEquals("Dupont", updated.getNom());
        assertEquals("Pierre", updated.getPrenom()); 
        assertEquals("pierre.dupont@example.com", updated.getEmail()); 
        assertEquals(4000.0, updated.getSalaire());

        verify(employeDAO, times(1)).findById(1L);
        verify(employeDAO, times(1)).save(any(Employe.class));
    }

  
    @Test
    void testDeleteEmployeById() {  
        when(employeDAO.findById(1L)).thenReturn(employe);  
        doNothing().when(employeDAO).delete(employe);  

        employeService.deleteEmployeById(1L);  

        verify(employeDAO, times(1)).findById(1L);  
        verify(employeDAO, times(1)).delete(employe);  
    }

    @Test
    void testGetEmployesByDepartement() {  // ➕ NOUVEAU !
        Employe employe2 = Employe.builder()
                .id(2L)
                .nom("Martin")
                .prenom("Marie")
                .email("marie.martin@example.com")
                .salaire(3800.0)
                .departement(departement)
                .build();

        List<Employe> employes = Arrays.asList(employe, employe2);
        
        when(employeDAO.findByDepartementId(1L)).thenReturn(employes);

        List<EmployeDTO> result = employeService.getEmployesByDepartement(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Dupont", result.get(0).getNom());
        assertEquals("Martin", result.get(1).getNom());

        verify(employeDAO, times(1)).findByDepartementId(1L);
    }

 
}
