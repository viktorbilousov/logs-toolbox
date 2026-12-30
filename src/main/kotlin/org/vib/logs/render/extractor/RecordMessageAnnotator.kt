package org.vib.logs.render.extractor

import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.logs.render.RecordFields

class RecordMessageAnnotator(private val messageRender: (Any) -> String = {it.toString().replace("\n", "\\n")}): RecordAnnotator<Any>(Any::class.java) {
    override fun annotate(
        input: Any,
        context: PipelineExecutionContext
    ): Map<String, Any?> {
        val message = messageRender(input)
        val number = context.recordContext["number"]
        return mapOf(
            RecordFields.MESSAGE to message,
            RecordFields.NUMBER to number,
        )
    }

}