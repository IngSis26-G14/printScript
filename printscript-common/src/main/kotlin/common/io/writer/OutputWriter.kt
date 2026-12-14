package common.io.writer

interface OutputWriter {
    fun write(input: Sequence<String>)

    /**
     * Writes an input prompt.
     *
     * By default, prompts are displayed as ordinary output to preserve
     * the behavior of existing non-interactive implementations.
     */
    fun writePrompt(prompt: String) {
        write(sequenceOf(prompt))
    }
}
