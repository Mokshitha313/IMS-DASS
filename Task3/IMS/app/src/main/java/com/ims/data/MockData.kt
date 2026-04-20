package com.ims.data

import com.ims.data.models.*

object MockData {

    val batches = listOf(
        Batch("CSE", "CSE"), Batch("CSD", "CSD"), Batch("ECE", "ECE"),
        Batch("ECD", "ECD"), Batch("CHD", "CHD"), Batch("CND", "CND"),
        Batch("CLD", "CLD"), Batch("CGD", "CGD")
    )

    val courses = listOf("DASS", "Science", "IHS", "OSN", "PNS", "MDL")
    val examTypes = listOf("Mid Semester", "End Semester", "Quiz 1", "Quiz 2")
    val timeSlots = listOf(
        "08:00 AM - 09:00 AM",
        "09:00 AM - 10:00 AM",
        "10:00 AM - 11:00 AM",
        "11:00 AM - 12:00 PM",
        "12:00 PM - 01:00 PM",
        "02:00 PM - 03:00 PM",
        "03:00 PM - 04:00 PM",
        "04:00 PM - 05:00 PM"
    )

    val users = listOf(
        User("u1", "Admin User", "admin@ims.edu", "admin123", UserRole.ADMIN),
        User("u2", "Teacher", "teacher@ims.edu", "teacher123", UserRole.TEACHER),
        User("u3", "Rahul Sharma", "rahul@students.iiit.ac.in", "student123", UserRole.STUDENT)
    )

    val students = listOf(
        Student("2024101001", "Rahul Sharma", "CSE", "Active",
            "rahul.sharma@students.iiit.ac.in", "9876543210",
            "Mr. Sharma", "", "Hyderabad", "Class 12 - CBSE", FeeStatus.PAID),
        Student("2024101002", "Priya Patel", "CSE", "Active",
            "priya.patel@students.iiit.ac.in", "9876543211",
            "Mr. Patel", "", "Mumbai", "Class 12 - CBSE", FeeStatus.PARTIAL),
        Student("2024101003", "Arjun Singh", "CSD", "Active",
            "arjun.singh@students.iiit.ac.in", "9876543212",
            "Mr. Singh", "", "Delhi", "Class 12 - CBSE", FeeStatus.PENDING),
        Student("2024101004", "Sneha Reddy", "CSD", "Active",
            "sneha.reddy@students.iiit.ac.in", "9876543213",
            "Mrs. Reddy", "", "Hyderabad", "Class 12 - State Board", FeeStatus.PAID),
        Student("2024102001", "Karan Mehta", "ECE", "Active",
            "karan.mehta@students.iiit.ac.in", "9876543214",
            "Mr. Mehta", "", "Pune", "Class 12 - CBSE", FeeStatus.WAIVED),
        Student("2024102002", "Ananya Iyer", "ECE", "Active",
            "ananya.iyer@students.iiit.ac.in", "9876543215",
            "Mr. Iyer", "", "Chennai", "Class 12 - CBSE", FeeStatus.PAID),
        Student("2024102003", "Vikram Nair", "ECD", "Active",
            "vikram.nair@students.iiit.ac.in", "9876543216",
            "Mr. Nair", "", "Kerala", "Class 12 - State Board", FeeStatus.PARTIAL),
        Student("2024103001", "Meera Joshi", "CHD", "Active",
            "meera.joshi@students.iiit.ac.in", "9876543217",
            "Mr. Joshi", "", "Jaipur", "Class 12 - CBSE", FeeStatus.PENDING),
        Student("2024104001", "Aditya Kumar", "CND", "Former",
            "aditya.kumar@students.iiit.ac.in", "9876543218",
            "Mr. Kumar", "", "Bangalore", "Class 12 - CBSE", FeeStatus.WAIVED)
    )

    val admissionForms = listOf(
        AdmissionForm(
            formId = "AF-2026-001",
            customFields = listOf(
                FormField("ff1", "Student Full Name", "Text", "", true),
                FormField("ff2", "Date of Birth", "Date", "", true),
                FormField("ff3", "Parent Contact", "Phone", "", true)
            ),
            isActive = true
        ),
        AdmissionForm(
            formId = "AF-2026-002",
            customFields = listOf(
                FormField("ff4", "Applicant Email", "Email", "", true),
                FormField("ff5", "Previous School", "Text", "", false),
                FormField("ff6", "Entrance Score", "Number", "", false)
            ),
            isActive = true
        )
    )

    val exams = listOf(
        Exam("e1", "Mid Semester - Mathematics", "s1", "Mathematics",
            "CSE", "CSE", "10 Mar 2025", 100, "Mid Semester",
            "10:00 AM", "11:00 AM", "All Students"),
        Exam("e2", "Quiz 1 - Physics", "s2", "Physics",
            "ECE", "ECE", "12 Feb 2025", 25, "Quiz 1",
            "09:00 AM", "09:30 AM", "Re-exam Only"),
        Exam("e3", "End Semester - CS101", "s3", "Computer Science",
            "CSE", "CSE", "20 Jan 2025", 100, "End Semester",
            "02:00 PM", "05:00 PM", "All Students"),
        Exam("e4", "Quiz 2 - Chemistry", "s4", "Chemistry",
            "CSD", "CSD", "15 Feb 2025", 25, "Quiz 2",
            "11:00 AM", "11:30 AM", "Makeup Exam"),
        Exam("e5", "Mid Semester - English", "s5", "English",
            "CSE", "CSE", "08 Jan 2025", 50, "Mid Semester",
            "08:00 AM", "09:30 AM", "All Students")
    )

    val examResults = mutableListOf(
        ExamResult("e5", "2024101001", "Rahul Sharma", 42, 50),
        ExamResult("e5", "2024101002", "Priya Patel", 38, 50),
        ExamResult("e5", "2024101003", "Arjun Singh", 45, 50),
        ExamResult("e1", "2024101001", "Rahul Sharma", null, 100),
        ExamResult("e1", "2024101002", "Priya Patel", null, 100),
        ExamResult("e1", "2024101003", "Arjun Singh", null, 100),
        ExamResult("e2", "2024102001", "Karan Mehta", null, 25),
        ExamResult("e2", "2024102002", "Ananya Iyer", null, 25),
        ExamResult("e3", "2024101001", "Rahul Sharma", null, 100),
        ExamResult("e3", "2024101002", "Priya Patel", null, 100),
        ExamResult("e4", "2024101003", "Arjun Singh", null, 25),
        ExamResult("e4", "2024101004", "Sneha Reddy", null, 25)
    )

    val announcements = listOf(
        Announcement("a1", "Mid Semester Exams scheduled for May 10",
            "Please check the timetable for details.", "May 01"),
        Announcement("a2", "Holiday Notice: Eid-ul-Fitr",
            "Institute will remain closed on May 03.", "Apr 28"),
        Announcement("a3", "New Batch Registration Open",
            "Registrations for new batches are now open.", "Apr 25")
    )
}
