package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.DirectionPassager;
import ci.inptic.flottetaxis.exception.CompteurPassagerException;
import ci.inptic.flottetaxis.exception.ResourceNotFoundException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

@Repository
public class CourseRepositoryCustomImpl implements CourseRepositoryCustom {
    private final MongoTemplate mongoTemplate;

    public CourseRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Course enregistrerPassageAtomique(String courseId, DirectionPassager direction) {
        Criteria criteria = Criteria.where("id").is(courseId);
        Update update = new Update();
        if (direction == DirectionPassager.ENTREE) {
            update.inc("passagersTransportes", 1).inc("passagersALord", 1);
        } else {
            criteria.and("passagersALord").gt(0);
            update.inc("passagersSortis", 1).inc("passagersALord", -1);
        }

        Course course = mongoTemplate.findAndModify(Query.query(criteria), update,
                FindAndModifyOptions.options().returnNew(true), Course.class);
        if (course != null) {
            return course;
        }
        if (!mongoTemplate.exists(Query.query(Criteria.where("id").is(courseId)), Course.class)) {
            throw new ResourceNotFoundException("Course introuvable.");
        }
        throw new CompteurPassagerException("Aucun passager n'est actuellement à bord.");
    }
}
