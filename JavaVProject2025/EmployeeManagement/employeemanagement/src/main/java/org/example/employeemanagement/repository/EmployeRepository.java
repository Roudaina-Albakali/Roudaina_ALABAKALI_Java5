package org.example.employeemanagement.repository;

import java.util.List;

import org.example.employeemanagement.entity.Employe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository                             //il donne toutes les crud
public interface EmployeRepository extends JpaRepository<Employe, Long> {

    List<Employe> findByDepartementId(Long departementId);
}
