package com.oceanview.servlet;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.oceanview.model.Reservation;
import com.oceanview.service.ReservationService;
import com.oceanview.util.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;

@WebServlet("/api/bill/*")
public class BillServlet extends HttpServlet {

    private ReservationService reservationService = new ReservationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            ResponseUtil.sendError(response, "Unauthorized"); return;
        }
        String path = request.getPathInfo();
        String resNo = path != null ? path.substring(1) : request.getParameter("resNo");
        if (resNo == null || resNo.isEmpty()) {
            ResponseUtil.sendError(response, "Reservation number required."); return;
        }
        try {
            Reservation res = reservationService.getReservation(resNo.toUpperCase());
            if (res == null) { ResponseUtil.sendError(response, "Reservation not found."); return; }

            // Generate PDF
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=bill-" + resNo + ".pdf");

            Document doc = new Document(PageSize.A4);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter.getInstance(doc, baos);
            doc.open();

            // Logo / Header
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, new BaseColor(13, 110, 253));
            Font subFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL, BaseColor.DARK_GRAY);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 11);

            Paragraph hotelName = new Paragraph("OCEAN VIEW RESORT", titleFont);
            hotelName.setAlignment(Element.ALIGN_CENTER);
            doc.add(hotelName);

            Paragraph hotelAddress = new Paragraph("Galle Road, Galle, Sri Lanka | Tel: +94 91 234 5678 | info@oceanviewresort.lk", subFont);
            hotelAddress.setAlignment(Element.ALIGN_CENTER);
            doc.add(hotelAddress);
            doc.add(new Paragraph(" "));

            LineSeparator ls = new LineSeparator();
            doc.add(new Chunk(ls));
            doc.add(new Paragraph(" "));

            Paragraph invoiceTitle = new Paragraph("INVOICE / BILL", new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD));
            invoiceTitle.setAlignment(Element.ALIGN_CENTER);
            doc.add(invoiceTitle);
            doc.add(new Paragraph(" "));

            // Reservation details table
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            addTableRow(infoTable, "Reservation No:", res.getReservationNumber(), boldFont, normalFont);
            addTableRow(infoTable, "Status:", res.getStatus(), boldFont, normalFont);
            addTableRow(infoTable, "Guest Name:", res.getGuest() != null ? res.getGuest().getName() : "N/A", boldFont, normalFont);
            addTableRow(infoTable, "Contact:", res.getGuest() != null ? res.getGuest().getContactNumber() : "N/A", boldFont, normalFont);
            addTableRow(infoTable, "Address:", res.getGuest() != null ? res.getGuest().getAddress() : "N/A", boldFont, normalFont);
            addTableRow(infoTable, "Room:", res.getRoom() != null ? res.getRoom().getRoomNumber() + " (" + res.getRoom().getRoomType() + ")" : "N/A", boldFont, normalFont);
            addTableRow(infoTable, "Check-In:", res.getCheckInDate(), boldFont, normalFont);
            addTableRow(infoTable, "Check-Out:", res.getCheckOutDate(), boldFont, normalFont);
            addTableRow(infoTable, "Number of Nights:", String.valueOf(res.getNumberOfNights()), boldFont, normalFont);
            doc.add(infoTable);
            doc.add(new Paragraph(" "));

            // Bill breakdown
            PdfPTable billTable = new PdfPTable(2);
            billTable.setWidthPercentage(60);
            billTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            double baseAmount = res.getRoom() != null ? res.getRoom().getPricePerNight() * res.getNumberOfNights() : 0;
            addBillRow(billTable, "Room Rate/Night:", String.format("LKR %.2f", res.getRoom() != null ? res.getRoom().getPricePerNight() : 0), normalFont);
            addBillRow(billTable, "Subtotal (" + res.getNumberOfNights() + " nights):", String.format("LKR %.2f", baseAmount), normalFont);
            if (res.getDiscountAmount() > 0) {
                addBillRow(billTable, "Discount:", String.format("- LKR %.2f", res.getDiscountAmount()), normalFont);
            }
            addBillRow(billTable, "Tax (10%):", String.format("LKR %.2f", res.getTaxAmount()), normalFont);

            PdfPCell totalLabel = new PdfPCell(new Phrase("TOTAL AMOUNT:", boldFont));
            PdfPCell totalValue = new PdfPCell(new Phrase(String.format("LKR %.2f", res.getTotalBill()), new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, new BaseColor(13,110,253))));
            totalLabel.setBorder(Rectangle.TOP);
            totalValue.setBorder(Rectangle.TOP);
            totalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
            billTable.addCell(totalLabel);
            billTable.addCell(totalValue);
            doc.add(billTable);

            doc.add(new Paragraph(" "));
            doc.add(new Chunk(ls));
            Paragraph footer = new Paragraph("Thank you for choosing Ocean View Resort!\nFor inquiries: info@oceanviewresort.lk | +94 91 234 5678", subFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);
            doc.close();

            response.setContentLength(baos.size());
            response.getOutputStream().write(baos.toByteArray());
        } catch (Exception e) {
            ResponseUtil.sendError(response, "Error generating bill: " + e.getMessage());
        }
    }

    private void addTableRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, labelFont));
        PdfPCell c2 = new PdfPCell(new Phrase(value != null ? value : "", valueFont));
        c1.setBorder(Rectangle.NO_BORDER); c2.setBorder(Rectangle.NO_BORDER);
        c1.setPadding(4); c2.setPadding(4);
        table.addCell(c1); table.addCell(c2);
    }

    private void addBillRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, font));
        PdfPCell c2 = new PdfPCell(new Phrase(value, font));
        c1.setBorder(Rectangle.NO_BORDER); c2.setBorder(Rectangle.NO_BORDER);
        c1.setPadding(4); c2.setPadding(4);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(c1); table.addCell(c2);
    }
}
