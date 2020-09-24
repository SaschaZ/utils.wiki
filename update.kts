#!/usr/bin/env kscript
@file:CompilerOpts("-jvm-target 1.8")
@file:DependsOnMaven("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.3.9")
@file:DependsOnMaven("io.ktor:ktor-client-apache:1.3.0")
@file:DependsOnMaven("io.ktor:ktor-client-gson:1.3.0")
@file:DependsOnMaven("dev.zieger.utils:core:2.2.22")
@file:MavenRepository("jitpack", "https://jitpack.io")
@file:Suppress("MemberVisibilityCanBePrivate")

import Update.Link.Companion.GIT_SOURCE_ROOT
import dev.zieger.utils.coroutines.runCommand
import dev.zieger.utils.misc.catch
import dev.zieger.utils.misc.nullWhen
import dev.zieger.utils.misc.runEach
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.exitProcess

fun showHelp() {
    println(
            """
Parameter | Function
----------------------------------------
-b X      | Link to sources in branch X.

Example      | Description
-----------------------------------------------------------------------
-b BETA-1    | Update documentation linked to sources in branch BETA-1.
    """
    )
}

runBlocking {
    if ("--help" in args) {
        showHelp()
        exitProcess(0)
    }

    val branch = args.indexOfFirst { "b" in it }.nullWhen { it < 0}?.let { args[it + 1] } ?: "master"
    println("update documentation for branch $branch ...")

    catch(Unit, logStackTrace = false, printStackTrace = false, onCatch = {
        System.err.println(it)
    }, onFinally = { runBlocking { "rm -rf /tmp/utils".runCommand() } }) {
        "git clone git@github.com:SaschaZ/utils.git -b $branch".runCommand(File("/tmp"))
        existingLinks().update { updateLink(it, branch) }
    }
    exitProcess(0)
}

fun updateLink(link: Link, branch: String): Link {
    println(link)
    val fileText = link.file(File("/tmp")).readText(Charsets.UTF_8)
    val toFind = """(/\*\*[\W\w]+\*/\n)?(suspend )?(open )?(private |internal |protected |inline )?(var|val|fun|object|interface|typealias|((data|enum|sealed) )?class) ([a-zA-Z0-9<>?: ]+ )?([a-zA-Z0-9.]+.)?${link.className}"""
            .toRegex().findAll(fileText).firstOrNull()?.groupValues?.firstOrNull()
            ?: throw LinkNotFoundException("$link\n$fileText")
    println("toFind: $toFind")
    val newLineNumber = fileText.substringBefore(toFind).lines().size
    println("newLineNumber: $newLineNumber")
    return link.apply {
        lineNumber = newLineNumber
        this.branch = branch
    }
}

data class LinkNotFoundException(val name: String) : Throwable()
data class ClassNotFoundException(val name: String) : Throwable()

fun existingLinks(): Map<File, List<Link>> {
    return files().runEach {
        this to """\[<u>`([a-zA-Z0-9-_.]+)`</u>]\($GIT_SOURCE_ROOT/([a-zA-Z0-9_\-.]+)/([a-zA-Z0-9_\-.]+)/([a-zA-Z0-9/\-_.]+)\.kt#?L?([0-9]*)\)""".toRegex()
                .findAll(readText(Charsets.UTF_8)).toLinks()
    }.toMap()
}

class Link private constructor(val className: String,
                               val path: String,
                               var lineNumber: Int,
                               val module: String,
                               var branch: String) {

    constructor(result: MatchResult) :
            this(result.groupValues[1], result.groupValues[4], result.groupValues[5].toInt(), result.groupValues[3], result.groupValues[2])

    init {
        println("new link:\n\tclassName: $className\n\tpath: $path\n\tlineNumber: $lineNumber\n\tmodule: $module\n\tbranch: $branch")
    }

    val original: String = toString()
    val fileName: String = path.split("/").last()

    fun file(root: File): File {
        val file = File(root.absolutePath + "/utils/$module/$path.kt")
        if (file.exists()) return file

        val sameName = root.files.firstOrNull { it.name == "$fileName.kt" }
        if (sameName?.exists() == true) return sameName

        throw ClassNotFoundException(className)
    }

    override fun toString(): String = "[<u>`$className`</u>](${gitSourceRoot(branch, module)}$path.kt#L$lineNumber)"

    companion object {
        const val MODULE = "core"
        const val BRANCH = "master"
        const val GIT_SOURCE_ROOT = "https://github.com/SaschaZ/utils/blob"

        fun gitSourceRoot(branch: String = BRANCH, module: String = MODULE) = "$GIT_SOURCE_ROOT/$branch/$module/"
    }
}

fun Sequence<MatchResult>.toLinks(): List<Link> = map { Link(it) }.toList()

fun Map<File, List<Link>>.update(transform: (Link) -> Link) {
    flatMap { (file, links) -> links.map { link -> file to link } }
            .groupBy { (_, link) -> link }
            .map { (link, files) -> transform(link) to files.map { (file, _) -> file } }
            .forEach { (link, files) ->
                files.runEach {
                    println("replacing ${link.original} in $this with $link")
                    writeText(readText(Charsets.UTF_8).replace(link.original, "$link"), Charsets.UTF_8)
                }
            }
}

fun files(): List<File> = File(".").files

val File.files: List<File>
    get() = listFiles()?.flatMap {
        when {
            it.isDirectory -> it.files
            else -> listOf(it)
        }
    } ?: emptyList()
