package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.dto.RecetteJournee;
import ci.inptic.flottetaxis.entity.Course;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    java.util.List<Course> findAllByChauffeurNomUtilisateurOrderByDateCourseDesc(String nomUtilisateur);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Course c where c.id = :id")
    java.util.Optional<Course> findByIdForUpdate(@Param("id") Long id);

    @Query("select coalesce(sum(c.kilometres), 0) from Course c where c.journalConduite.id = :journalId")
    Long totalKilometresDuJournal(@Param("journalId") Long journalId);

    @Query("select coalesce(sum(c.passagersTransportes), 0) from Course c where c.journalConduite.id = :journalId")
    Long totalPassagersDuJournal(@Param("journalId") Long journalId);

    @Query("select count(c) from Course c where c.journalConduite.id = :journalId")
    Long nombreCoursesDuJournal(@Param("journalId") Long journalId);

    @Query("select new ci.inptic.flottetaxis.dto.RecetteJournee(c.journalConduite.id, sum(c.tarif)) "
            + "from Course c where c.journalConduite.id in :journalIds "
            + "and c.tarif is not null and c.dateCourse <= CURRENT_TIMESTAMP "
            + "group by c.journalConduite.id")
    List<RecetteJournee> recettesDesJournees(@Param("journalIds") Collection<Long> journalIds);

    @Query("select sum(c.tarif) from Course c where c.journalConduite.id = :journalId "
            + "and c.tarif is not null and c.dateCourse <= CURRENT_TIMESTAMP")
    BigDecimal recetteDuJournal(@Param("journalId") Long journalId);

    @Query("select sum(c.tarif) from Course c where c.chauffeur.nomUtilisateur = :nomUtilisateur "
            + "and c.journalConduite is not null and c.journalConduite.dateFin is null "
            + "and c.tarif is not null and c.dateCourse <= CURRENT_TIMESTAMP")
    BigDecimal recetteJourneeEnCoursDuChauffeur(@Param("nomUtilisateur") String nomUtilisateur);

    Long countByChauffeurId(Long chauffeurId);

    @Query("select coalesce(sum(c.kilometres), 0) from Course c where c.chauffeur.id = :chauffeurId")
    Long totalKilometresDuChauffeur(@Param("chauffeurId") Long chauffeurId);

    @Query("select coalesce(sum(c.tarif), 0) from Course c where c.chauffeur.id = :chauffeurId "
            + "and c.tarif is not null")
    BigDecimal recetteDuChauffeur(@Param("chauffeurId") Long chauffeurId);

    Long countByVehiculeId(Long vehiculeId);

    @Query("select coalesce(sum(c.kilometres), 0) from Course c where c.vehicule.id = :vehiculeId")
    Long totalKilometresDuVehicule(@Param("vehiculeId") Long vehiculeId);

    @Query("select coalesce(sum(c.tarif), 0) from Course c where c.vehicule.id = :vehiculeId "
            + "and c.tarif is not null")
    BigDecimal recetteDuVehicule(@Param("vehiculeId") Long vehiculeId);
}
