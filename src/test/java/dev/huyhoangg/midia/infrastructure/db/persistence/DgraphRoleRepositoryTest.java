package dev.huyhoangg.midia.infrastructure.db.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.huyhoangg.midia.dgraph.processor.DgraphMappingProcessor;
import dev.huyhoangg.midia.domain.model.user.Role;
import dev.huyhoangg.midia.infrastructure.db.DgraphConfig;
import io.dgraph.DgraphClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

@SpringBootTest(classes = {
        DgraphConfig.class,
        DgraphRoleRepository.class,
        DgraphTemplate.class,
        ObjectMapper.class,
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
}