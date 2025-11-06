package com.example.userservice.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Clase que representa la notificación de email para estudiantes
 */
public class StudentNotification {
    
    private String studentName;
    private String studentEmail;
    private String dni;
    private LocalDate fechaNacimiento;
    private LocalDateTime fechaRegistro;
    private String telefono;
    private String direccion;
    
    // Constructor vacío
    public StudentNotification() {}
    
    // Constructor completo
    public StudentNotification(String studentName, String studentEmail, String dni, 
                             LocalDate fechaNacimiento, LocalDateTime fechaRegistro,
                             String telefono, String direccion) {
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.dni = dni;
        this.fechaNacimiento = fechaNacimiento;
        this.fechaRegistro = fechaRegistro;
        this.telefono = telefono;
        this.direccion = direccion;
    }
    
    // Constructor desde entidad Student
    public StudentNotification(Student student) {
        this.studentName = student.getNombreCompleto();
        this.studentEmail = student.getEmail();
        this.dni = student.getDni();
        this.fechaNacimiento = student.getFechaNacimiento();
        this.fechaRegistro = student.getFechaRegistro();
        this.telefono = student.getTelefono();
        this.direccion = student.getDireccion();
    }
    
    // Getters y Setters
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getStudentEmail() {
        return studentEmail;
    }
    
    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }
    
    public String getDni() {
        return dni;
    }
    
    public void setDni(String dni) {
        this.dni = dni;
    }
    
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }
    
    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }
    
    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
    
    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    public String getTelefono() {
        return telefono;
    }
    
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    
    public String getDireccion() {
        return direccion;
    }
    
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    @Override
    public String toString() {
        return "StudentNotification{" +
                "studentName='" + studentName + '\'' +
                ", studentEmail='" + studentEmail + '\'' +
                ", dni='" + dni + '\'' +
                ", fechaNacimiento=" + fechaNacimiento +
                ", fechaRegistro=" + fechaRegistro +
                ", telefono='" + telefono + '\'' +
                ", direccion='" + direccion + '\'' +
                '}';
    }
}