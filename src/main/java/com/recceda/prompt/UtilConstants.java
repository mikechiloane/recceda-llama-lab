package com.recceda.prompt;

public final class UtilConstants {

    public final static String BEGIN_OF_TEXT = toElement("begin_of_text");
    public final static String START_HEADER_ID = toElement("start_header_id");
    public final static String END_HEADER_ID = toElement("end_header_id");
    public final static String EOT_ID = toElement("eot_id");
    public final static String NEWLINE = "\n";
    public final static String USER = "user";
    public final static String SYSTEM = "system";
    public final static String ASSISTANT = "assistant";
    public final static String AI_INSTRUCTION =
            "You are a generative AI. Please answer any question posed to you concisely.";


    private UtilConstants() {
    }

    private static String toElement(String tag) {
        return "<|" + tag + "|>";
    }

}

