package se.lexicon.springaiws.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import se.lexicon.springaiws.model.EvalRequest;
import se.lexicon.springaiws.model.ResumeEval;

@Service
public class ResumeEvalService {

    private final ChatClient chatClient;


    public ResumeEvalService(ChatClient.Builder builder) {
        this.chatClient = builder.defaultSystem("""
                You are a professional recruiter for a tech company. 
                Compare the resume given against the job description.
                Identify the strengths and missing skills, 
                then provide clear, specific and actionable feedback""").build();
    }


    public ResumeEval eval(EvalRequest evalRequest) {
        return chatClient.prompt().user(user -> user.text("""
                RESUME:
                {resume}
                
                JOB DESCRIPTION:
                {jobDescription}
                """)
                .param("resume", evalRequest.resume())
                .param("jobDescription", evalRequest.jobDescription()))
                .call()
                .entity(ResumeEval.class);
    }
}
