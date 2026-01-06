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
public class DepartementDTO {// un objet utlise pour envoyer et recvoir des donnes api

    private Long id;
    private String nom;
    private String description;
}
