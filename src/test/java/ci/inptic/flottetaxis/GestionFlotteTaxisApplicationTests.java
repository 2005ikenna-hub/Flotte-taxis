package ci.inptic.flottetaxis;

import org.springframework.mock.web.MockMultipartFile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ci.inptic.flottetaxis.service.PhotoStorageService;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@AutoConfigureMockMvc
@SpringBootTest
@ActiveProfiles("dev")
@TestPropertySource(properties = "app.upload-dir=target/test-uploads")
class GestionFlotteTaxisApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private PhotoStorageService photoStorageService;

	@Test
	void contextLoads() {
	}

	@Test
	void scriptsCommunsSontAccessiblesSansAuthentification() throws Exception {
		mockMvc.perform(get("/js/app.js"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("setupTableFilters")));
	}

	@Test
	@WithMockUser(username = "chauffeur", roles = "CHAUFFEUR")
	void chauffeurVoitLaRecetteDesCoursesDeSaJournee() throws Exception {
		mockMvc.perform(get("/courses"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Recette brute de la journée")))
				.andExpect(content().string(containsString("1.500,00 FCFA")));

		mockMvc.perform(get("/journees"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Recette brute")))
				.andExpect(content().string(containsString("1.500,00 FCFA")));
	}

	@Test
	@Transactional
	@WithMockUser(username = "chauffeur", roles = "CHAUFFEUR")
	void uneCourseTermineeDeclencheUnEmailEtSignaleQuandSmtpNestPasConfigure() throws Exception {
		Long chauffeurId = jdbcTemplate.queryForObject(
				"SELECT id FROM chauffeurs WHERE nom_utilisateur = ?", Long.class, "chauffeur");
		Long vehiculeId = jdbcTemplate.queryForObject(
				"SELECT id FROM vehicules WHERE immatriculation = ?", Long.class, "GA-001-AA");
		int nombreCoursesAvant = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM courses", Integer.class);
		String dateCourse = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

		mockMvc.perform(post("/courses").with(csrf())
						.param("depart", "Centre-ville")
						.param("arrivee", "Aéroport")
						.param("kilometres", "12")
						.param("prixBase", "500")
						.param("prixKilometre", "200")
						.param("dateCourse", dateCourse)
						.param("chauffeur", chauffeurId.toString())
						.param("vehicule", vehiculeId.toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attributeExists("avertissement"));

		assertEquals(nombreCoursesAvant + 1,
				jdbcTemplate.queryForObject("SELECT COUNT(*) FROM courses", Integer.class));
	}

	@Test
	void profilDevChargeDesDonneesFictivesPourLesModules() {
		assertEquals(4, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM chauffeurs", Integer.class));
		assertEquals(4, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vehicules", Integer.class));
		assertEquals(3, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM courses", Integer.class));
		assertEquals(2, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM journaux_conduite", Integer.class));
		assertEquals(4, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM evenements_passagers", Integer.class));
		assertEquals(2, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM versements", Integer.class));
		assertEquals(3, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM maintenances", Integer.class));
		assertEquals(4, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM documents", Integer.class));
	}

	@Test
	@WithMockUser(username = "gestionnaire", roles = "GESTIONNAIRE")
	void gestionnaireVoitLesPhotosAssocieesAuxVehicules() throws Exception {
		mockMvc.perform(get("/vehicules"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("/images/vehicules/toyota-corolla.jpg")))
				.andExpect(content().string(containsString("/images/vehicules/hyundai.jpg")))
				.andExpect(content().string(containsString("/images/vehicules/suzuki.jpg")))
				.andExpect(content().string(containsString("/images/vehicules/nissan.jpg")));
	}

	@Test
	@WithMockUser(username = "gestionnaire", roles = "GESTIONNAIRE")
	void formulairesChauffeurEtVehiculePermettentDeChoisirUnePhoto() throws Exception {
		mockMvc.perform(get("/chauffeurs/nouveau"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("enctype=\"multipart/form-data\"")))
				.andExpect(content().string(containsString("name=\"photo\"")));

		mockMvc.perform(get("/vehicules/nouveau"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("enctype=\"multipart/form-data\"")))
				.andExpect(content().string(containsString("name=\"photo\"")));
	}

	@Test
	@WithMockUser(username = "gestionnaire", roles = "GESTIONNAIRE")
	void gestionnairePeutAjouterEtRemplacerLaPhotoDunChauffeur() throws Exception {
		String permis = "TEST-PHOTO-" + UUID.randomUUID();
		List<String> photos = new ArrayList<>();
		Long chauffeurId = null;
		try {
			mockMvc.perform(multipart("/chauffeurs")
							.file(imageUpload())
							.param("nom", "Photo")
							.param("prenom", "Test")
							.param("numeroPermis", permis)
							.with(csrf()))
					.andExpect(status().is3xxRedirection());

			chauffeurId = jdbcTemplate.queryForObject(
					"SELECT id FROM chauffeurs WHERE numero_permis = ?", Long.class, permis);
			String premierePhoto = jdbcTemplate.queryForObject(
					"SELECT photo_filename FROM chauffeurs WHERE id = ?", String.class, chauffeurId);
			photos.add(premierePhoto);
			assertTrue(Files.exists(uploadedPhoto(premierePhoto)));

			mockMvc.perform(multipart("/chauffeurs")
							.file(imageUpload())
							.param("id", chauffeurId.toString())
							.param("nom", "Photo")
							.param("prenom", "Test")
							.param("numeroPermis", permis)
							.with(csrf()))
					.andExpect(status().is3xxRedirection());

			String nouvellePhoto = jdbcTemplate.queryForObject(
					"SELECT photo_filename FROM chauffeurs WHERE id = ?", String.class, chauffeurId);
			photos.add(nouvellePhoto);
			assertNotEquals(premierePhoto, nouvellePhoto);
			assertFalse(Files.exists(uploadedPhoto(premierePhoto)));
			assertTrue(Files.exists(uploadedPhoto(nouvellePhoto)));
			mockMvc.perform(get("/uploads/{filename}", nouvellePhoto))
					.andExpect(status().isOk())
					.andExpect(content().contentTypeCompatibleWith("image/png"));
			mockMvc.perform(get("/chauffeurs"))
					.andExpect(content().string(containsString("/uploads/" + nouvellePhoto)));
		} finally {
			if (chauffeurId != null) {
				jdbcTemplate.update("DELETE FROM chauffeurs WHERE id = ?", chauffeurId);
			}
			photos.forEach(photoStorageService::delete);
		}
	}

	@Test
	@WithMockUser(username = "gestionnaire", roles = "GESTIONNAIRE")
	void gestionnairePeutAjouterEtRemplacerLaPhotoDunVehicule() throws Exception {
		String immatriculation = "PHOTO-" + UUID.randomUUID();
		List<String> photos = new ArrayList<>();
		Long vehiculeId = null;
		try {
			mockMvc.perform(multipart("/vehicules")
							.file(imageUpload())
							.param("immatriculation", immatriculation)
							.param("marque", "Toyota")
							.param("modele", "Corolla")
							.param("statut", "DISPONIBLE")
							.with(csrf()))
					.andExpect(status().is3xxRedirection());

			vehiculeId = jdbcTemplate.queryForObject(
					"SELECT id FROM vehicules WHERE immatriculation = ?", Long.class, immatriculation);
			String premierePhoto = jdbcTemplate.queryForObject(
					"SELECT photo_filename FROM vehicules WHERE id = ?", String.class, vehiculeId);
			photos.add(premierePhoto);
			assertTrue(Files.exists(uploadedPhoto(premierePhoto)));

			mockMvc.perform(multipart("/vehicules")
							.file(imageUpload())
							.param("id", vehiculeId.toString())
							.param("immatriculation", immatriculation)
							.param("marque", "Toyota")
							.param("modele", "Corolla")
							.param("statut", "DISPONIBLE")
							.with(csrf()))
					.andExpect(status().is3xxRedirection());

			String nouvellePhoto = jdbcTemplate.queryForObject(
					"SELECT photo_filename FROM vehicules WHERE id = ?", String.class, vehiculeId);
			photos.add(nouvellePhoto);
			assertNotEquals(premierePhoto, nouvellePhoto);
			assertFalse(Files.exists(uploadedPhoto(premierePhoto)));
			assertTrue(Files.exists(uploadedPhoto(nouvellePhoto)));
			mockMvc.perform(get("/vehicules"))
					.andExpect(content().string(containsString("/uploads/" + nouvellePhoto)));
		} finally {
			if (vehiculeId != null) {
				jdbcTemplate.update("DELETE FROM vehicules WHERE id = ?", vehiculeId);
			}
			photos.forEach(photoStorageService::delete);
		}
	}

	@Test
	@WithMockUser(username = "chauffeur", roles = "CHAUFFEUR")
	void chauffeurPeutConsulterSaPageJournees() throws Exception {
		mockMvc.perform(get("/journees"))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(username = "mecanicien", roles = "MECANICIEN")
	void mecanicienPeutConsulterLesMaintenances() throws Exception {
		mockMvc.perform(get("/maintenances"))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(username = "chauffeur", roles = "CHAUFFEUR")
	void chauffeurNePeutPasGererLesProfils() throws Exception {
		mockMvc.perform(get("/chauffeurs"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "mecanicien", roles = "MECANICIEN")
	void mecanicienNePeutPasConsulterLesDocumentsAdministratifs() throws Exception {
		mockMvc.perform(get("/documents"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "chauffeur", roles = "CHAUFFEUR")
	void chauffeurNePeutPasGererLesParametresEmail() throws Exception {
		mockMvc.perform(get("/parametres/email"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(username = "gestionnaire", roles = "GESTIONNAIRE")
	void gestionnairePeutVoirLaConfigurationEmail() throws Exception {
		mockMvc.perform(get("/parametres/email"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("OWNER_EMAIL")));
	}

	private MockMultipartFile imageUpload() throws IOException {
		ByteArrayOutputStream image = new ByteArrayOutputStream();
		ImageIO.write(new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB), "png", image);
		return new MockMultipartFile("photo", "photo.png", "image/png", image.toByteArray());
	}

	private Path uploadedPhoto(String filename) {
		return Path.of("target/test-uploads").toAbsolutePath().resolve(filename);
	}
}
