package com.example.userservice.controller;

import com.example.userservice.model.Student;
import com.example.userservice.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador REST para la gestión de estudiantes
 */
@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {
    
    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);
    
    @Autowired
    private StudentService studentService;
    
    /**
     * Crear un nuevo estudiante
     */
    @PostMapping
    public ResponseEntity<?> createStudent(@Valid @RequestBody Student student, BindingResult bindingResult) {
        logger.info("POST /api/students - Creando nuevo estudiante");
        
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> 
                errors.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.badRequest().body(errors);
        }
        
        try {
            Student createdStudent = studentService.createStudent(student);
            logger.info("Estudiante creado exitosamente con ID: {}", createdStudent.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdStudent);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al crear estudiante: {}", e.getMessage());
            return ResponseEntity.badRequest().body(createErrorResponse("error", e.getMessage()));
            
        } catch (Exception e) {
            logger.error("Error interno al crear estudiante", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("error", "Error interno del servidor"));
        }
    }
    
    /**
     * Obtener todos los estudiantes
     */
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents(
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        logger.info("GET /api/students - Obteniendo estudiantes (activeOnly: {})", activeOnly);
        
        try {
            List<Student> students = activeOnly ? 
                studentService.getActiveStudents() : 
                studentService.getAllStudents();
            
            logger.info("Se obtuvieron {} estudiantes", students.size());
            return ResponseEntity.ok(students);
            
        } catch (Exception e) {
            logger.error("Error al obtener estudiantes", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Obtener estudiante por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        logger.info("GET /api/students/{} - Obteniendo estudiante por ID", id);
        
        try {
            Optional<Student> student = studentService.getStudentById(id);
            
            if (student.isPresent()) {
                logger.info("Estudiante encontrado con ID: {}", id);
                return ResponseEntity.ok(student.get());
            } else {
                logger.info("No se encontró estudiante con ID: {}", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("error", "Estudiante no encontrado"));
            }
            
        } catch (Exception e) {
            logger.error("Error al obtener estudiante con ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("error", "Error interno del servidor"));
        }
    }
    
    /**
     * Buscar estudiante por DNI
     */
    @GetMapping("/dni/{dni}")
    public ResponseEntity<?> getStudentByDni(@PathVariable String dni) {
        logger.info("GET /api/students/dni/{} - Buscando estudiante por DNI", dni);
        
        try {
            Optional<Student> student = studentService.getStudentByDni(dni);
            
            if (student.isPresent()) {
                logger.info("Estudiante encontrado con DNI: {}", dni);
                return ResponseEntity.ok(student.get());
            } else {
                logger.info("No se encontró estudiante con DNI: {}", dni);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("error", "Estudiante no encontrado"));
            }
            
        } catch (Exception e) {
            logger.error("Error al buscar estudiante con DNI: {}", dni, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("error", "Error interno del servidor"));
        }
    }
    
    /**
     * Buscar estudiante por email
     */
    @GetMapping("/email")
    public ResponseEntity<?> getStudentByEmail(@RequestParam String email) {
        logger.info("GET /api/students/email?email={} - Buscando estudiante por email", email);
        
        try {
            Optional<Student> student = studentService.getStudentByEmail(email);
            
            if (student.isPresent()) {
                logger.info("Estudiante encontrado con email: {}", email);
                return ResponseEntity.ok(student.get());
            } else {
                logger.info("No se encontró estudiante con email: {}", email);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("error", "Estudiante no encontrado"));
            }
            
        } catch (Exception e) {
            logger.error("Error al buscar estudiante con email: {}", email, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("error", "Error interno del servidor"));
        }
    }
    
    /**
     * Buscar estudiantes por apellido
     */
    @GetMapping("/search/apellido")
    public ResponseEntity<List<Student>> getStudentsByApellido(@RequestParam String apellido) {
        logger.info("GET /api/students/search/apellido?apellido={} - Buscando por apellido", apellido);
        
        try {
            List<Student> students = studentService.getStudentsByApellido(apellido);
            logger.info("Se encontraron {} estudiantes con apellido: {}", students.size(), apellido);
            return ResponseEntity.ok(students);
            
        } catch (Exception e) {
            logger.error("Error al buscar estudiantes por apellido: {}", apellido, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Buscar estudiantes por nombre completo
     */
    @GetMapping("/search/nombre")
    public ResponseEntity<List<Student>> getStudentsByNombreCompleto(@RequestParam String nombre) {
        logger.info("GET /api/students/search/nombre?nombre={} - Buscando por nombre completo", nombre);
        
        try {
            List<Student> students = studentService.getStudentsByNombreCompleto(nombre);
            logger.info("Se encontraron {} estudiantes con nombre: {}", students.size(), nombre);
            return ResponseEntity.ok(students);
            
        } catch (Exception e) {
            logger.error("Error al buscar estudiantes por nombre completo: {}", nombre, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Actualizar un estudiante
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, 
                                         @Valid @RequestBody Student student, 
                                         BindingResult bindingResult) {
        logger.info("PUT /api/students/{} - Actualizando estudiante", id);
        
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> 
                errors.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.badRequest().body(errors);
        }
        
        try {
            Student updatedStudent = studentService.updateStudent(id, student);
            logger.info("Estudiante actualizado exitosamente con ID: {}", id);
            return ResponseEntity.ok(updatedStudent);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error de validación al actualizar estudiante: {}", e.getMessage());
            return ResponseEntity.badRequest().body(createErrorResponse("error", e.getMessage()));
            
        } catch (Exception e) {
            logger.error("Error interno al actualizar estudiante con ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("error", "Error interno del servidor"));
        }
    }
    
    /**
     * Desactivar un estudiante
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivateStudent(@PathVariable Long id) {
        logger.info("PATCH /api/students/{}/deactivate - Desactivando estudiante", id);
        
        try {
            studentService.deactivateStudent(id);
            logger.info("Estudiante desactivado exitosamente con ID: {}", id);
            return ResponseEntity.ok(createSuccessResponse("Estudiante desactivado exitosamente"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error al desactivar estudiante: {}", e.getMessage());
            return ResponseEntity.badRequest().body(createErrorResponse("error", e.getMessage()));
            
        } catch (Exception e) {
            logger.error("Error interno al desactivar estudiante con ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("error", "Error interno del servidor"));
        }
    }
    
    /**
     * Reactivar un estudiante
     */
    @PatchMapping("/{id}/activate")
    public ResponseEntity<?> reactivateStudent(@PathVariable Long id) {
        logger.info("PATCH /api/students/{}/activate - Reactivando estudiante", id);
        
        try {
            studentService.reactivateStudent(id);
            logger.info("Estudiante reactivado exitosamente con ID: {}", id);
            return ResponseEntity.ok(createSuccessResponse("Estudiante reactivado exitosamente"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error al reactivar estudiante: {}", e.getMessage());
            return ResponseEntity.badRequest().body(createErrorResponse("error", e.getMessage()));
            
        } catch (Exception e) {
            logger.error("Error interno al reactivar estudiante con ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("error", "Error interno del servidor"));
        }
    }
    
    /**
     * Eliminar un estudiante definitivamente
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        logger.info("DELETE /api/students/{} - Eliminando estudiante", id);
        
        try {
            studentService.deleteStudent(id);
            logger.info("Estudiante eliminado exitosamente con ID: {}", id);
            return ResponseEntity.ok(createSuccessResponse("Estudiante eliminado exitosamente"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Error al eliminar estudiante: {}", e.getMessage());
            return ResponseEntity.badRequest().body(createErrorResponse("error", e.getMessage()));
            
        } catch (Exception e) {
            logger.error("Error interno al eliminar estudiante con ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("error", "Error interno del servidor"));
        }
    }
    
    /**
     * Obtener estadísticas de estudiantes
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStudentStats() {
        logger.info("GET /api/students/stats - Obteniendo estadísticas");
        
        try {
            long activeCount = studentService.getActiveStudentsCount();
            long totalCount = studentService.getAllStudents().size();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("total_students", totalCount);
            stats.put("active_students", activeCount);
            stats.put("inactive_students", totalCount - activeCount);
            
            logger.info("Estadísticas obtenidas: total={}, activos={}", totalCount, activeCount);
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            logger.error("Error al obtener estadísticas", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Obtener estudiantes por rango de fechas de registro
     */
    @GetMapping("/registered-between")
    public ResponseEntity<List<Student>> getStudentsRegisteredBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        logger.info("GET /api/students/registered-between - Buscando entre {} y {}", startDate, endDate);
        
        try {
            List<Student> students = studentService.getStudentsRegisteredBetween(startDate, endDate);
            logger.info("Se encontraron {} estudiantes en el rango de fechas", students.size());
            return ResponseEntity.ok(students);
            
        } catch (Exception e) {
            logger.error("Error al obtener estudiantes por rango de fechas", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Métodos helper para respuestas
    private Map<String, String> createErrorResponse(String key, String message) {
        Map<String, String> response = new HashMap<>();
        response.put(key, message);
        return response;
    }
    
    private Map<String, String> createSuccessResponse(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("message", message);
        return response;
    }
}