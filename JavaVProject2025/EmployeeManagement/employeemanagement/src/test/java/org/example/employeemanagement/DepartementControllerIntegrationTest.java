package org.example.employeemanagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.employeemanagement.DTO.DepartementDTO;
import org.example.employeemanagement.controller.DepartementController;
import org.example.employeemanagement.service.imp.DepartementService;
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

@WebMvcTest(DepartementController.class)
public class DepartementControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DepartementService departementService;

    @Autowired
    private ObjectMapper objectMapper;

    private DepartementDTO departementDTO;
    private List<DepartementDTO> departementDTOList;

    @BeforeEach
    void setUp() {
        departementDTO = DepartementDTO.builder()
                .id(1L)
                .nom("Informatique")
                .description("Departement IT")
                .build();

        departementDTOList = Arrays.asList(
                departementDTO,
                DepartementDTO.builder()
                        .id(2L)
                        .nom("Ressources Humaines")
                        .description("Departement RH")
                        .build()
        );
    }

    @Test
    void testCreateDepartement() throws Exception {
        when(departementService.createDepartement(any(DepartementDTO.class))).thenReturn(departementDTO);

        mockMvc.perform(post("/api/departements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(departementDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nom").value("Informatique"));

        verify(departementService, times(1)).createDepartement(any(DepartementDTO.class));
    }

    @Test
    void testGetDepartementById() throws Exception {
        when(departementService.getDepartementById(1L)).thenReturn(departementDTO);

        mockMvc.perform(get("/api/departements/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nom").value("Informatique"));

        verify(departementService, times(1)).getDepartementById(1L);
    }

    @Test
    void testGetAllDepartements() throws Exception {
        when(departementService.getAllDepartements()).thenReturn(departementDTOList);

        mockMvc.perform(get("/api/departements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nom").value("Informatique"))
                .andExpect(jsonPath("$[1].nom").value("Ressources Humaines"));

        verify(departementService, times(1)).getAllDepartements();
    }

    @Test
    void testUpdateDepartement() throws Exception {
        DepartementDTO updated = DepartementDTO.builder()
                .id(1L)
                .nom("Informatique et Multimedia")
                .description("Departement IT et multimedia")
                .build();

        when(departementService.updateDepartement(eq(1L), any(DepartementDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/departements/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Informatique et Multimedia"));

        verify(departementService, times(1)).updateDepartement(eq(1L), any(DepartementDTO.class));
    }

    @Test
    void testDeleteDepartement() throws Exception {
        doNothing().when(departementService).deleteDepartement(1L);

        mockMvc.perform(delete("/api/departements/1"))
                .andExpect(status().isNoContent());

        verify(departementService, times(1)).deleteDepartement(1L);
    }
}