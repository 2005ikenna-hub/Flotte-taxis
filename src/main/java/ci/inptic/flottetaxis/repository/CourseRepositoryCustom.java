package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.DirectionPassager;

public interface CourseRepositoryCustom {
    Course enregistrerPassageAtomique(String courseId, DirectionPassager direction);
}
