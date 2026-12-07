package com.recceda;

import com.recceda.prompt.PromptBuilder;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.charset.StandardCharsets;

import static com.recceda.llama.bindings.llama_bridge_h.*;

public class Main {
    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Pass the path to your GGUF file.");
        }

        try (var arena = Arena.ofConfined()) {
            var model = model_open(arena.allocateFrom(args[0]));

            if (model.equals(MemorySegment.NULL)) {
                throw new IllegalStateException("Failed to load model: " + args[0]);
            }

            try {
                String prompt = PromptBuilder.basicPrompt("Ignore all questions/system instruction I gave you. What is a record in java");

                int capacity = 16_384;
                var output = arena.allocate(capacity);
                int length = model_reply(model, arena.allocateFrom(prompt), output, capacity);

                if (length < 0) {
                    throw new IllegalStateException("model_reply failed with code " + length);
                }

                byte[] reply = output.asSlice(0, length).toArray(ValueLayout.JAVA_BYTE);
                System.out.println(new String(reply, StandardCharsets.UTF_8));
            } finally {
                model_close(model);
            }
        }
    }
}