package com.recceda.prompt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PromptBuilderTest {

    @Test
    void basicPrompt() {
        String expectedPrompt = "<|begin_of_text|>\n" +
                "<|start_header_id|>system<|end_header_id|>\n" +
                "You are a generative AI. Please answer any question posed to you concisely." +
                "<|eot_id|>\n" +
                "<|start_header_id|>user<|end_header_id|>\n" +
                "What is my name<|eot_id|>\n" +
                "<|start_header_id|>assistant<|end_header_id|>";
        String prompt = PromptBuilder.basicPrompt("What is my name");

        assertEquals(expectedPrompt, prompt);
    }

    @Test
    void rejectsNullQuestion() {
        assertThrows(IllegalArgumentException.class, () -> PromptBuilder.basicPrompt(null));
    }

    @Test
    void rejectsBlankQuestion() {
        assertThrows(IllegalArgumentException.class, () -> PromptBuilder.basicPrompt(" \t\n"));
    }
}