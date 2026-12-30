package org.vib.logs.render.extractor

import org.vib.logs.pipeline.context.PipelineExecutionContext
import java.util.concurrent.atomic.AtomicInteger

class NumberAnnotator(): RecordAnnotator<Any>(Any::class.java) {

    private val counter = AtomicInteger(0)

    override fun annotate(
        input: Any,
        context: PipelineExecutionContext
    ): Map<String, Any?> {

       val stremCnt = context.streamContext.params.getOrPut("streamRecordNumber") { AtomicInteger(0) } as AtomicInteger
        return mapOf(
            "RNo" to counter.incrementAndGet(),
            "SNo" to stremCnt.incrementAndGet(),
        )
    }


}