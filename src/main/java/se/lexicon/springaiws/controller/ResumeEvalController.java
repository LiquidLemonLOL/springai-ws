package se.lexicon.springaiws.controller;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import se.lexicon.springaiws.exception.InvalidDocumentException;
import se.lexicon.springaiws.model.EvalRequest;
import se.lexicon.springaiws.model.ResumeEval;
import se.lexicon.springaiws.service.ResumeEvalService;
import se.lexicon.springaiws.utils.PdfExtractor;

@RestController
@RequestMapping("api/evaluations")
public class ResumeEvalController {

    private final ResumeEvalService resumeEvalService;
    private final PdfExtractor pdfExtractor;
    private final Validator validator;

    public ResumeEvalController(ResumeEvalService resumeEvalService, PdfExtractor pdfExtractor, Validator validator) {
        this.resumeEvalService = resumeEvalService;
        this.pdfExtractor = pdfExtractor;
        this.validator = validator;
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResumeEval eval(@Valid @RequestBody EvalRequest evalRequest) {
        return resumeEvalService.eval(evalRequest);
    }

    // combined endpoint, can use both PDF and text input
    @PostMapping(
            path = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResumeEval evalUpload(
            @RequestPart(value = "resumeFile", required = false)MultipartFile resumeFile,
            @RequestParam(value = "resumeText", required = false) String resumeText,
            @RequestPart(value = "jobDescFile", required = false) MultipartFile jobDescFile,
            @RequestParam(value = "jobDescText", required = false) String jobDescText
            ) {
        // resolves what type of input has been used + error checks
        String resume = resolveInput("resume", resumeFile, resumeText);
        String jobDesc = resolveInput("jobDesc", jobDescFile, jobDescText);

        //creates evaluation request based on the input
        EvalRequest request = new EvalRequest(resume, jobDesc);

        // imported validation check
        var violations = validator.validate(request);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        return resumeEvalService.eval(request);
    }


    private String resolveInput(String name, MultipartFile file, String text) {
        boolean hasFile = file != null && !file.isEmpty();
        boolean hasText = text != null && !text.isBlank();

        // upload should not have both file + text, either or
        if (hasFile && hasText) {
            throw new InvalidDocumentException("Provide either " + name +  " as PDF file or text, not both.");
        }

        if (!hasFile && !hasText) {
            throw new InvalidDocumentException(name + "file or text is required.");
        }
        return hasFile ? pdfExtractor.extract(file, name + "File") : text;
    }


}
