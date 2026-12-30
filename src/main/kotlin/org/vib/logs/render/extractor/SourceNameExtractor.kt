package org.vib.logs.render.extractor

import org.vib.logs.model.DataSource
import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.toolbox.ignoreException
import java.nio.file.Path
import java.nio.file.Paths

class SourceNameExtractor(sources: List<DataSource>): RecordAnnotator<Any>(Any::class.java) {

    private val pathMap: Map<String, String>

    init {
        val ids = sources.map { it.id }
        val sourcesWithPathes = sources.filter { ignoreException {  Paths.get(it.id) } != null }
        val pathes = sourcesWithPathes.map { it.id }
        val fixedPathes = relativizeToFirstParent(pathes)
        pathMap = sources.associate {
            if(pathes.contains(it.id)){
                it.id to fixedPathes[pathes.indexOf(it.id)]
            }
            else{
                it.id to it.id
            }
        }
    }

    fun relativizeToFirstParent(paths: List<String>): List<String> {
        if (paths.isEmpty()) return emptyList()

        val pathObjs = paths.map { Paths.get(it) }

        val commonParent = pathObjs
            .map { it.parent }
            .reduce { acc, p -> commonPrefix(acc, p) }

        return pathObjs.map { commonParent.relativize(it).toString() }
    }

    private fun commonPrefix(a: Path, b: Path): Path {
        require(a.root == b.root) { "Paths must share the same root: $a vs $b" }

        val minLen = minOf(a.nameCount, b.nameCount)
        var i = 0
        while (i < minLen && a.getName(i) == b.getName(i)) i++

        var result = a.root ?: Paths.get("")
        for (j in 0 until i) result = result.resolve(a.getName(j))
        return result
    }

    override fun annotate(
        input: Any,
        context: PipelineExecutionContext
    ): Map<String, Any?> {
        val source = context.streamContext["sourceId"]?.toString() ?: return emptyMap()
        val newSource = pathMap[source]
        return mapOf(
            "sourceId" to newSource,
        )
    }


}