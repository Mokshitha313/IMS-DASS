package com.ims.util

import com.ims.data.model.Batch
import com.ims.data.model.Exam
import com.ims.data.model.ExamResult
import com.ims.data.model.ExamType
import com.ims.data.model.Student
import com.ims.data.model.User
import com.ims.data.model.UserRole

/**
 * Seed data for initializing the database on first run.
 */
object SeedData {
    val users = listOf(
        User("admin1", "Admin User", "admin@iiit.ac.in", UserRole.ADMIN, "admin123"),
        User("teacher1", "Teacher User", "teacher@iiit.ac.in", UserRole.TEACHER, "teacher123"),
        User("student1", "Student User", "student@iiit.ac.in", UserRole.STUDENT, "student123")
    )

    val batches = listOf(
        Batch("batch_a", "Batch A", "BTECH2025"),
        Batch("batch_b", "Batch B", "MTECH2025")
    )

    val students = listOf(
        Student("IMS-2025-001", "Rahul Sharma", "rahul@iiit.ac.in", "Batch A", "General", "Mr. Sharma", "9876543210"),
        Student("IMS-2025-002", "Priya Patel", "priya@iiit.ac.in", "Batch A", "OBC", "Mr. Patel", "9876543211"),
        Student("IMS-2025-003", "Arjun Singh", "arjun@iiit.ac.in", "Batch A", "SC", "Mr. Singh", "9876543212"),
        Student("IMS-2025-004", "Sneha Reddy", "sneha@iiit.ac.in", "Batch A", "General", "Mr. Reddy", "9876543213"),
        Student("IMS-2025-005", "Karan Mehta", "karan@iiit.ac.in", "Batch A", "General", "Mr. Mehta", "9876543214"),
        Student("IMS-2025-006", "Ananya Iyer", "ananya@iiit.ac.in", "Batch B", "General", "Mr. Iyer", "9876543215"),
        Student("IMS-2025-007", "Vikram Nair", "vikram@iiit.ac.in", "Batch B", "OBC", "Mr. Nair", "9876543216"),
        Student("IMS-2025-008", "Pooja Gupta", "pooja@iiit.ac.in", "Batch B", "General", "Mr. Gupta", "9876543217")
    )

    val exams = listOf(
        Exam("exam_1", "Mid Semester - Mathematics", "Mathematics", "Batch A", "10 May 2025", 100, ExamType.MARKS),
        Exam("exam_2", "Unit Test - Physics", "Physics", "Batch B", "12 May 2025", 50, ExamType.MARKS),
        Exam("exam_3", "Final Exam - CS101", "Computer Science", "Batch A", "20 May 2025", 100, ExamType.GRADE)
    )

    val examResults = listOf(
        ExamResult("res_1", "exam_1", "IMS-2025-001", 85f, "A", "Good"),
        ExamResult("res_2", "exam_1", "IMS-2025-002", 90f, "A+", "Excellent"),
        ExamResult("res_3", "exam_1", "IMS-2025-003", 75f, "B+", "Good"),
        ExamResult("res_4", "exam_1", "IMS-2025-004", 95f, "A+", "Outstanding"),
        ExamResult("res_5", "exam_1", "IMS-2025-005", 60f, "B", "Average"),
        ExamResult("res_6", "exam_2", "IMS-2025-006", 45f, "A+", "Excellent"),
        ExamResult("res_7", "exam_2", "IMS-2025-007", 35f, "B+", "Good"),
        ExamResult("res_8", "exam_2", "IMS-2025-008", 40f, "A", "Very Good")
    )
}
