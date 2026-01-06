package org.example.employeemanagement.DTO;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmployeDTO {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private Double salaire;

    private Long departementId;
}
