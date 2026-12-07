void *model_open(const char *path);
void model_close(void *model);
int model_reply(void *model, const char *prompt, char *output, int capacity);

