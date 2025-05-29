package dev.huyhoangg.midia;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.ByteString;
import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.processor.DgraphMappingProcessor;
import io.dgraph.DgraphClient;
import io.dgraph.DgraphProto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Instant;
import java.util.UUID;

@SpringBootApplication
@Slf4j
public class MidiaBeApplication {

    public static void main(String[] args) {
        SpringApplication.run(MidiaBeApplication.class, args);
    }

//    @Bean
//    ApplicationRunner bootstrap(DgraphClient dgraphClient, ObjectMapper objectMapper, DgraphMappingProcessor dgraphMappingProcessor) {
//        return args -> {
//            log.info("Bootstrapping application");
//
//            User user = User.builder()
//                    .id(UUID.randomUUID().toString())
//                    .userName("Test User")
//                    .createdAt(Instant.now())
//                    .updatedAt(Instant.now())
//                    .build();
//            log.info("user: {}", user);
//
//            var txn = dgraphClient.newTransaction();
//            try {
//                var json = dgraphMappingProcessor.mapToDgraphNode(user);
//                log.info("json: {}", json);
//                DgraphProto.Mutation mutation = DgraphProto.Mutation.newBuilder().setSetJson(ByteString.copyFromUtf8(json)).build();
//                log.debug("mutation: {}", mutation);
//                txn.mutate(mutation);
//                txn.commit();
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            } finally {
//                txn.discard();
//            }
//        };
//    }
}
