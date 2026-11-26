package ng.purenothi.coupon.utils;

import jakarta.validation.constraints.NotBlank;

import java.util.Locale;

public class CodeNormalizer {
    public static String normalize(@NotBlank String code) {
        return code.trim().toLowerCase(Locale.ROOT);
    }
}
