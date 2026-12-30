package org.vib.logs.render.printer

import org.vib.logs.model.RecordParseResult

open class CsvRecordPrinter<IN>(val nullString : String = "null", val delimiter: String = ";", val printHeader: Boolean = true): ARecordContextRenderer<IN, String>() {
    override fun renderTable(table: Table): String {
        val sb = StringBuilder()
        renderTable(table) { it -> sb.append(it) }
        return sb.toString()
    }

    fun renderTable(table: Table, consumer: (String) -> Unit) {
        val header = table.header
        if(printHeader) {
            consumer(joinLine(header))
        }
        for (list in table.records) {
            consumer(joinLine(list))
        }
    }


    private fun joinLine(list: List<Any?>): String{
        return list.joinToString(delimiter){it?.toString() ?: nullString} + "\n"
    }


    fun join(entries: List<RecordParseResult<IN>>, lineConsumer: (String) -> Unit) {
        val table = extractTable(entries)
        renderTable(table, lineConsumer)
    }

}