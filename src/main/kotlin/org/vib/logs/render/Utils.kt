package org.vib.logs.render

import org.vib.logs.utils.LogsRenderTool
import org.vib.toolbox.extractor.IFieldExtractor
import org.vib.toolbox.logger

fun <IN, OUT> LogsRenderTool.LogsReaderBuilder<IN, OUT>.annotate(filedExtractor: IFieldExtractor<OUT>){
    this.annotate {context,  obj ->
        try{
            val values = filedExtractor.extract(obj as OUT).filterValues { it != null } as Map<String, Any>
            context.recordContext.params.putAll(values)
        }catch (e: Exception){
            val logger = logger(filedExtractor::class.java)
            logger.error("Cannot extract fields", e)
            // nothing here
        }
    }
}