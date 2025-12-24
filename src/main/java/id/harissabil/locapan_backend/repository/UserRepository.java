package id.harissabil.locapan_backend.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;
import id.harissabil.locapan_backend.model.User;
import com.azure.spring.data.cosmos.repository.CosmosRepository;

@Repository
public interface UserRepository extends CosmosRepository<User, String> {
    boolean existsByEmailAndIsDeletedFalse(String email);

    Optional<User> findByEmailAndIsDeletedFalse(String email);

}




