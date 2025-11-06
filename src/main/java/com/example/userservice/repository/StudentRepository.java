package com.example.userservice.repository;

import com.example.userservice.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la gestión de estudiantes
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    /**
     * Buscar estudiante por DNI
     */
    Optional<Student> findByDni(String dni);
    
    /**
     * Buscar estudiante por email
     */
    Optional<Student> findByEmail(String email);
    
    /**
     * Verificar si existe un estudiante con el DNI dado
     */
    boolean existsByDni(String dni);
    
    /**
     * Verificar si existe un estudiante con el email dado
     */
    boolean existsByEmail(String email);
    
    /**
     * Buscar estudiantes activos
     */
    List<Student> findByActivoTrue();
    
    /**
     * Buscar estudiantes por apellido (ignorando mayúsculas/minúsculas)
     */
    List<Student> findByApellidoContainingIgnoreCase(String apellido);
    
    /**
     * Buscar estudiantes por nombre y apellido (ignorando mayúsculas/minúsculas)
     */
    List<Student> findByNombreContainingIgnoreCaseAndApellidoContainingIgnoreCase(
            String nombre, String apellido);
    
    /**
     * Buscar estudiantes por nombre completo usando consulta personalizada
     */
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(CONCAT(s.nombre, ' ', s.apellido)) LIKE LOWER(CONCAT('%', :nombreCompleto, '%')) " +
           "AND s.activo = true")
    List<Student> findByNombreCompletoContaining(@Param("nombreCompleto") String nombreCompleto);
    
    /**
     * Contar estudiantes activos
     */
    @Query("SELECT COUNT(s) FROM Student s WHERE s.activo = true")
    long countActiveStudents();
    
    /**
     * Buscar estudiantes registrados en un rango de fechas
     */
    @Query("SELECT s FROM Student s WHERE s.fechaRegistro BETWEEN :fechaInicio AND :fechaFin ORDER BY s.fechaRegistro DESC")
    List<Student> findStudentsRegisteredBetween(
            @Param("fechaInicio") java.time.LocalDateTime fechaInicio,
            @Param("fechaFin") java.time.LocalDateTime fechaFin);
}