package org.vib.logs.render.extractor

import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.logs.pipeline.step.IPipelineStep
import org.vib.toolbox.isInstanceOf

abstract class RecordSingleFieldAnnotator<IN>(expectedClass: Class<IN>, private val fieldName: String) : RecordAnnotator<IN>(expectedClass){
    final override fun annotate(
        input: IN,
        context: PipelineExecutionContext
    ): Map<String, Any?> {
        return mapOf(
            fieldName to annotateValue(input, context)
        )
    }

    abstract fun annotateValue(
        input: IN,
        context: PipelineExecutionContext
    ):  Any?
}