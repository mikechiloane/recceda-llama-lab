# Recceda Llama Lab

A small Java project for learning [JExtract](https://jdk.java.net/jextract/) and the
Java Foreign Function & Memory API by calling `llama.cpp` through a native C bridge.

## Requirements

- macOS on Apple Silicon (the checked-in native library is an ARM64 `.dylib`)
- JDK 25 and Maven
- CMake and the Xcode Command Line Tools (`clang`)
- A `llama.cpp` checkout in `../llama.cpp`, next to this repository

Check that Maven is using JDK 25 with `mvn -version`; the Java version shown there
must be 25.

## Build llama.cpp and the native bridge

From the project root, clone `llama.cpp` if it is not already at `../llama.cpp`,
then build its shared libraries:

```sh
git clone https://github.com/ggml-org/llama.cpp.git ../llama.cpp
cmake -S ../llama.cpp -B ../llama.cpp/build -DBUILD_SHARED_LIBS=ON
cmake --build ../llama.cpp/build --config Release --parallel
```

Build the bridge against that checkout:

```sh
clang -dynamiclib \
  -I../llama.cpp/include \
  -I../llama.cpp/ggml/include \
  native/llama_bridge.c \
  -L../llama.cpp/build/bin -lllama \
  -Wl,-rpath,@loader_path/../../llama.cpp/build/bin \
  -o native/libllama_bridge.dylib
```

The generated binding in `src/main/java/com/recceda/llama/bindings/llama_bridge_h.java`
currently contains an absolute path to the native library. If your checkout is in a
different location, update that path to point to your `native/libllama_bridge.dylib`.

## Download a model

The model weights are large and are intentionally excluded from Git. From the project
root, download the model used by the examples:

```sh
mkdir -p models
curl -fL --retry 3 \
  -o models/Llama-3.2-1B-Instruct-Q4_K_M.gguf \
  'https://huggingface.co/bartowski/Llama-3.2-1B-Instruct-GGUF/resolve/main/Llama-3.2-1B-Instruct-Q4_K_M.gguf'
```

Review the model repository's license and usage terms before using or redistributing
the weights.

## Run

Optionally check the model with the `llama.cpp` CLI:

```sh
../llama.cpp/build/bin/llama-cli \
  -m models/Llama-3.2-1B-Instruct-Q4_K_M.gguf \
  -c 2048 -n 200
```

Run the Java tests and launch the app:

```sh
mvn test
mvn package
java --enable-native-access=ALL-UNNAMED \
  -cp target/classes \
  com.recceda.Main models/Llama-3.2-1B-Instruct-Q4_K_M.gguf
```

The application currently uses a sample prompt in `Main` and generates up to 200
tokens with a 2048-token context.
