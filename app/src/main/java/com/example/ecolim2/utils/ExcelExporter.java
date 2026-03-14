package com.example.ecolim2.utils;

import android.content.Context;
import android.os.Environment;

import com.example.ecolim2.models.Residuo;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExcelExporter {

    public static String export(Context context, List<Residuo> residuos, String userName) {
        try {
            XSSFWorkbook workbook = new XSSFWorkbook();
            XSSFSheet sheet = workbook.createSheet("Reporte de Residuos");

            // ── Estilo encabezado (verde oscuro con texto blanco) ────────────────
            XSSFCellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            XSSFFont headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);

            // ── Estilo título ────────────────────────────────────────────────────
            XSSFCellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            XSSFFont titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleStyle.setFont(titleFont);

            // ── Estilo subtítulo ─────────────────────────────────────────────────
            XSSFCellStyle subStyle = workbook.createCellStyle();
            subStyle.setAlignment(HorizontalAlignment.CENTER);
            XSSFFont subFont = workbook.createFont();
            subFont.setItalic(true);
            subFont.setFontHeightInPoints((short) 10);
            subStyle.setFont(subFont);

            // ── Estilo fila par (fondo claro) ────────────────────────────────────
            XSSFCellStyle evenRowStyle = workbook.createCellStyle();
            evenRowStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            evenRowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            evenRowStyle.setBorderBottom(BorderStyle.THIN);
            evenRowStyle.setBorderLeft(BorderStyle.THIN);
            evenRowStyle.setBorderRight(BorderStyle.THIN);

            // ── Estilo fila impar (fondo blanco) ─────────────────────────────────
            XSSFCellStyle oddRowStyle = workbook.createCellStyle();
            oddRowStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
            oddRowStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            oddRowStyle.setBorderBottom(BorderStyle.THIN);
            oddRowStyle.setBorderLeft(BorderStyle.THIN);
            oddRowStyle.setBorderRight(BorderStyle.THIN);

            // ── Estilo número ────────────────────────────────────────────────────
            XSSFCellStyle numEvenStyle = workbook.createCellStyle();
            numEvenStyle.cloneStyleFrom(evenRowStyle);
            numEvenStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));

            XSSFCellStyle numOddStyle = workbook.createCellStyle();
            numOddStyle.cloneStyleFrom(oddRowStyle);
            numOddStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));

            // ── Estilo total ─────────────────────────────────────────────────────
            XSSFCellStyle totalStyle = workbook.createCellStyle();
            totalStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            totalStyle.setBorderTop(BorderStyle.MEDIUM);
            XSSFFont totalFont = workbook.createFont();
            totalFont.setBold(true);
            totalStyle.setFont(totalFont);

            XSSFCellStyle totalNumStyle = workbook.createCellStyle();
            totalNumStyle.cloneStyleFrom(totalStyle);
            totalNumStyle.setDataFormat(workbook.createDataFormat().getFormat("0.00"));

            // ── Fila 0: Título ───────────────────────────────────────────────────
            XSSFRow titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(28);
            XSSFCell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("REPORTE DE RESIDUOS - ECOLIM");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 5));

            // ── Fila 1: Usuario y fecha ──────────────────────────────────────────
            XSSFRow userRow = sheet.createRow(1);
            XSSFCell userCell = userRow.createCell(0);
            String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                    Locale.getDefault()).format(new Date());
            userCell.setCellValue("Generado por: " + userName + "   |   Fecha: " + fecha);
            userCell.setCellStyle(subStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 5));

            // ── Fila 2: vacía ────────────────────────────────────────────────────
            sheet.createRow(2);

            // ── Fila 3: Encabezados ──────────────────────────────────────────────
            String[] headers = {"#", "Tipo de Residuo", "Categoría",
                    "Cantidad (kg)", "Fecha", "Notas"};
            XSSFRow headerRow = sheet.createRow(3);
            headerRow.setHeightInPoints(20);
            for (int i = 0; i < headers.length; i++) {
                XSSFCell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // ── Filas de datos ───────────────────────────────────────────────────
            double totalKg = 0;
            for (int i = 0; i < residuos.size(); i++) {
                Residuo r = residuos.get(i);
                XSSFRow row = sheet.createRow(4 + i);
                boolean isEven = (i % 2 == 0);
                XSSFCellStyle baseStyle = isEven ? evenRowStyle : oddRowStyle;
                XSSFCellStyle numStyle  = isEven ? numEvenStyle  : numOddStyle;

                XSSFCell c0 = row.createCell(0); c0.setCellValue(i + 1);           c0.setCellStyle(baseStyle);
                XSSFCell c1 = row.createCell(1); c1.setCellValue(r.getName());      c1.setCellStyle(baseStyle);
                XSSFCell c2 = row.createCell(2); c2.setCellValue(r.getCategory());  c2.setCellStyle(baseStyle);
                XSSFCell c3 = row.createCell(3); c3.setCellValue(r.getQuantity());  c3.setCellStyle(numStyle);
                XSSFCell c4 = row.createCell(4); c4.setCellValue(r.getDate()  != null ? r.getDate()  : ""); c4.setCellStyle(baseStyle);
                XSSFCell c5 = row.createCell(5); c5.setCellValue(r.getNotes() != null ? r.getNotes() : ""); c5.setCellStyle(baseStyle);

                totalKg += r.getQuantity();
            }

            // ── Fila de totales ──────────────────────────────────────────────────
            XSSFRow sumRow = sheet.createRow(4 + residuos.size() + 1);
            XSSFCell labelCell = sumRow.createCell(0);
            labelCell.setCellValue("Total registros: " + residuos.size());
            labelCell.setCellStyle(totalStyle);
            sheet.addMergedRegion(new CellRangeAddress(
                    sumRow.getRowNum(), sumRow.getRowNum(), 0, 2));

            XSSFCell sumLabel = sumRow.createCell(2);
            sumLabel.setCellValue("TOTAL kg:");
            sumLabel.setCellStyle(totalStyle);

            XSSFCell sumValue = sumRow.createCell(3);
            sumValue.setCellValue(totalKg);
            sumValue.setCellStyle(totalNumStyle);

            // ── Ancho de columnas ────────────────────────────────────────────────
            sheet.setColumnWidth(0, 1500);
            sheet.setColumnWidth(1, 6500);
            sheet.setColumnWidth(2, 5000);
            sheet.setColumnWidth(3, 4000);
            sheet.setColumnWidth(4, 4000);
            sheet.setColumnWidth(5, 8000);

            // ── Guardar archivo ──────────────────────────────────────────────────
            File dir;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            } else {
                dir = new File(Environment.getExternalStorageDirectory(), "Ecolim");
            }
            if (dir != null && !dir.exists()) dir.mkdirs();

            String fileName = "Ecolim_Reporte_"
                    + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(new Date())
                    + ".xlsx";
            File file = new File(dir, fileName);

            FileOutputStream fos = new FileOutputStream(file);
            workbook.write(fos);
            fos.close();
            workbook.close();

            return file.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}