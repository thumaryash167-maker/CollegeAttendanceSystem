package com.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.model.FeeReceipt;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;

public class PdfReceiptUtil {

    public static byte[] generateFeeReceipt(FeeReceipt r) throws Exception {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        PdfWriter.getInstance(document, baos);

        document.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Font labelFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Font valueFont = new Font(Font.FontFamily.HELVETICA, 12);

        // 🔹 Title
        Paragraph title = new Paragraph("Fee Payment Receipt", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        // 🔹 Table
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setWidths(new int[]{3, 5});

        // 🔹 Same fields as UI (NO LOGIC CHANGE)
        addRow(table, "Student Name", r.getStudentName(), labelFont, valueFont);
        addRow(table, "Roll No", r.getRollNo(), labelFont, valueFont);
        addRow(
            table,
            "Class",
            r.getClassName() + " " + r.getDivisionName(),
            labelFont,
            valueFont
        );
        addRow(table, "Academic Year", r.getAcademicYear(), labelFont, valueFont);
        addRow(table, "Receipt No", r.getReceiptNo(), labelFont, valueFont);
        addRow(table, "Amount Paid", "₹ " + r.getTotalAmount(), labelFont, valueFont);

        // 🔹 Format date ONLY (presentation fix)
        String paidOn = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss")
                .format(r.getPaymentDate());
        addRow(table, "Paid On", paidOn, labelFont, valueFont);

        document.add(table);

        // 🔹 Footer (same text)
        document.add(new Paragraph(
                "\n\nThis is a system generated receipt.\nCollege Management",
                valueFont
        ));

        document.close();
        return baos.toByteArray();
    }

    // ✅ Helper (no change)
    private static void addRow(
            PdfPTable table,
            String label,
            String value,
            Font labelFont,
            Font valueFont
    ) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, labelFont));
        c1.setBorder(Rectangle.NO_BORDER);
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(value, valueFont));
        c2.setBorder(Rectangle.NO_BORDER);
        table.addCell(c2);
    }
}
