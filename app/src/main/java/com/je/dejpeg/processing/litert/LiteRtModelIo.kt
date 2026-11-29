/*
 * SPDX-FileCopyrightText: 2025 - 2026 dryerlint <https://codeberg.org/dryerlint>
 * SPDX-License-Identifier: GNU Affero General Public License v3.0 or later
 */

@file:Suppress("SpellCheckingInspection")

package com.je.dejpeg.processing.litert

import com.google.ai.edge.litert.CompiledModel
import com.google.ai.edge.litert.TensorBuffer
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

internal val IMAGE_CHANNELS = setOf(1, 3)
internal val OUTPUT_CHANNELS = setOf(1, 2, 3)

internal class TfliteTensor(val name: String, val dims: IntArray) {
    val elementCount: Int get() = dims.fold(1) { acc, dim -> acc * dim }
    val isDynamic: Boolean get() = dims.any { it <= 0 }
}

internal class TfliteSignatureIo(
    val imageInputName: String,
    val imageInputDims: IntArray,
    val scalarInputNames: List<String>,
    val inputNames: List<String>,
    val imageOutputName: String,
    val imageOutputDims: IntArray,
    val outputNames: List<String>,
) {
    val isNchw: Boolean
        get() = imageInputDims.size == 4 &&
                imageInputDims[3] !in IMAGE_CHANNELS &&
                imageInputDims[1] in IMAGE_CHANNELS
    val imageInputChannels: Int get() = if (isNchw) imageInputDims[1] else imageInputDims[3]
    val modelW: Int get() = if (isNchw) imageInputDims[3] else imageInputDims[2]
    val modelH: Int get() = if (isNchw) imageInputDims[2] else imageInputDims[1]
}

internal object TfliteMetadataReader {

    fun read(modelPath: String): TfliteSignatureIo {
        val file = File(modelPath)
        require(file.isFile) { "Model file not found: $modelPath" }
        FileChannel.open(file.toPath(), StandardOpenOption.READ).use { channel ->
            val buffer = channel.map(FileChannel.MapMode.READ_ONLY, 0, channel.size())
                .order(ByteOrder.LITTLE_ENDIAN)
            return parse(buffer)
        }
    }

    private fun parse(buffer: ByteBuffer): TfliteSignatureIo {
        val model = buffer.getInt(0)
        val subgraphs = vector(buffer, model, MODEL_SUBGRAPHS)
            ?: throw IllegalStateException("Model has no subgraphs")
        if (vectorLength(buffer, subgraphs) == 0) {
            throw IllegalStateException("Model has no subgraphs")
        }
        val subgraphTables =
            (0 until vectorLength(buffer, subgraphs)).map { vectorTable(buffer, subgraphs, it) }

        val signatures = vector(buffer, model, MODEL_SIGNATURE_DEFS)
        val signatureCount = signatures?.let { vectorLength(buffer, it) } ?: 0
        return if (signatureCount > 0) {
            val signatureTables =
                (0 until signatureCount).map { vectorTable(buffer, signatures!!, it) }
            val signature = signatureTables.firstOrNull {
                string(buffer, it, SIGNATURE_KEY) == DEFAULT_SIGNATURE_KEY
            } ?: signatureTables.first()
            val subgraphIndex = intField(buffer, signature, SIGNATURE_SUBGRAPH_INDEX, 0)
            val subgraph = subgraphTables.getOrNull(subgraphIndex)
                ?: throw IllegalStateException("Signature points at missing subgraph $subgraphIndex")
            val tensors = readTensors(buffer, subgraph)
            select(
                inputs = readTensorMaps(buffer, signature, SIGNATURE_INPUTS, tensors),
                outputs = readTensorMaps(buffer, signature, SIGNATURE_OUTPUTS, tensors),
            )
        } else {
            val subgraph = subgraphTables.first()
            val tensors = readTensors(buffer, subgraph)
            select(
                inputs = subgraphTensorList(buffer, subgraph, SUBGRAPH_INPUTS, tensors),
                outputs = subgraphTensorList(buffer, subgraph, SUBGRAPH_OUTPUTS, tensors),
            )
        }
    }

