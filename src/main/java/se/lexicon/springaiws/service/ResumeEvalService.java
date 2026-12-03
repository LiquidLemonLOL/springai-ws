package se.lexicon.springaiws.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.stereotype.Service;
import se.lexicon.springaiws.model.EvalRequest;
import se.lexicon.springaiws.model.ResumeEval;
import se.lexicon.springaiws.utils.Redactor;

@Service
public class ResumeEvalService {

    private static final Logger log = LoggerFactory.getLogger(ResumeEvalService.class);

    private final ChatClient chatClient;
    private final Redactor redactor;


    public ResumeEvalService(ChatClient.Builder builder, Redactor redactor) {
        this.redactor = redactor;
        this.chatClient = builder.defaultSystem("""
                You are a professional recruiter for a tech company.\s
                Compare the resume given against the job description.
                Identify the strengths and missing skills,\s
                then provide clear, specific and actionable feedback.
                Personal details have been replaced with [REDACTED]
                for privacy concerns, ignore these and do not mention nor
                penalize any missing contact details.""")
                // advisor to log given output to check if redaction is done successfully
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }


    // redacts any personal info from input, log + returns AI call based on fields in ResumeEval, JSON format
    public ResumeEval eval(EvalRequest evalRequest) {
        String resume = redactor.redact(evalRequest.resume());
        String jobDesc = redactor.redact(evalRequest.jobDescription());

        log.debug("Redacted input: resume {} chars, jobDesc {}", resume.length(), jobDesc.length());

        return chatClient.prompt().user(user -> user.text("""
                RESUME:
                {resume}
                
                JOB DESCRIPTION:
                {jobDescription}
                """)
                .param("resume", resume)
                .param("jobDescription", jobDesc))
                .call()
                .entity(ResumeEval.class);
    }
}
