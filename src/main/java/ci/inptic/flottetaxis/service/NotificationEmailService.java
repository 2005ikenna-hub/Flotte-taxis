package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.JournalConduite;
import ci.inptic.flottetaxis.entity.Course;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class NotificationEmailService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationEmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String destinataire;
    private final String expediteur;
    private final String hoteSmtp;
    private final String utilisateurSmtp;
    private final String motDePasseSmtp;
    private final int portSmtp;

    public NotificationEmailService(ObjectProvider<JavaMailSender> mailSenderProvider,
                                    @Value("${app.notifications.owner-email:}") String destinataire,
                                    @Value("${app.notifications.from-email:}") String expediteur,
                                    @Value("${spring.mail.host:}") String hoteSmtp,
                                    @Value("${spring.mail.username:}") String utilisateurSmtp,
                                    @Value("${spring.mail.password:}") String motDePasseSmtp,
                                    @Value("${spring.mail.port:587}") int portSmtp) {
        this.mailSenderProvider = mailSenderProvider;
        this.destinataire = destinataire;
        this.expediteur = expediteur;
        this.hoteSmtp = hoteSmtp;
        this.utilisateurSmtp = utilisateurSmtp;
        this.motDePasseSmtp = motDePasseSmtp;
        this.portSmtp = portSmtp;
    }

    public Result notifierDemarrage(JournalConduite journal) {
        String sujet = "Départ taxi - " + journal.getVehicule().getImmatriculation();
        String contenu = """
                Un départ de véhicule a été enregistré.

                Chauffeur : %s %s
                Véhicule : %s - %s %s
                Heure de départ : %s
                Kilométrage au départ : %d km
                Carburant au départ : %d %%

                Un bilan sera envoyé à la clôture de la journée.
                """.formatted(
                journal.getChauffeur().getPrenom(), journal.getChauffeur().getNom(),
                journal.getVehicule().getImmatriculation(), journal.getVehicule().getMarque(),
                journal.getVehicule().getModele(), journal.getDateDebut(),
                journal.getKilometrageDepart(), journal.getCarburantDepart());
        return envoyer(sujet, contenu);
    }

    public Result notifierCourseTerminee(Course course) {
        String sujet = "Course terminée - " + course.getVehicule().getImmatriculation();
        int kilometres = course.getKilometres() == null ? 0 : course.getKilometres();
        String contenu = """
                Une course terminée a été enregistrée.

                Chauffeur : %s %s
                Véhicule : %s - %s %s
                Date : %s
                Départ : %s
                Arrivée : %s
                Distance : %d km
                Passagers transportés : %d
                Recette brute : %s
                """.formatted(
                course.getChauffeur().getPrenom(), course.getChauffeur().getNom(),
                course.getVehicule().getImmatriculation(), course.getVehicule().getMarque(),
                course.getVehicule().getModele(), course.getDateCourse(),
                course.getDepart(), course.getArrivee(), kilometres,
                course.getPassagersTransportes(), formaterMontant(course.getTarif()));
        return envoyer(sujet, contenu);
    }

    public Result notifierBilan(JournalConduite journal, BigDecimal recetteBrute) {
        String sujet = "Bilan de conduite - " + journal.getVehicule().getImmatriculation();
        String contenu = """
                La journée de conduite est clôturée.

                Chauffeur : %s %s
                Véhicule : %s - %s %s
                Début : %s
                Fin : %s
                Kilométrage de départ : %d km
                Kilométrage de fin : %d km
                Kilomètres parcourus (compteur véhicule) : %d km
                Kilomètres saisis sur les courses : %d km
                Courses enregistrées : %d
                Recette brute des courses : %s
                Passagers transportés (compteur simulé) : %d
                Carburant : %d %% au départ, %d %% au retour
                """.formatted(
                journal.getChauffeur().getPrenom(), journal.getChauffeur().getNom(),
                journal.getVehicule().getImmatriculation(), journal.getVehicule().getMarque(),
                journal.getVehicule().getModele(), journal.getDateDebut(), journal.getDateFin(),
                journal.getKilometrageDepart(), journal.getKilometrageFin(),
                journal.getKilometresParcourus(), journal.getKilometresCourses(),
                journal.getNombreCourses(), formaterMontant(recetteBrute),
                journal.getPassagersTransportes(),
                journal.getCarburantDepart(), journal.getCarburantFin());
        return envoyer(sujet, contenu);
    }

    private String formaterMontant(BigDecimal montant) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format.format(montant) + " FCFA";
    }

    public Result envoyerEmailTest() {
        return envoyer("Test email - Flotte Taxis",
                "Ceci est un email de test de l'application Flotte Taxis. "
                        + "La configuration email est fonctionnelle.");
    }

    public ConfigurationStatus configuration() {
        boolean expediteurConfigure = StringUtils.hasText(expediteur);
        boolean destinataireConfigure = StringUtils.hasText(destinataire);
        boolean hoteConfigure = StringUtils.hasText(hoteSmtp);
        boolean identifiantsComplets = StringUtils.hasText(utilisateurSmtp)
                && StringUtils.hasText(motDePasseSmtp);
        boolean serviceDisponible = mailSenderProvider.getIfAvailable() != null;
        return new ConfigurationStatus(
                destinataireConfigure ? destinataire : "",
                hoteConfigure,
                portSmtp,
                expediteurConfigure,
                StringUtils.hasText(utilisateurSmtp),
                StringUtils.hasText(motDePasseSmtp),
                serviceDisponible,
                destinataireConfigure && expediteurConfigure && hoteConfigure
                        && identifiantsComplets && serviceDisponible,
                identifiantsComplets);
    }

    private Result envoyer(String sujet, String contenu) {
        if (!StringUtils.hasText(destinataire)) {
            logger.warn("Notification non envoyée : OWNER_EMAIL n'est pas configuré.");
            return new Result(false, "Email non envoyé : l’adresse du propriétaire (OWNER_EMAIL) n’est pas configurée.");
        }
        if (!StringUtils.hasText(expediteur) || !StringUtils.hasText(hoteSmtp)) {
            logger.warn("Notification non envoyée : MAIL_FROM, MAIL_USERNAME ou MAIL_HOST n'est pas configuré.");
            return new Result(false, "Email non envoyé : configurez MAIL_HOST, MAIL_USERNAME et MAIL_FROM.");
        }
        if (!StringUtils.hasText(utilisateurSmtp) || !StringUtils.hasText(motDePasseSmtp)) {
            logger.warn("Notification non envoyée : les identifiants SMTP ne sont pas configurés.");
            return new Result(false, "Email non envoyé : configurez MAIL_USERNAME et le mot de passe d’application dans MAIL_PASSWORD.");
        }

        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null) {
            logger.error("Notification non envoyée : aucun JavaMailSender n'est configuré.");
            return new Result(false, "Email non envoyé : le service SMTP n’est pas disponible.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(expediteur);
        message.setTo(destinataire);
        message.setSubject(sujet);
        message.setText(contenu);
        try {
            sender.send(message);
            return new Result(true, "Email envoyé au propriétaire.");
        } catch (MailAuthenticationException exception) {
            logger.error("Authentification SMTP refusée.", exception);
            return new Result(false,
                    "Email non envoyé : Gmail refuse les identifiants. Vérifiez le compte expéditeur et son mot de passe d’application.");
        } catch (MailException exception) {
            logger.error("Échec d'envoi de notification email", exception);
            return new Result(false, "Email non envoyé : vérifiez la configuration ou la disponibilité du serveur SMTP.");
        }
    }

    public record Result(boolean envoye, String message) {
    }

    public record ConfigurationStatus(String destinataire, boolean hoteConfigure, int port,
                                      boolean expediteurConfigure, boolean utilisateurConfigure,
                                      boolean motDePasseConfigure, boolean serviceDisponible,
                                      boolean pret, boolean identifiantsComplets) {
    }
}