    private fun select(inputs: List<TfliteTensor>, outputs: List<TfliteTensor>): TfliteSignatureIo {
        val imageInput = inputs.firstOrNull { tensor ->
            tensor.dims.size == 4 &&
                    (tensor.dims[3] in IMAGE_CHANNELS || tensor.dims[1] in IMAGE_CHANNELS)
        } ?: throw IllegalStateException(
            "No 4D RGB or grayscale input in model signature. Inputs: ${describe(inputs)}"
        )
        if (imageInput.isDynamic) {
            throw IllegalStateException(
                "Input '${imageInput.name}' has dynamic shape ${imageInput.dims.joinToString("x")}; " + "re-export with fixed tile dimensions"
            )
        }
        val scalarInputs = inputs.filter { it.name != imageInput.name && it.elementCount == 1 }
        val unsupported = inputs.filter {
            it.name != imageInput.name && it.elementCount != 1
        }
        if (unsupported.isNotEmpty()) {
            throw IllegalStateException(
                "Unsupported extra model inputs: ${describe(unsupported)}"
            )
        }

        val imageOutput = outputs.firstOrNull { tensor ->
            tensor.dims.size == 4 && (tensor.dims[1] in OUTPUT_CHANNELS || tensor.dims[3] in OUTPUT_CHANNELS)
        } ?: throw IllegalStateException(
            "No 4D 1/2/3-channel output in model signature. Outputs: ${describe(outputs)}"
        )
        if (imageOutput.isDynamic) {
            throw IllegalStateException(
                "Output '${imageOutput.name}' has dynamic shape " + imageOutput.dims.joinToString("x")
            )
        }

        val outputNames = outputs.map { it.name }.filter { it.isNotBlank() }
        if (outputNames.isEmpty()) {
            throw IllegalStateException("Model signature has no named outputs")
        }

        return TfliteSignatureIo(
            imageInputName = imageInput.name,
            imageInputDims = imageInput.dims,
            scalarInputNames = scalarInputs.map { it.name },
            inputNames = inputs.map { it.name }.filter { it.isNotBlank() },
            imageOutputName = imageOutput.name,
            imageOutputDims = imageOutput.dims,
            outputNames = outputNames,
        )
    }

    private fun describe(tensors: List<TfliteTensor>): String = tensors.joinToString { tensor ->
        "'${tensor.name}' ${tensor.dims.joinToString("x")}"
    }

    private fun readTensors(buffer: ByteBuffer, subgraph: Int): List<TfliteTensor> {
        val tensors = vector(buffer, subgraph, SUBGRAPH_TENSORS) ?: return emptyList()
        return (0 until vectorLength(buffer, tensors)).map { index ->
            val table = vectorTable(buffer, tensors, index)
            val shape = vector(buffer, table, TENSOR_SHAPE)
            val dims = if (shape == null) {
                IntArray(0)
            } else {
                IntArray(vectorLength(buffer, shape)) { vectorInt(buffer, shape, it) }
            }
            TfliteTensor(string(buffer, table, TENSOR_NAME) ?: "", dims)
        }
    }

    private fun readTensorMaps(
        buffer: ByteBuffer,
        signature: Int,
        fieldId: Int,
        tensors: List<TfliteTensor>,
    ): List<TfliteTensor> {
        val maps = vector(buffer, signature, fieldId) ?: return emptyList()
        return (0 until vectorLength(buffer, maps)).map { index ->
            val map = vectorTable(buffer, maps, index)
            val alias = string(buffer, map, TENSOR_MAP_NAME)
                ?: throw IllegalStateException("Signature tensor map without a name")
            val tensorIndex = intField(buffer, map, TENSOR_MAP_INDEX, 0)
            val tensor = tensors.getOrNull(tensorIndex) ?: throw IllegalStateException(
                "Signature tensor '$alias' points at missing tensor $tensorIndex"
            )
            TfliteTensor(alias, tensor.dims)
        }
    }

