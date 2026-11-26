package ng.purenothi.coupon.api;

import ng.purenothi.coupon.exception.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(
            DataIntegrityViolationException e) {


        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

        problem.setTitle("Coupon conflict");
        problem.setDetail("Coupon with this code already exists.");

        return problem;
    }

    @ExceptionHandler(CouponDoesNotExistException.class)
    public ProblemDetail handleNonExistingCouponCode(
            CouponDoesNotExistException e) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);

        problem.setTitle("Missing coupon");
        problem.setDetail("Coupon with given code does not exist.");

        return problem;
    }

    @ExceptionHandler(CouponLimitExceededException.class)
    public ProblemDetail handleCouponExhaustion(
            CouponLimitExceededException e) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.TOO_MANY_REQUESTS);

        problem.setTitle("Coupon limit exhausted");
        problem.setDetail("Coupon pool for given code exhausted.");

        return problem;
    }


    @ExceptionHandler(CouponAlreadyUsedException.class)
    public ProblemDetail handleCouponAlreadyUsedByTheUser(
            CouponAlreadyUsedException e) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.TOO_MANY_REQUESTS);

        problem.setTitle("Coupon already used");
        problem.setDetail(e.getMessage());

        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleCountryCodeValidation(
            MethodArgumentNotValidException ex) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        problem.setTitle("Invalid country code");
        problem.setDetail(ex.getFieldError().getDefaultMessage());

        return problem;
    }

    @ExceptionHandler(CouldNotResolveCountryException.class)
    public ProblemDetail handleGeoLocationException(
            CouldNotResolveCountryException ex) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE);

        problem.setTitle("Invalid country code");
        problem.setDetail(ex.getMessage());

        return problem;
    }

    @ExceptionHandler(CountryNotEligibleException.class)
    public ProblemDetail handleEligibilityException(
            CountryNotEligibleException ex) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);

        problem.setTitle("Country not eligible for given code");
        problem.setDetail(ex.getMessage());

        return problem;
    }

    @ExceptionHandler(InvalidIpAddressException.class)
    public ProblemDetail handleInvalidIpExceptiom(
            InvalidIpAddressException ex) {

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);

        problem.setTitle("Invalid (unresolvable) IP address");
        problem.setDetail(ex.getMessage());

        return problem;
    }

}
