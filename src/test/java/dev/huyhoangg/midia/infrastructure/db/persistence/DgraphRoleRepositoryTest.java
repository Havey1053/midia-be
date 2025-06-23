package dev.huyhoangg.midia.infrastructure.db.persistence;

import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.domain.model.user.Role;
import dev.huyhoangg.midia.infrastructure.config.JacksonConfig;
import dev.huyhoangg.midia.infrastructure.db.DgraphConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

@SpringBootTest(classes = {
        DgraphConfig.class,
        DgraphRoleRepository.class,
        DgraphTemplate.class,
        JacksonConfig.class,
        DgraphMappingProcessor.class
})
class DgraphRoleRepositoryTest {
    @Autowired
    DgraphRoleRepository dgraphRoleRepository;

    @Test
    void contextLoads() {
        Assertions.assertNotNull(dgraphRoleRepository);
    }

    @Test
    void findByName_notFound() {
        Optional<Role> result = dgraphRoleRepository.findByName("NOT_FOUND");
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void findByName_found() {
        var result = dgraphRoleRepository.findByName("USER");
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals("USER", result.get().getName());
    }
}