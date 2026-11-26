package ng.purenothi.coupon;

import ng.purenothi.coupon.utils.CodeNormalizer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class CodeNormalizerTest {

    @ParameterizedTest(name = "Trim and lower case")
    @CsvSource({
            "'  ABC  ', 'abc'",
            "'XYZ', 'xyz'",
            "'  mixedCASE 123  ', 'mixedcase 123'",
            "'test', 'test'"
    })
    @DisplayName("Powinien poprawnie przyciąć spacje i przekonwertować na małe litery")
    void shouldNormalizeCodeCorrectly(String input, String expected) {
        // When
        String result = CodeNormalizer.normalize(input);

        // Then
        assertThat(result).isEqualTo(expected);
    }
}