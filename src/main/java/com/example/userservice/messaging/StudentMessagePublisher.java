package com.example.userservice.messaging;

import com.example.userservice.model.StudentNotification;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * Publisher de mensajes para notificaciones de estudiantes
 */
@Component
public class StudentMessagePublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(StudentMessagePublisher.class);
    
    @Autowired
    private AmqpTemplate rabbitTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Value("${app.rabbitmq.exchange:user-exchange}")
    private String exchange;
    
    @Value("${app.rabbitmq.student.routingkey:student.notification}")
    private String routingKey;
    
    private boolean isRabbitMQAvailable = true;
    
    /**
     * Enviar notificación de registro de estudiante
     */
    public void sendStudentRegistrationNotification(StudentNotification notification) {
        try {
            if (isRabbitMQAvailable) {
                // Convertir a JSON
                String message = objectMapper.writeValueAsString(notification);
                
                // Enviar mensaje a RabbitMQ
                rabbitTemplate.convertAndSend(exchange, routingKey, message);
                
                logger.info("Notificación de registro enviada a RabbitMQ para estudiante: {}", 
                           notification.getStudentEmail());
                
            } else {
                logNotificationLocally(notification);
            }
            
        } catch (JsonProcessingException e) {
            logger.error("Error al convertir notificación a JSON para estudiante: {}", 
                        notification.getStudentEmail(), e);
            logNotificationLocally(notification);
            
        } catch (Exception e) {
            logger.warn("RabbitMQ no disponible: {}. Mostrando notificación localmente.", e.getMessage());
            isRabbitMQAvailable = false;
            logNotificationLocally(notification);
        }
    }
    
    /**
     * Registrar notificación localmente cuando RabbitMQ no está disponible
     */
    private void logNotificationLocally(StudentNotification notification) {
        logger.info("RabbitMQ no disponible. Se habría enviado email a: {}", notification.getStudentEmail());
        logger.info("Asunto del Email: {}", generateEmailSubject());
        logger.info("Cuerpo del Email: {}", generateEmailBody(notification));
    }
    
    /**
     * Generar asunto del email
     */
    private String generateEmailSubject() {
        return "¡Bienvenido! Registro exitoso en el sistema académico";
    }
    
    /**
     * Generar cuerpo del email
     */
    private String generateEmailBody(StudentNotification notification) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        
        return String.format(
            "Estimado/a %s,\n\n" +
            "¡Felicitaciones! Tu registro en nuestro sistema académico ha sido exitoso.\n\n" +
            "DATOS DE TU REGISTRO:\n" +
            "📋 DNI: %s\n" +
            "📧 Email: %s\n" +
            "📱 Teléfono: %s\n" +
            "🎂 Fecha de Nacimiento: %s\n" +
            "🏠 Dirección: %s\n" +
            "📅 Fecha de Registro: %s\n\n" +
            "A partir de ahora podrás acceder a todos los servicios académicos disponibles.\n\n" +
            "Si tienes alguna pregunta o necesitas asistencia, no dudes en contactarnos.\n\n" +
            "¡Te damos la bienvenida a nuestra institución!\n\n" +
            "Saludos cordiales,\n" +
            "Sistema Académico\n" +
            "Departamento de Estudiantes",
            notification.getStudentName(),
            notification.getDni(),
            notification.getStudentEmail(),
            notification.getTelefono() != null ? notification.getTelefono() : "No proporcionado",
            notification.getFechaNacimiento().format(dateFormatter),
            notification.getDireccion() != null ? notification.getDireccion() : "No proporcionada",
            notification.getFechaRegistro().format(dateTimeFormatter)
        );
    }
    
    /**
     * Verificar conectividad con RabbitMQ
     */
    public boolean checkRabbitMQConnection() {
        try {
            rabbitTemplate.convertAndSend(exchange, "test.connection", "ping");
            isRabbitMQAvailable = true;
            logger.info("Conexión con RabbitMQ verificada exitosamente");
            return true;
        } catch (Exception e) {
            isRabbitMQAvailable = false;
            logger.warn("RabbitMQ no está disponible: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Getter para el estado de RabbitMQ
     */
    public boolean isRabbitMQAvailable() {
        return isRabbitMQAvailable;
    }
}