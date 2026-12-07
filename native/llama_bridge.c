#include "llama_bridge.h"
#include "llama.h"
#include <string.h>

void *model_open(const char *path) {
    llama_backend_init();
    struct llama_model *model =
        llama_model_load_from_file(path, llama_model_default_params());

    if (!model) {
        llama_backend_free();
    }
    return model;
}

void model_close(void *model) {
    llama_model_free(model);
    llama_backend_free();
}

int model_reply(void *handle, const char *prompt, char *output, int capacity) {
    enum { CONTEXT_SIZE = 2048, MAX_REPLY_TOKENS = 200 };

    struct llama_model *model = handle;
    const struct llama_vocab *vocab = llama_model_get_vocab(model);
    llama_token prompt_tokens[CONTEXT_SIZE];

    int count = llama_tokenize(vocab, prompt, (int)strlen(prompt),
                               prompt_tokens, CONTEXT_SIZE, false, true);
    if (count <= 0 || count > CONTEXT_SIZE - MAX_REPLY_TOKENS) {
        return -2;
    }

    struct llama_context_params params = llama_context_default_params();
    params.n_ctx = CONTEXT_SIZE;
    params.n_batch = CONTEXT_SIZE;

    struct llama_context *ctx = llama_init_from_model(model, params);
    if (!ctx) {
        return -1;
    }

    struct llama_sampler *sampler = llama_sampler_init_greedy();
    int result = -1;
    int written = 0;

    if (!sampler ||
        llama_decode(ctx, llama_batch_get_one(prompt_tokens, count)) != 0) {
        goto cleanup;
    }

    for (int i = 0; i < MAX_REPLY_TOKENS; i++) {
        llama_token token = llama_sampler_sample(sampler, ctx, -1);
        if (llama_vocab_is_eog(vocab, token)) {
            break;
        }

        int bytes = llama_token_to_piece(vocab, token, output + written,
                                         capacity - written, 0, false);
        if (bytes < 0) {
            result = -3;
            goto cleanup;
        }
        written += bytes;

        if (i + 1 < MAX_REPLY_TOKENS &&
            llama_decode(ctx, llama_batch_get_one(&token, 1)) != 0) {
            goto cleanup;
        }
    }
    result = written;

cleanup:
    if (sampler) {
        llama_sampler_free(sampler);
    }
    llama_free(ctx);
    return result;
}
