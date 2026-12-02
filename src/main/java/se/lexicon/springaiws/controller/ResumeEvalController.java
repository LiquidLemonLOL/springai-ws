package se.lexicon.springaiws.controller;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.lexicon.springaiws.model.EvalRequest;
import se.lexicon.springaiws.model.ResumeEval;
import se.lexicon.springaiws.service.ResumeEvalService;

@RestController
@RequestMapping("api/evaluations")
public class ResumeEvalController {

    private final ResumeEvalService resumeEvalService;

    public ResumeEvalController(ResumeEvalService resumeEvalService) {
        this.resumeEvalService = resumeEvalService;
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResumeEval eval(@Valid @RequestBody EvalRequest evalRequest) {
        return resumeEvalService.eval(evalRequest);
    }

}
