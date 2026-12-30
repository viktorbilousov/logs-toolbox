package org.vib.logs.render.extractor

import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.logs.pipeline.step.IPipelineStep

class ColumnsExtractor(
    val context2ColumDefinition: Map<String, String>,
    val ignoredFields: Set<String> = setOf<String>()
) : IPipelineStep<Any, Any>{

    override val name: String = "ColumnsExtractor"
    override val expectedInputClass: Class<Any> = Any::class.java
    override val expectedOutputClass: Class<Any> = Any::class.java


    companion object{
        val ANY_COLUMN = "___ANY___"
        val COLUMNS = "COLUMNS"
        val COLUMN_HEADER = "COLUMN_HEADER"
        val RECORD = "__RECORD__"
    }

    override fun isAccepted(
        input: Any,
        context: PipelineExecutionContext
    ): Boolean {
        return true
    }

    private fun copyParamInMap(source: Map<String, Any?>, target: LinkedHashMap<String, Any?>) {
        val entries = mutableListOf<Pair<String, Any?>>()
        for (entry in context2ColumDefinition) {
            entries.add(entry.value to source[entry.key])
        }

        val index = entries.indexOfFirst { it.first == ANY_COLUMN }
        if (index != -1) {
            entries.removeAt(index)

            val entriesToAdd =  source
                .filterKeys { !context2ColumDefinition.containsKey(it) }
                .filterKeys { !ignoredFields.contains(it) }
                .entries.reversed()

            for (entry in entriesToAdd) {
                entries.add(index, entry.toPair())
            }
        }
        for (pair in entries) {
            target.put(pair.first, pair.second)
        }
    }


    override fun execute(
        input: Any,
        context: PipelineExecutionContext
    ): Any {
        val resultMap = linkedMapOf<String, Any?>()

        if(context2ColumDefinition.isEmpty()) {
            context.streamContext[COLUMN_HEADER] = context2ColumDefinition.values.toMutableList().distinct()
            context.recordContext[COLUMNS] = resultMap
            return input
        }

        copyParamInMap(context.streamContext.params, resultMap)
        copyParamInMap(context.recordContext.params, resultMap)

        if(!context.streamContext.params.containsKey(COLUMN_HEADER)) {
            context.streamContext[COLUMN_HEADER] = context2ColumDefinition.values.toMutableList().distinct()
        }
        context.recordContext[COLUMNS] = resultMap
        return input

    }
}