package org.vib.logs.render.printer

import org.vib.toolbox.table.TablePrinter

class TextTableRecordPrinter<IN>( val printHeader: Boolean = true): ARecordContextRenderer<IN, String>() {
    override fun renderTable(table: Table): String {
       return TablePrinter.printTableWithLegend(table.records, printHeader = printHeader) {
                it -> it.mapIndexed { index, any -> table.header[index] to any }.associate { it }
        }
    }

}