package org.example.employeemanagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.employeemanagement.DTO.EmployeDTO;
import org.example.employeemanagement.controller.EmployeController;
import org.example.employeemanagement.service.imp.EmployeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeController.class)
public class EmployeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeService employeService;

    @Autowired
    private ObjectMapper objectMapper;

    private EmployeDTO employeDTO;
    private List<EmployeDTO> employeDTOList;

    @BeforeEach
    void setUp() {
        employeDTO = EmployeDTO.builder()
                .id(1L)
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@example.com")
                .salaire(3500.0)
                .departementId(1L)
                .build();

        employeDTOList = Arrays.asList(
                employeDTO,
                EmployeDTO.builder()
                        .id(2L)
                        .nom("Martin")
                        .prenom("Marie")
                        .email("marie.martin@example.com")
                        .salaire(3800.0)
                        .departementId(1L)
                        .build()
        );
    }

    @Test
    void testCreateEmploye() throws Exception {
        when(employeService.createEmploye(any(EmployeDTO.class))).thenReturn(employeDTO);

        mockMvc.perform(post("/api/employes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nom").value("Dupont"))
                .andExpect(jsonPath("$.prenom").value("Jean"));

        verify(employeService, times(1)).createEmploye(any(EmployeDTO.class));
    }

    @Test
    void testGetAllEmployes() throws Exception {
        when(employeService.getAllEmployes()).thenReturn(employeDTOList);

        mockMvc.perform(get("/api/employes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nom").value("Dupont"))
                .andExpect(jsonPath("$[1].nom").value("Martin"));

        verify(employeService, times(1)).getAllEmployes();
    }

    @Test
    void testGetEmployeById() throws Exception {
        when(employeService.getEmployeById(1L)).thenReturn(employeDTO);

        mockMvc.perform(get("/api/employes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nom").value("Dupont"))
                .andExpect(jsonPath("$.email").value("jean.dupont@example.com"));

        verify(employeService, times(1)).getEmployeById(1L);
    }

    @Test
    void testUpdateEmploye() throws Exception {
        EmployeDTO updatedEmploye = EmployeDTO.builder()
                .id(1L)
                .nom("Dupont")
                .prenom("Pierre")
                .email("pierre.dupont@example.com")
                .salaire(4000.0)
                .departementId(1L)
                .build();

        when(employeService.updateEmploye(eq(1L), any(EmployeDTO.class))).thenReturn(updatedEmploye);

        mockMvc.perform(put("/api/employes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedEmploye)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prenom").value("Pierre"))
                .andExpect(jsonPath("$.salaire").value(4000.0));

        verify(employeService, times(1)).updateEmploye(eq(1L), any(EmployeDTO.class));
    }

    @Test
    void testDeleteEmploye() throws Exception {
        doNothing().when(employeService).deleteEmployeById(1L);

        mockMvc.perform(delete("/api/employes/1"))
                .andExpect(status().isNoContent());

        verify(employeService, times(1)).deleteEmployeById(1L);
    }
}