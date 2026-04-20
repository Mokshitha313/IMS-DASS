package com.ims.utils

import com.ims.data.models.Exam
import com.ims.data.models.ExamResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportCsv {
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)

    fun examResultsCsv(
        exam: Exam,
        results: List<ExamResult>,
        generatedAtMillis: Long = System.currentTimeMillis()
    ): String {
        val header = listOf(
            "ReportType",
            "GeneratedAt",
            "ExamId",
            "ExamName",
            "Subject",
            "BatchId",
            "BatchName",
            "ExamDate",
            "MaxMarks",
            "StudentId",
            "StudentName",
            "MarksObtained"
        )

        val rows = results.sortedBy { it.studentId }.map { r ->
            listOf(
                "ExamResults",
                dateFmt.format(Date(generatedAtMillis)),
                exam.id,
                exam.name,
                exam.subjectName,
                exam.batchId,
                exam.batchName,
                exam.date,
                exam.maxMarks.toString(),
                r.studentId,
                r.studentName,
                r.marksObtained?.toString() ?: ""
            )
        }

        return buildString {
            appendLine(header.joinToString(",") { it.csvEscape() })
            rows.forEach { row ->
                appendLine(row.joinToString(",") { it.csvEscape() })
            }
        }
    }
}

private fun String.csvEscape(): String {
    val needsQuotes = any { it == ',' || it == '"' || it == '\n' || it == '\r' }
    if (!needsQuotes) return this
    return "\"" + replace("\"", "\"\"") + "\""
}

