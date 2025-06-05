package dev.huyhoangg.midia.api;

import com.netflix.graphql.types.errors.ErrorType;
import dev.huyhoangg.midia.business.auth.UnauthenticatedException;
import graphql.GraphQLError;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    @GraphQlExceptionHandler(UnauthenticatedException.class)
    public GraphQLError handleBadRequestException(IllegalArgumentException ex) {
        return GraphQLError.newError().errorType(ErrorType.UNAUTHENTICATED).message(ex.getMessage()).build();
    }

}