    private fun subgraphTensorList(
        buffer: ByteBuffer,
        subgraph: Int,
        fieldId: Int,
        tensors: List<TfliteTensor>,
    ): List<TfliteTensor> {
        val indices = vector(buffer, subgraph, fieldId) ?: return emptyList()
        return (0 until vectorLength(buffer, indices)).mapNotNull { index ->
            val tensorIndex = vectorInt(buffer, indices, index)
            tensors.getOrNull(tensorIndex)?.takeIf { it.name.isNotBlank() }
        }
    }

    private fun field(buffer: ByteBuffer, table: Int, fieldId: Int): Int {
        val vtable = table - buffer.getInt(table)
        val vtableSize = buffer.getShort(vtable).toInt() and 0xFFFF
        val slot = 4 + fieldId * 2
        if (slot >= vtableSize) return 0
        val offset = buffer.getShort(vtable + slot).toInt() and 0xFFFF
        return if (offset == 0) 0 else table + offset
    }

    private fun intField(buffer: ByteBuffer, table: Int, fieldId: Int, default: Int): Int {
        val position = field(buffer, table, fieldId)
        return if (position == 0) default else buffer.getInt(position)
    }

    private fun string(buffer: ByteBuffer, table: Int, fieldId: Int): String? {
        val position = field(buffer, table, fieldId)
        if (position == 0) return null
        val start = position + buffer.getInt(position)
        val length = buffer.getInt(start)
        val bytes = ByteArray(length)
        val slice = buffer.duplicate()
        slice.position(start + 4)
        slice.get(bytes)
        return String(bytes, Charsets.UTF_8)
    }

    private fun vector(buffer: ByteBuffer, table: Int, fieldId: Int): Int? {
        val position = field(buffer, table, fieldId)
        return if (position == 0) null else position + buffer.getInt(position)
    }

    private fun vectorLength(buffer: ByteBuffer, vector: Int): Int = buffer.getInt(vector)

    private fun vectorTable(buffer: ByteBuffer, vector: Int, index: Int): Int {
        val element = vector + 4 + index * 4
        return element + buffer.getInt(element)
    }

    private fun vectorInt(buffer: ByteBuffer, vector: Int, index: Int): Int =
        buffer.getInt(vector + 4 + index * 4)

    private const val MODEL_SUBGRAPHS = 2
    private const val MODEL_SIGNATURE_DEFS = 7

    private const val SUBGRAPH_TENSORS = 0
    private const val SUBGRAPH_INPUTS = 1
    private const val SUBGRAPH_OUTPUTS = 2

    private const val TENSOR_SHAPE = 0
    private const val TENSOR_NAME = 3

    private const val SIGNATURE_INPUTS = 0
    private const val SIGNATURE_OUTPUTS = 1
    private const val SIGNATURE_KEY = 2
    private const val SIGNATURE_SUBGRAPH_INDEX = 4

    private const val TENSOR_MAP_NAME = 0
    private const val TENSOR_MAP_INDEX = 1

    private const val DEFAULT_SIGNATURE_KEY = "serving_default"
}

internal class LiteRtIoBuffers(model: CompiledModel, private val io: TfliteSignatureIo) :
    AutoCloseable {
    private val inputs: Map<String, TensorBuffer> =
        io.inputNames.associateWith { model.createInputBuffer(it) }

    private val outputs: Map<String, TensorBuffer> =
        io.outputNames.associateWith { model.createOutputBuffer(it) }

    private val imageOutput: TensorBuffer = outputs.getValue(io.imageOutputName)

    fun writeImage(data: FloatArray) {
        inputs.getValue(io.imageInputName).writeFloat(data)
    }

    fun writeStrength(value: Float) {
        io.scalarInputNames.forEach { inputs.getValue(it).writeFloat(floatArrayOf(value)) }
    }

    fun run(model: CompiledModel) {
        model.run(inputs, outputs)
    }

    fun readOutput(): FloatArray = imageOutput.readFloat()

    override fun close() {
        inputs.values.forEach { runCatching { it.close() } }
        outputs.values.forEach { runCatching { it.close() } }
    }
}
