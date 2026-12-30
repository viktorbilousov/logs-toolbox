package org.vib.logs.render.filter

import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.logs.pipeline.step.IPipelineStep
import org.vib.logs.render.extractor.ColumnsExtractor.Companion.COLUMNS
import org.vib.logs.render.extractor.ColumnsExtractor.Companion.COLUMN_HEADER

class ColumnsFilter(
    val columns: Set<String> = setOf<String>(),
    val exclude: Boolean = true,
    val removeFromRecord : Boolean = true
) : IPipelineStep<Any, Any> {

    override val name: String = "ColumnsFilter"
    override val expectedInputClass: Class<Any> = Any::class.java
    override val expectedOutputClass: Class<Any> = Any::class.java

    constructor(vararg columns: String, exclude: Boolean = true, removeFromRecord: Boolean = true) : this(columns.toSet(), exclude, removeFromRecord)

    override fun isAccepted(
        input: Any,
        context: PipelineExecutionContext
    ): Boolean {
        return true
    }

    private fun isInListOrRegex(header: String): Boolean {
        for (col in columns) {
            if (col == header) return true
            if (col.contains("*")) {
                val textToSearch = col.replace("*", "")
                val indexOf = header.indexOf(textToSearch)
                if (indexOf == -1) return continue


                // *blabla
                val expectedSuffix = col.startsWith("*")
                // blabla*
                val expectedPrefix = col.endsWith("*")

                //header = aaaabbbb, pattern = *bbb
                val notStartedWithPattern = indexOf > 0;

                //header = aaaabbbb, pattern = aaaa*
                val notEndWithPattern = indexOf + textToSearch.length < header.length;

                // aaabbbccc -> *bbb*
                return if (expectedPrefix && expectedSuffix) {
                    notEndWithPattern && notStartedWithPattern
                }
                // *bbbb
                else if (expectedSuffix) {
                    notEndWithPattern
                } else {
                    notEndWithPattern
                }

            } else {
                continue
            }
        }
        return false
    }

    override fun execute(
        input: Any,
        context: PipelineExecutionContext
    ): Any {

        val resultMap = context.recordContext[COLUMNS] as? MutableMap<String, Any?> ?: mutableMapOf()
        val header = resultMap.keys

        val toRemove: Collection<String> = if(exclude){
            header.filter(::isInListOrRegex)
        }
        else{
            header.filterNot(::isInListOrRegex)
        }

        for (column in toRemove) {
            if(removeFromRecord) {
                resultMap.remove(column)
            }
            header.remove(column)
        }

        return input
    }
}