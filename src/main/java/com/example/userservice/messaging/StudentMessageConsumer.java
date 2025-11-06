package com.example.userservice.messaging;

import com.example.userservice.model.EmailNotification;
import com.example.userservice.model.StudentNotification;
import com.example.userservice.service.EmailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

/**
 * Consumer de mensajes para notificaciones de estudiantes
 */
@Component
public class StudentMessageConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(StudentMessageConsumer.class);
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Consumir mensajes de notificación de estudiantes
     */
    @RabbitListener(queues = "${app.rabbitmq.student.queue:student-queue}")
    public void handleStudentRegistrationNotification(String message) {
        logger.info("Mensaje recibido de la cola de estudiantes: {}", message);
        
        try {
            // Convertir JSON a objeto StudentNotification
            StudentNotification notification = objectMapper.readValue(message, StudentNotification.class);
            
            // Generar y enviar email
            String subject = generateEmailSubject();
            String body = generateEmailBody(notification);
            
            EmailNotification emailNotification = new EmailNotification(
                notification.getStudentEmail(), 
                subject, 
                body
            );
            
            emailService.sendEmail(emailNotification);
            
            logger.info("Email de bienvenida enviado exitosamente a: {}", notification.getStudentEmail());
            
        } catch (Exception e) {
            logger.error("Error al procesar notificación de estudiante: {}", message, e);
            // En un sistema real, aquí podríamos enviar el mensaje a una cola de errores
            // para procesamiento posterior o envío de alertas
        }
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
            "PRÓXIMOS PASOS:\n" +
            "✅ Revisa tu email regularmente para recibir comunicaciones importantes\n" +
            "✅ Mantén tus datos actualizados en el sistema\n" +
            "✅ Consulta el portal académico para conocer los servicios disponibles\n\n" +
            "INFORMACIÓN IMPORTANTE:\n" +
            "• Tu DNI será tu identificador único en el sistema\n" +
            "• Guarda este email como confirmación de tu registro\n" +
            "• Para cualquier cambio en tus datos, contacta al departamento de estudiantes\n\n" +
            "Si tienes alguna pregunta o necesitas asistencia, no dudes en contactarnos:\n" +
            "📧 Email: estudiantes@institution.edu\n" +
            "📞 Teléfono: +1-800-STUDENT\n" +
            "🌐 Web: www.institution.edu/estudiantes\n\n" +
            "¡Te damos la bienvenida a nuestra institución educativa!\n\n" +
            "Saludos cordiales,\n" +
            "Sistema Académico\n" +
            "Departamento de Estudiantes\n" +
            "Instituto Educativo",
            notification.getStudentName(),
            notification.getDni(),
            notification.getStudentEmail(),
            notification.getTelefono() != null ? notification.getTelefono() : "No proporcionado",
            notification.getFechaNacimiento().format(dateFormatter),
            notification.getDireccion() != null ? notification.getDireccion() : "No proporcionada",
            notification.getFechaRegistro().format(dateTimeFormatter)
        );
    }
}