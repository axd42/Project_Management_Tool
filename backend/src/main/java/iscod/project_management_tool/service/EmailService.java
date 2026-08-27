package iscod.project_management_tool.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendInvitation(String toEmail, String username, String projectName, String role) {
        System.out.println("Tentative envoi email à : " + toEmail);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("antonindanto@gmail.com");
            message.setTo(toEmail);
            message.setSubject("Invitation au projet : " + projectName);
            message.setText(
                "Bonjour " + username + ",\n\n" +
                "Vous avez ete invite a rejoindre le projet \"" + projectName + "\" en tant que " + role + ".\n\n" +
                "Connectez-vous sur http://localhost:4200 pour acceder au projet.\n\n" +
                "L'equipe PMT"
            );
            mailSender.send(message);
            System.out.println("Email envoye avec succes !");
        } catch (Exception e) {
            System.err.println("Erreur envoi email : " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void sendTaskAssignment(String toEmail, String username, String taskName, String projectName) {
        System.out.println("Envoi notification assignation à : " + toEmail);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("antonindanto@gmail.com");
            message.setTo(toEmail);
            message.setSubject("Nouvelle tache assignee : " + taskName);
            message.setText(
                "Bonjour " + username + ",\n\n" +
                "Vous avez ete assigne a la tache \"" + taskName + "\" " +
                "dans le projet \"" + projectName + "\".\n\n" +
                "Connectez-vous sur http://localhost:4200 pour voir la tache.\n\n" +
                "L'equipe PMT"
            );
            mailSender.send(message);
            System.out.println("Notification envoyee avec succes !");
        } catch (Exception e) {
            System.err.println("Erreur envoi notification : " + e.getMessage());
        }
    }
}