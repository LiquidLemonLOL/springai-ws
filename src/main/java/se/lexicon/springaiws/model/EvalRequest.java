package se.lexicon.springaiws.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EvalRequest(
        @NotBlank @Size(max = 20_000) String resume,
        @NotBlank @Size(max = 10_000) String jobDescription
) {
}
