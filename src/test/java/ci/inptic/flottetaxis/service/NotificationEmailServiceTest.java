package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Chauffeur;
import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.JournalConduite;
import ci.inptic.flottetaxis.entity.Vehicule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationEmailServiceTest {
    @Test
    void indiqueExplicitementQuandLeCourrielProprietaireNestPasConfigure() {
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        NotificationEmailService service = new NotificationEmailService(
                provider, "", "", "", "", "", 587);

        var resultat = service.notifierDemarrage(journal());

        assertFalse(resultat.envoye());
        org.junit.jupiter.api.Assertions.assertTrue(resultat.message().contains("OWNER_EMAIL"));
        verifyNoInteractions(provider);
    }

    @Test
    void envoieLeCourrielDeDemarrageQuandSmtpEstConfigure() {
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        JavaMailSender sender = mock(JavaMailSender.class);
        when(provider.getIfAvailable()).thenReturn(sender);
        NotificationEmailService service = new NotificationEmailService(
                provider, "owner@example.com", "fleet@example.com", "smtp.example.com",
                "fleet@example.com", "smtp-secret", 587);

        var resultat = service.notifierDemarrage(journal());

        assertTrue(resultat.envoye());
        verify(sender).send(any(org.springframework.mail.SimpleMailMessage.class));
    }

    @Test
    void envoieUnEmailDeTestAuProprietaireConfigure() {
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        JavaMailSender sender = mock(JavaMailSender.class);
        when(provider.getIfAvailable()).thenReturn(sender);
        NotificationEmailService service = new NotificationEmailService(
                provider, "owner@example.com", "fleet@example.com", "smtp.example.com",
                "fleet@example.com", "smtp-secret", 587);

        var resultat = service.envoyerEmailTest();

        assertTrue(resultat.envoye());
        var captor = org.mockito.ArgumentCaptor.forClass(org.springframework.mail.SimpleMailMessage.class);
        verify(sender).send(captor.capture());
        assertTrue(java.util.Arrays.asList(captor.getValue().getTo()).contains("owner@example.com"));
        assertTrue(captor.getValue().getSubject().contains("Test email"));
    }

    @Test
    void envoieUnEmailQuandUneCourseEstTerminee() {
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        JavaMailSender sender = mock(JavaMailSender.class);
        when(provider.getIfAvailable()).thenReturn(sender);
        NotificationEmailService service = new NotificationEmailService(
                provider, "owner@example.com", "fleet@example.com", "smtp.example.com",
                "fleet@example.com", "smtp-secret", 587);
        Course course = new Course();
        course.setChauffeur(journal().getChauffeur());
        course.setVehicule(journal().getVehicule());
        course.setDateCourse(java.time.LocalDateTime.of(2026, 11, 27, 12, 0));
        course.setDepart("Centre-ville");
        course.setArrivee("Aéroport");
        course.setKilometres(12);
        course.setPassagersTransportes(3);
        course.setTarif(new BigDecimal("2900"));

        var resultat = service.notifierCourseTerminee(course);

        assertTrue(resultat.envoye());
        var captor = org.mockito.ArgumentCaptor.forClass(org.springframework.mail.SimpleMailMessage.class);
        verify(sender).send(captor.capture());
        assertTrue(captor.getValue().getSubject().contains("Course terminée"));
        assertTrue(captor.getValue().getText().contains("Centre-ville"));
        assertTrue(captor.getValue().getText().contains("900,00 FCFA"));
    }

    @Test
    void inclutLaRecetteBruteDansLeBilanEnvoyeAuProprietaire() {
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        JavaMailSender sender = mock(JavaMailSender.class);
        when(provider.getIfAvailable()).thenReturn(sender);
        NotificationEmailService service = new NotificationEmailService(
                provider, "owner@example.com", "fleet@example.com", "smtp.example.com",
                "fleet@example.com", "smtp-secret", 587);
        JournalConduite journal = journal();
        journal.setKilometrageFin(45180);
        journal.setCarburantFin(35);

        var resultat = service.notifierBilan(journal, new BigDecimal("12500.50"));

        assertTrue(resultat.envoye());
        var captor = org.mockito.ArgumentCaptor.forClass(org.springframework.mail.SimpleMailMessage.class);
        verify(sender).send(captor.capture());
        assertTrue(captor.getValue().getText().contains("Recette brute des courses"));
        assertTrue(captor.getValue().getText().contains("500,50 FCFA"));
    }

    @Test
    void statutDeConfigurationNeContientPasLeMotDePasseSmtp() {
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(mock(JavaMailSender.class));
        NotificationEmailService service = new NotificationEmailService(
                provider, "owner@example.com", "fleet@example.com", "smtp.example.com",
                "fleet@example.com", "smtp-secret", 587);

        var statut = service.configuration();

        assertTrue(statut.pret());
        assertTrue(statut.motDePasseConfigure());
        assertFalse(statut.toString().contains("smtp-secret"));
    }

    @Test
    void neTentePasDenvoiQuandLeMotDePasseSmtpNestPasConfigure() {
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        NotificationEmailService service = new NotificationEmailService(
                provider, "owner@example.com", "fleet@example.com", "smtp.gmail.com",
                "fleet@example.com", "", 587);

        assertFalse(service.configuration().pret());
        clearInvocations(provider);
        var resultat = service.envoyerEmailTest();

        assertFalse(resultat.envoye());
        assertTrue(resultat.message().contains("MAIL_PASSWORD"));
        verifyNoInteractions(provider);
    }

    @Test
    void expliqueQuandGmailRefuseLesIdentifiants() {
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        JavaMailSender sender = mock(JavaMailSender.class);
        when(provider.getIfAvailable()).thenReturn(sender);
        doThrow(new MailAuthenticationException("authentication rejected"))
                .when(sender).send(any(org.springframework.mail.SimpleMailMessage.class));
        NotificationEmailService service = new NotificationEmailService(
                provider, "owner@example.com", "fleet@example.com", "smtp.gmail.com",
                "fleet@example.com", "app-password", 587);

        var resultat = service.envoyerEmailTest();

        assertFalse(resultat.envoye());
        assertTrue(resultat.message().contains("mot de passe d’application"));
    }

    private JournalConduite journal() {
        Chauffeur chauffeur = new Chauffeur();
        chauffeur.setNom("Nze");
        chauffeur.setPrenom("Jean");
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("GA-001-AA");
        vehicule.setMarque("Toyota");
        vehicule.setModele("Corolla");
        JournalConduite journal = new JournalConduite();
        journal.setChauffeur(chauffeur);
        journal.setVehicule(vehicule);
        journal.setKilometrageDepart(45000);
        journal.setCarburantDepart(80);
        return journal;
    }
}
