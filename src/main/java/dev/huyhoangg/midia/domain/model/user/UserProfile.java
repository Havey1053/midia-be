package dev.huyhoangg.midia.domain.model.user;

import dev.huyhoangg.midia.annotation.DgraphNode;
import dev.huyhoangg.midia.annotation.DgraphPredicate;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DgraphNode
public class UserProfile {
    @DgraphPredicate("user_profile.user_name")
    private String fullName;
    @DgraphPredicate("user_profile.phone_number")
    private String phoneNumber;
    @DgraphPredicate("user_profile.birth_date")
    private LocalDate birthDate;
    @DgraphPredicate("user_profile.bio")
    private String bio;
    private String avatarUrl;
}
