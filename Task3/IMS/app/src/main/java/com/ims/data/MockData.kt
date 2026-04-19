package com.ims.data

import com.ims.data.models.*

object MockData {

    val batches = listOf(
        Batch("batchA", "Batch A"),
        Batch("batchB", "Batch B")
    )

    val users = listOf(
        User("u1", "Admin User", "admin@ims.edu", "admin123", UserRole.ADMIN),
        User("u2", "Teacher", "teacher@ims.edu", "teacher123", UserRole.TEACHER),
        User("u3", "Rahul Sharma", "rahul@ims.edu", "student123", UserRole.STUDENT)
    )

    val students = listOf(
        Student("IMS-2025-001", "Rahul Sharma", "batchA", "General", "Active", "rahul@ims.edu", "9876543210", "Mr. Sharma", "Hyderabad", "Class 10 - CBSE"),
        Student("IMS-2025-002", "Priya Patel", "batchA", "OBC", "Active", "priya@ims.edu", "9876543211", "Mr. Patel", "Mumbai", "Class 10 - CBSE"),
        Student("IMS-2025-003", "Arjun Singh", "batchA", "SC", "Active", "arjun@ims.edu", "9876543212", "Mr. Singh", "Delhi", "Class 10 - CBSE"),
        Student("IMS-2025-004", "Sneha Reddy", "batchA", "General", "Active", "sneha@ims.edu", "9876543213", "Mrs. Reddy", "Hyderabad", "Class 10 - State Board"),
        Student("IMS-2025-005", "Karan Mehta", "batchA", "General", "Active", "karan@ims.edu", "9876543214", "Mr. Mehta", "Pune", "Class 10 - CBSE"),
        Student("IMS-2025-006", "Ananya Iyer", "batchB", "General", "Active", "ananya@ims.edu", "9876543215", "Mr. Iyer", "Chennai", "Class 10 - CBSE"),
        Student("IMS-2025-007", "Vikram Nair", "batchB", "OBC", "Active", "vikram@ims.edu", "9876543216", "Mr. Nair", "Kerala", "Class 10 - State Board"),
        Student("IMS-2025-008", "Meera Joshi", "batchB", "General", "Former", "meera@ims.edu", "9876543217", "Mr. Joshi", "Jaipur", "Class 10 - CBSE")
    )

    val exams = listOf(
        Exam("e1", "Mid Semester - Mathematics", "s1", "Mathematics", "batchA", "Batch A", "10 May 2025", 100, "Mid Semester"),
        Exam("e2", "Unit Test - Physics", "s2", "Physics", "batchB", "Batch B", "12 May 2025", 50, "Unit Test"),
        Exam("e3", "Final Exam - CS101", "s3", "Computer Science", "batchA", "Batch A", "20 May 2025", 100, "Final Exam"),
        Exam("e4", "Mid Semester - Chemistry", "s4", "Chemistry", "batchB", "Batch B", "15 May 2025", 75, "Mid Semester"),
        Exam("e5", "Unit Test - English", "s5", "English", "batchA", "Batch A", "08 Apr 2025", 50, "Unit Test")
    )

    // Pre-filled results for exam e5 (completed), rest have some nulls
    val examResults = mutableListOf(
        ExamResult("e5", "IMS-2025-001", "Rahul Sharma", 42, 50),
        ExamResult("e5", "IMS-2025-002", "Priya Patel", 38, 50),
        ExamResult("e5", "IMS-2025-003", "Arjun Singh", 45, 50),
        ExamResult("e5", "IMS-2025-004", "Sneha Reddy", 30, 50),
        ExamResult("e5", "IMS-2025-005", "Karan Mehta", 48, 50),
        ExamResult("e1", "IMS-2025-001", "Rahul Sharma", null, 100),
        ExamResult("e1", "IMS-2025-002", "Priya Patel", null, 100),
        ExamResult("e1", "IMS-2025-003", "Arjun Singh", null, 100),
        ExamResult("e1", "IMS-2025-004", "Sneha Reddy", null, 100),
        ExamResult("e1", "IMS-2025-005", "Karan Mehta", null, 100),
        ExamResult("e2", "IMS-2025-006", "Ananya Iyer", null, 50),
        ExamResult("e2", "IMS-2025-007", "Vikram Nair", null, 50),
        ExamResult("e3", "IMS-2025-001", "Rahul Sharma", null, 100),
        ExamResult("e3", "IMS-2025-002", "Priya Patel", null, 100),
        ExamResult("e3", "IMS-2025-003", "Arjun Singh", null, 100),
        ExamResult("e3", "IMS-2025-004", "Sneha Reddy", null, 100),
        ExamResult("e3", "IMS-2025-005", "Karan Mehta", null, 100),
        ExamResult("e4", "IMS-2025-006", "Ananya Iyer", null, 75),
        ExamResult("e4", "IMS-2025-007", "Vikram Nair", null, 75)
    )

    val announcements = listOf(
        Announcement("a1", "Mid Semester Exams scheduled for May 10", "Please check the timetable module for details.", "May 01"),
        Announcement("a2", "Holiday Notice: Eid-ul-Fitr", "Institute will remain closed on May 03.", "Apr 28"),
        Announcement("a3", "New Batch Registration Open", "Registrations for Batch C are now open. Contact admin for details.", "Apr 25")
    )
}
