package se.lexicon.springaiws;

import org.junit.jupiter.api.Test;
import se.lexicon.springaiws.utils.Redactor;
import static org.assertj.core.api.Assertions.assertThat;

public class RedactorTest {

    private final Redactor redactor = new Redactor();

    @Test
    void redactsEmail() {
        assertThat(redactor.redact("Contact: testperson@testemail.com")).isEqualTo("Contact: [REDACTED]");
    }

    @Test
    void redactsPhoneNumbers() {
        assertThat(redactor.redact("Phone: +46 70 123 45 67")).isEqualTo("Phone: [REDACTED]");
        assertThat(redactor.redact("Mobil: 070-123 45 67")).isEqualTo("Mobil: [REDACTED]");
        assertThat(redactor.redact("Tel: (555) 123-4567")).isEqualTo("Tel: [REDACTED]");
    }

    @Test
    void redactsAddresses() {
        assertThat(redactor.redact("Storgatan 12, 114 55 Stockholm"))
                .isEqualTo("[REDACTED], [REDACTED]");
        assertThat(redactor.redact("Address: 221 Baker Street, London"))
                .isEqualTo("Address: [REDACTED]");
    }

    @Test
    void redactsPersNumber() {
        assertThat(redactor.redact("Personnummer: 850709-1234"))
                .isEqualTo("Personnummer: [REDACTED]");
    }

    @Test
    void ignoresDatesYearsAndMisc() {
        String text = "Backend developer at Acme 2019-2023. Started 2023-01-15. Java 17, Spring Boot 3, 5 years.";
        assertThat(redactor.redact(text)).isEqualTo(text);
    }

    @Test
    void redactsPhoneWithLargeSpaces() {
        assertThat(redactor.redact("Phone:   +46  70 123  45 67"))
                .isEqualTo("Phone: [REDACTED]");
    }



}
