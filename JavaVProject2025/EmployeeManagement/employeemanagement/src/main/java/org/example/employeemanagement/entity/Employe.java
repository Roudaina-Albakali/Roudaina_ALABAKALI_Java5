package org.example.employeemanagement.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "employe")   
public class Employe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)// generer l'id 
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false,unique=true, length = 150)
    private String email;

    @Column(nullable = false)
    private Double salaire;

    @ManyToOne (fetch= FetchType.LAZY)
    @JoinColumn(name = "id_departement", nullable= false)
    private Departement departement;
}
