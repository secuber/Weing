package org.weing.wire

import com.squareup.wire.schema.*
import okio.Path
import okio.Path.Companion.toPath
import java.lang.UnsupportedOperationException
import java.nio.charset.Charset

/**
 * Iterate over all generated kotlin files and inline replace calls to countNonNull with calls to
 * a 'to be defined' where the proto is used implementation of 'countNonDefa' (short for countNonDefault).
 * This code runs as part of wire compilation via the gradle plugin system.
 *
 * To make the replacement easier, the new name is the same number of bytes as the old to allow using a
 * seeking read/write file descriptor to making the updates.
 *
 * The algorithm for searching/replacing is basic and could be optimized if necessary for faster build times.
 * 这段代码是用来在wire库的生成的Kotlin代码中，将所有的countNonNull的调用替换为countNonDefa（或可能是countNonDefault的一个错误字串）。这个代码作为wire库编译的一部分，通过Gradle的插件系统执行。
 *
 * 这个插件的作用是，在生成的代码中，将一种统计非空值的函数名替换为另一种具有相似长度的函数名。这样做的目的是为了让替换操作更容易进行，因为新的函数名和旧的函数名长度相同，所以可以使用一个简单的阅读/写入文件描述符来执行更新操作。
 *
 * 具体来说，这是一个自定义的SchemaHandler，它在生成的Kotlin文件的每一处找到countNonNull字符串，并将其替换为countNonDefa。这个处理过程是通过遍历文件系统中的文件，打开每个Kotlin文件，然后通过循环查找每一个可能的匹配点来完成的。当找到匹配点时，这个处理过程将原字符串替换为新的字符串，并更新文件指针到新的位置。
 *
 * 这样做的好处是可以减少代码的维护成本，因为生成的代码可能在后续的版本中被更新，导致countNonNull被替换为不同的实现。这样，这个插件可以确保所有的调用都指向最新的实现。这个处理过程是Gradle插件的一部分，这意味着可以使用Gradle来管理项目的构建过程，并自动执行这个处理过程。
 */
class Handler : SchemaHandler() {

  companion object {
    private val CHECK_FUNCTION = "countNonNull".encodeToByteArray()
    private val REPLACEMENT    = "countNonDefa".encodeToByteArray()
  }

  override fun handle(schema: Schema, context: Context) {
    context.fileSystem
      .listRecursively(context.outDirectory)
      .filter { it.name.endsWith("kt") }
      .forEach { path: Path ->
        val readInput = ByteArray(CHECK_FUNCTION.size)
        context.fileSystem.openReadWrite(path, mustCreate = false, mustExist = true).use {
          var fileOffset = 0L

          var read = it.read(fileOffset = fileOffset, array = readInput, arrayOffset = 0, byteCount = readInput.size)
          while (read >= 0) {
            if (readInput.contentEquals(CHECK_FUNCTION)) {
              it.write(fileOffset = fileOffset, array = REPLACEMENT, arrayOffset = 0, byteCount = REPLACEMENT.size)
              fileOffset += REPLACEMENT.size
            } else {
              fileOffset++
            }
            read = it.read(fileOffset = fileOffset, array = readInput, arrayOffset = 0, byteCount = readInput.size)
          }
        }
      }
  }

  override fun handle(extend: Extend, field: Field, context: Context): Path = throw UnsupportedOperationException()

  override fun handle(service: Service, context: Context): List<Path> = throw UnsupportedOperationException()

  override fun handle(type: Type, context: Context): Path = throw UnsupportedOperationException()
}
