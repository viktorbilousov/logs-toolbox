package org.vib.logs.render.extractor

import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.logs.pipeline.step.IPipelineStep
import org.vib.toolbox.extractor.IFieldExtractor
import org.vib.toolbox.isInstanceOf

class FieldExtractor<IN>(private val filedExtractor: IFieldExtractor<IN>, override val expectedInputClass: Class<IN>) : IPipelineStep<IN, IN> {
    override val name: String = filedExtractor::class.java.name
    override val expectedOutputClass: Class<IN> = expectedInputClass

    override fun isAccepted(
        input: Any,
        context: PipelineExecutionContext
    ): Boolean {
        return input isInstanceOf expectedInputClass
    }

    override fun execute(input: IN, context: PipelineExecutionContext): IN {
        val extractedInfo = filedExtractor.extract(input).filter { it.value != null } as Map<String, Any>
        context.recordContext.params.putAll(extractedInfo)
        return input
    }
}