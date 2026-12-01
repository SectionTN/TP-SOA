package me.sectiontn.TP_SOA.repository;

import me.sectiontn.TP_SOA.entity.StudentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<StudentEntity, Long> {
}
