package dev.huyhoangg.midia.infrastructure.db.persistence;

import dev.huyhoangg.midia.domain.model.user.Role;
import dev.huyhoangg.midia.domain.repository.user.RoleRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DgraphRoleRepository implements RoleRepository {
    @Override
    public Role save(Role role) {
        return null;
    }

    @Override
    public Optional<Role> findByName(String name) {
        return Optional.empty();
    }

    @Override
    public void delete(String name) {

    }
}
