package org.vib.logs.render.extractor

import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.logs.pipeline.step.IPipelineStep
import org.vib.toolbox.isInstanceOf

abstract class RecordAnnotator<IN>(expectedClass: Class<IN>) : IPipelineStep<IN, IN>{
    override val name: String = this::class.java.simpleName
    override val expectedInputClass: Class<IN> = expectedClass
    override val expectedOutputClass: Class<IN> = expectedClass

    override fun isAccepted(input: Any, context: PipelineExecutionContext): Boolean {
        return input isInstanceOf expectedInputClass
    }

    protected abstract fun annotate( input: IN,
                            context: PipelineExecutionContext): Map<String, Any?>

    override final fun execute(
        input: IN,
        context: PipelineExecutionContext
    ): IN {
        val params = annotate(input, context).filterValues { it!= null } as Map<String, Any>
        context.recordContext.params.putAll(params)
        return input
    }
}