package org.vib.logs.render

import org.vib.logs.model.RecordParseResult
import org.vib.logs.render.printer.CsvRecordPrinter
import org.vib.logs.render.printer.TextTableRecordPrinter
import org.vib.logs.utils.LogsRenderTool
import org.vib.logs.utils.LogsRenderTool.LogReader
import org.vib.toolbox.createNewFileIfNotExists
import org.vib.toolbox.listrender.IListJoiner
import org.vib.toolbox.logger
import java.io.File

class LogRender<IN, OUT> {

    private val logger = logger(this)
    private val logsReader: LogReader<OUT>?
    private var records: List<RecordParseResult<OUT>>?


    constructor(clazz: Class<IN>, logReader: LogsRenderTool.LogsReaderBuilder<IN, OUT>.() -> Unit): this(
        LogsRenderTool.LogsReaderBuilder<IN, OUT>(clazz).apply(logReader).build()
    )

    constructor(logReader: LogReader<OUT>){
        this.logsReader = logReader
        this.records = null
    }

    constructor(record: List<RecordParseResult<OUT>>){
        this.records = record
        this.logsReader = null
    }


    fun readRecords() : List<RecordParseResult<OUT>>{
        val res =  records ?: logsReader?.readRecords()!!
        logger.info("Read ${res.size} records")
        return res;
    }

    fun readRecords(consumer:  (List<RecordParseResult<OUT>>) -> Unit) =apply{
        val res =  logsReader?.readRecords() ?: records!!
        logger.info("Read ${res.size} records")
        consumer.invoke(res)
    }


    fun <RES> join(joiner: IListJoiner<RecordParseResult<OUT>, RES>) : RES{
        val records = readRecords()
        return joiner.join(records)
    }

    fun <RES> join(joiner: IListJoiner<RecordParseResult<OUT>, RES>, result: (RES) -> Unit) = apply{
        val records = readRecords()
        result.invoke(joiner.join(records))
    }

    fun updateRecords(records: (List<RecordParseResult<OUT>>) -> List<RecordParseResult<OUT>> ) = apply {
        this.records = records.invoke(readRecords())
    }

    fun toCsvFile(path: String, nullStr: String = "null", printHeader: Boolean = true, delimiter: String = ";", append: Boolean = false, updateRecords: ((List<RecordParseResult<OUT>>) -> List<RecordParseResult<OUT>>) = {it}) = apply{
        val printer = CsvRecordPrinter<OUT>(nullStr, delimiter, printHeader)
        val file = File(path)
        file.createNewFileIfNotExists()
        if(!append){
            file.writeText("")
        }


        val records = updateRecords(readRecords())
        printer.join(records) {
            file.appendText(it)
        }

        logger.info("CSV is written in ${file.absolutePath}")
    }

    fun toTable(path: String, printHeader: Boolean = true, updateRecords: ((List<RecordParseResult<OUT>>) -> List<RecordParseResult<OUT>>) = {it}) = apply{
        val printer = TextTableRecordPrinter<OUT>(printHeader)
        val file = File(path)
        file.createNewFileIfNotExists()
        val records = updateRecords(readRecords())
        file.writeText(printer.join(records))
        logger.info("Table is written in ${file.absolutePath}")
    }

}