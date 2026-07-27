package uk.lset.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.lset.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
}
