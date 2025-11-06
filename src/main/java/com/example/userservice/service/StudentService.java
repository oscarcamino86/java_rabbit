package com.example.userservice.service;

import com.example.userservice.model.Student;
import com.example.userservice.model.StudentNotification;
import com.example.userservice.repository.StudentRepository;
import com.example.userservice.messaging.StudentMessagePublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para la gestión de estudiantes
 */
@Service
@Transactional
public class StudentService {
    
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private StudentMessagePublisher messagePublisher;
    
    /**
     * Crear un nuevo estudiante
     */
    public Student createStudent(Student student) {
        logger.info("Iniciando creación de estudiante con DNI: {}", student.getDni());
        
        // Validar que no exista un estudiante con el mismo DNI
        if (studentRepository.existsByDni(student.getDni())) {
            throw new IllegalArgumentException("Ya existe un estudiante con el DNI: " + student.getDni());
        }
        
        // Validar que no exista un estudiante con el mismo email
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Ya existe un estudiante con el email: " + student.getEmail());
        }
        
        try {
            // Guardar el estudiante
            Student savedStudent = studentRepository.save(student);
            logger.info("Estudiante creado exitosamente con ID: {}", savedStudent.getId());
            
            // Enviar notificación por email
            StudentNotification notification = new StudentNotification(savedStudent);
            messagePublisher.sendStudentRegistrationNotification(notification);
            
            return savedStudent;
            
        } catch (Exception e) {
            logger.error("Error al crear estudiante con DNI: {}", student.getDni(), e);
            throw new RuntimeException("Error al crear el estudiante: " + e.getMessage());
        }
    }
    
    /**
     * Obtener todos los estudiantes
     */
    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        logger.info("Obteniendo todos los estudiantes");
        return studentRepository.findAll();
    }
    
    /**
     * Obtener solo estudiantes activos
     */
    @Transactional(readOnly = true)
    public List<Student> getActiveStudents() {
        logger.info("Obteniendo estudiantes activos");
        return studentRepository.findByActivoTrue();
    }
    
    /**
     * Obtener estudiante por ID
     */
    @Transactional(readOnly = true)
    public Optional<Student> getStudentById(Long id) {
        logger.info("Buscando estudiante con ID: {}", id);
        return studentRepository.findById(id);
    }
    
    /**
     * Obtener estudiante por DNI
     */
    @Transactional(readOnly = true)
    public Optional<Student> getStudentByDni(String dni) {
        logger.info("Buscando estudiante con DNI: {}", dni);
        return studentRepository.findByDni(dni);
    }
    
    /**
     * Obtener estudiante por email
     */
    @Transactional(readOnly = true)
    public Optional<Student> getStudentByEmail(String email) {
        logger.info("Buscando estudiante con email: {}", email);
        return studentRepository.findByEmail(email);
    }
    
    /**
     * Buscar estudiantes por apellido
     */
    @Transactional(readOnly = true)
    public List<Student> getStudentsByApellido(String apellido) {
        logger.info("Buscando estudiantes con apellido: {}", apellido);
        return studentRepository.findByApellidoContainingIgnoreCase(apellido);
    }
    
    /**
     * Buscar estudiantes por nombre completo
     */
    @Transactional(readOnly = true)
    public List<Student> getStudentsByNombreCompleto(String nombreCompleto) {
        logger.info("Buscando estudiantes con nombre completo: {}", nombreCompleto);
        return studentRepository.findByNombreCompletoContaining(nombreCompleto);
    }
    
    /**
     * Actualizar un estudiante
     */
    public Student updateStudent(Long id, Student studentData) {
        logger.info("Actualizando estudiante con ID: {}", id);
        
        Optional<Student> existingStudent = studentRepository.findById(id);
        if (!existingStudent.isPresent()) {
            throw new IllegalArgumentException("No se encontró el estudiante con ID: " + id);
        }
        
        Student student = existingStudent.get();
        
        // Validar DNI único si se está cambiando
        if (!student.getDni().equals(studentData.getDni()) && 
            studentRepository.existsByDni(studentData.getDni())) {
            throw new IllegalArgumentException("Ya existe un estudiante con el DNI: " + studentData.getDni());
        }
        
        // Validar email único si se está cambiando
        if (!student.getEmail().equals(studentData.getEmail()) && 
            studentRepository.existsByEmail(studentData.getEmail())) {
            throw new IllegalArgumentException("Ya existe un estudiante con el email: " + studentData.getEmail());
        }
        
        // Actualizar campos
        student.setNombre(studentData.getNombre());
        student.setApellido(studentData.getApellido());
        student.setDni(studentData.getDni());
        student.setEmail(studentData.getEmail());
        student.setTelefono(studentData.getTelefono());
        student.setFechaNacimiento(studentData.getFechaNacimiento());
        student.setDireccion(studentData.getDireccion());
        
        Student updatedStudent = studentRepository.save(student);
        logger.info("Estudiante actualizado exitosamente con ID: {}", updatedStudent.getId());
        
        return updatedStudent;
    }
    
    /**
     * Desactivar un estudiante (soft delete)
     */
    public void deactivateStudent(Long id) {
        logger.info("Desactivando estudiante con ID: {}", id);
        
        Optional<Student> existingStudent = studentRepository.findById(id);
        if (!existingStudent.isPresent()) {
            throw new IllegalArgumentException("No se encontró el estudiante con ID: " + id);
        }
        
        Student student = existingStudent.get();
        student.setActivo(false);
        studentRepository.save(student);
        
        logger.info("Estudiante desactivado exitosamente con ID: {}", id);
    }
    
    /**
     * Reactivar un estudiante
     */
    public void reactivateStudent(Long id) {
        logger.info("Reactivando estudiante con ID: {}", id);
        
        Optional<Student> existingStudent = studentRepository.findById(id);
        if (!existingStudent.isPresent()) {
            throw new IllegalArgumentException("No se encontró el estudiante con ID: " + id);
        }
        
        Student student = existingStudent.get();
        student.setActivo(true);
        studentRepository.save(student);
        
        logger.info("Estudiante reactivado exitosamente con ID: {}", id);
    }
    
    /**
     * Eliminar un estudiante definitivamente
     */
    public void deleteStudent(Long id) {
        logger.info("Eliminando estudiante con ID: {}", id);
        
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("No se encontró el estudiante con ID: " + id);
        }
        
        studentRepository.deleteById(id);
        logger.info("Estudiante eliminado exitosamente con ID: {}", id);
    }
    
    /**
     * Obtener estadísticas de estudiantes
     */
    @Transactional(readOnly = true)
    public long getActiveStudentsCount() {
        return studentRepository.countActiveStudents();
    }
    
    /**
     * Obtener estudiantes registrados en un período
     */
    @Transactional(readOnly = true)
    public List<Student> getStudentsRegisteredBetween(LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Obteniendo estudiantes registrados entre {} y {}", startDate, endDate);
        return studentRepository.findStudentsRegisteredBetween(startDate, endDate);
    }
}