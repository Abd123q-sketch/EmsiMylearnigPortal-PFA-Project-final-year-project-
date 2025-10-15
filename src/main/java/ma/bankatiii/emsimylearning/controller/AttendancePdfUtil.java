package ma.bankatiii.emsimylearning.controller;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import ma.bankatiii.emsimylearning.model.Etudiant;
import ma.bankatiii.emsimylearning.model.Groupe;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class AttendancePdfUtil {
    public static String generateAttendancePdf(Groupe groupe, List<Etudiant> students, Map<Long, Boolean> attendanceMap, String outputDir) {
        try {
            String fileName = "attendance_" + groupe.getId() + "_" + System.currentTimeMillis() + ".pdf";
            File dir = new File(outputDir);
            if (!dir.exists()) dir.mkdirs();
            String filePath = outputDir + File.separator + fileName;
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();


            Font titleFont = new Font(Font.HELVETICA, 22, Font.BOLD);
            Paragraph title = new Paragraph("ATTENDANCE", titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            document.add(title);
            document.add(Chunk.NEWLINE);


            Font labelFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font valueFont = new Font(Font.HELVETICA, 12);
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new int[]{2, 2});
            PdfPCell classCell = new PdfPCell();
            classCell.setBorder(Rectangle.NO_BORDER);
            classCell.addElement(new Phrase("CLASS NAME:", labelFont));
            classCell.addElement(new Phrase(groupe.getGroupe(), valueFont));
            infoTable.addCell(classCell);
            PdfPCell dateCell = new PdfPCell();
            dateCell.setBorder(Rectangle.NO_BORDER);
            dateCell.addElement(new Phrase("DATE & TIME:", labelFont));
            dateCell.addElement(new Phrase(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), valueFont));
            infoTable.addCell(dateCell);
            document.add(infoTable);
            document.add(Chunk.NEWLINE);


            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new int[]{1, 4, 4, 3});
            Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            table.addCell(new PdfPCell(new Phrase("", headerFont))); // Numbering
            table.addCell(new PdfPCell(new Phrase("FIRST NAME", headerFont)));
            table.addCell(new PdfPCell(new Phrase("LAST NAME", headerFont)));
            table.addCell(new PdfPCell(new Phrase("SIGNED", headerFont)));
            int maxRows = 22;
            for (int i = 0; i < maxRows; i++) {
                table.addCell(String.valueOf(i + 1));
                if (i < students.size()) {
                    Etudiant etu = students.get(i);
                    table.addCell(etu.getPrenom());
                    table.addCell(etu.getNom());
                    Boolean present = attendanceMap != null ? attendanceMap.getOrDefault(etu.getId(), false) : false;
                    table.addCell(present ? "✔" : "");
                } else {
                    table.addCell("");
                    table.addCell("");
                    table.addCell("");
                }
            }
            document.add(table);
            document.close();
            return filePath;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF d'appel", e);
        }
    }
} 