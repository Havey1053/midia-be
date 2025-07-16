package dev.huyhoangg.midia.business.user;

import dev.huyhoangg.midia.domain.model.user.User;
import dev.huyhoangg.midia.domain.model.user.UserProfile;
import dev.huyhoangg.midia.domain.model.user.UserStats;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.time.LocalDate;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    @Mapping(
            target = "role",
            expression = "java(dev.huyhoangg.midia.codegen.types.Role.valueOf(user.getRole().getName()))")
    @Mapping(target = "followers", source = "followers")
    @Mapping(target = "followings", source = "followings")
    dev.huyhoangg.midia.codegen.types.User toGraphQLUserType(User user);

    @Mapping(target = "birthDate", source = "birthDate", qualifiedByName = "localDateToString")
    dev.huyhoangg.midia.codegen.types.UserProfile toGraphQLUserProfileType(UserProfile userProfile);

    dev.huyhoangg.midia.codegen.types.UserStats toGraphQLUserStatsType(UserStats userStats);

    @Named("localDateToString")
    default String localDateToString(LocalDate localDate) {
        return localDate == null ? null : localDate.toString();
    }

    @Named("stringToLocalDate")
    default String stringToLocalDate(String date) {
        return date == null ? null : LocalDate.parse(date).toString();
    }
}
