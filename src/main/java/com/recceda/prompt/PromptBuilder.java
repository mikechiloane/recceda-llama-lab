package com.recceda.prompt;

public final class PromptBuilder {

    private PromptBuilder() {
    }

    public static String basicPrompt(String question) {
        if (question == null || question.isBlank())
            throw new IllegalArgumentException("Please provide a question");

        return UtilConstants.BEGIN_OF_TEXT + UtilConstants.NEWLINE
                + message(UtilConstants.SYSTEM, UtilConstants.AI_INSTRUCTION)
                + message(UtilConstants.USER, question)
                + endPrompt();
    }

    private static String message(String role, String message) {
        return UtilConstants.START_HEADER_ID + role + UtilConstants.END_HEADER_ID
                + UtilConstants.NEWLINE
                + message
                + UtilConstants.EOT_ID
                + UtilConstants.NEWLINE;
    }

    private static String endPrompt() {
        return UtilConstants.START_HEADER_ID +
                UtilConstants.ASSISTANT +
                UtilConstants.END_HEADER_ID;

    }
}
