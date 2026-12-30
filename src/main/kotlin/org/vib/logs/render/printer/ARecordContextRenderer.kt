package org.vib.logs.render.printer

import org.vib.logs.model.RecordParseResult
import org.vib.logs.render.extractor.ColumnsExtractor
import org.vib.toolbox.listrender.IListJoiner

abstract class ARecordContextRenderer<IN, OUT>(): IListJoiner<RecordParseResult<IN>, OUT> {

    data class Table(val header: List<String>, val records: List<List<Any?>>)

    private fun createRow(header: List<String>, columns: Map<String, Any?>): List<Any?> {
        return header.map { columns[it] }
    }

    private fun collectHeader(entries: List<RecordParseResult<IN>>): List<String>{
        val header = mutableListOf<String>()

        if(entries.isEmpty()) return header;

        val first = entries.first()

        val expectedHeader = first.context.streamContext[ColumnsExtractor.COLUMN_HEADER] as List<String>
        var anyIndex = expectedHeader.indexOf(ColumnsExtractor.ANY_COLUMN);

        header.addAll(expectedHeader)
        header.remove(ColumnsExtractor.ANY_COLUMN)

        for (result in entries) {
            val recordHeader = getColumms(result).keys.toMutableList()
            val unknownHeader = recordHeader.filter { !header.contains(it) }
            if(unknownHeader.isEmpty()) continue;
            if(anyIndex != -1){
                header.addAll(anyIndex, unknownHeader)
                anyIndex += unknownHeader.size
            }
            else{
                header.addAll(unknownHeader)
            }

        }

        return header
    }

    private fun getColumms(record: RecordParseResult<IN>): Map<String, Any?>{
       return record.context.recordContext[ColumnsExtractor.COLUMNS] as? Map<String, Any?> ?: return mapOf()
    }

    protected open fun extractTable(entries: List<RecordParseResult<IN>>): Table{
        val header = collectHeader(entries)
        val records = entries.map { createRow(header, getColumms(it)) }
        return Table(header, records)
    }


    protected abstract fun renderTable(table: Table): OUT

    override fun join(entries: List<RecordParseResult<IN>>): OUT {
        val table = extractTable(entries)
        return renderTable(table)
    }

}