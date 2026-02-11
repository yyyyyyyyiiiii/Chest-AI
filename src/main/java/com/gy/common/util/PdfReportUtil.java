package com.gy.common.util;

import com.gy.entity.MedicalTask;
import com.gy.entity.SysFile;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.LineSeparator;
import lombok.extern.slf4j.Slf4j;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;

/**
 * PDF 报告生成工具类
 * <p>
 * 生成专业版医疗诊断报告 PDF，包含：
 * - 医院报告头部样式
 * - 患者影像图片
 * - 医生诊断意见
 * </p>
 *
 * @author gy
 */
@Slf4j
public class PdfReportUtil {

    // 定义颜色
    private static final Color PRIMARY_COLOR = new Color(59, 130, 246); // 蓝色
    private static final Color SECONDARY_COLOR = new Color(107, 114, 128); // 灰色
    private static final Color BORDER_COLOR = new Color(229, 231, 235); // 浅灰色
    private static final Color BG_COLOR = new Color(249, 250, 251); // 背景色

    // 中文字体
    private static BaseFont chineseFont;

    static {
        try {
            // 尝试加载系统自带的中文字体
            chineseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            try {
                // 如果失败，使用内置的 Helvetica 字体（不支持中文，但不会报错）
                chineseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
                log.warn("无法加载中文字体，将使用默认字体（中文可能显示异常）");
            } catch (Exception ex) {
                log.error("字体加载失败", ex);
                throw new RuntimeException("字体加载失败", ex);
            }
        }
    }

    /**
     * 生成诊断报告 PDF
     *
     * @param task     诊断任务
     * @param fileInfo 文件信息
     * @return PDF 字节数组
     */
    public static byte[] generateDiagnosisReport(MedicalTask task, SysFile fileInfo) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            // 创建紧凑型文档（减少边距）
            Document document = new Document(PageSize.A4, 30, 30, 30, 30);
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            document.open();

            // 添加报告头部
            addReportHeader(document);

            // 添加分隔线
            addSeparator(document);

            // 添加基本信息
            addBasicInfo(document, task, fileInfo);

            // 添加分隔线
            addSeparator(document);

            // 添加影像图片（紧随其后）
            addMedicalImage(document, fileInfo);

            // 添加分隔线
            addSeparator(document);

            // 添加医生诊断意见
            addDoctorDiagnosis(document, task);

            // 添加报告底部
            addReportFooter(document, task);

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("生成PDF报告失败: {}", e.getMessage(), e);
            throw new RuntimeException("生成PDF报告失败", e);
        }
    }

    /**
     * 创建字体
     */
    private static Font createFont(float size, int style, Color color) {
        return new Font(chineseFont, size, style, color);
    }

    /**
     * 添加报告头部
     */
    private static void addReportHeader(Document document) throws DocumentException {
        // 医院名称
        Font hospitalFont = createFont(20, Font.BOLD, PRIMARY_COLOR);
        Paragraph hospitalName = new Paragraph("ChestAI 智能诊断中心", hospitalFont);
        hospitalName.setAlignment(Element.ALIGN_CENTER);
        document.add(hospitalName);

        // 报告标题
        Font titleFont = createFont(16, Font.BOLD, Color.BLACK);
        Paragraph title = new Paragraph("胸部 X 光诊断报告", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingBefore(10);
        title.setSpacingAfter(5);
        document.add(title);

        // 报告编号
        Font subtitleFont = createFont(10, Font.NORMAL, SECONDARY_COLOR);
        Paragraph reportNo = new Paragraph("报告编号: " + generateReportNo(), subtitleFont);
        reportNo.setAlignment(Element.ALIGN_CENTER);
        document.add(reportNo);
    }

    /**
     * 添加基本信息
     */
    private static void addBasicInfo(Document document, MedicalTask task, SysFile fileInfo)
            throws DocumentException {
        Font labelFont = createFont(11, Font.BOLD, Color.BLACK);
        Font valueFont = createFont(11, Font.NORMAL, Color.BLACK);

        // 创建表格
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);
        table.setWidths(new float[]{1, 2});

        // 任务编号
        addInfoRow(table, "任务编号:", task.getTaskNo(), labelFont, valueFont);

        // 检查日期
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm");
        String checkDate = task.getCreateTime() != null
                ? task.getCreateTime().format(dtf)
                : LocalDateTime.now().format(dtf);
        addInfoRow(table, "检查日期:", checkDate, labelFont, valueFont);

        // 影像文件名
        String fileName = fileInfo != null ? fileInfo.getFileName() : "-";
        addInfoRow(table, "影像文件:", fileName, labelFont, valueFont);

        // 诊断状态
        String statusText = getStatusText(task.getStatus());
        addInfoRow(table, "诊断状态:", statusText, labelFont, valueFont);

        document.add(table);
    }

    /**
     * 添加信息行
     */
    private static void addInfoRow(PdfPTable table, String label, String value,
                                   Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        labelCell.setBackgroundColor(BG_COLOR);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        table.addCell(valueCell);
    }

    /**
     * 添加医学影像图片
     */
    private static void addMedicalImage(Document document, SysFile fileInfo) throws DocumentException {
        // 添加标题
        Font sectionFont = createFont(14, Font.BOLD, PRIMARY_COLOR);
        Paragraph section = new Paragraph("医学影像", sectionFont);
        section.setSpacingBefore(10);
        section.setSpacingAfter(5);
        document.add(section);

        if (fileInfo == null || fileInfo.getFileUrl() == null) {
            Font noImageFont = createFont(11, Font.NORMAL, SECONDARY_COLOR);
            Paragraph noImage = new Paragraph("（暂无影像图片）", noImageFont);
            noImage.setAlignment(Element.ALIGN_CENTER);
            noImage.setSpacingBefore(10);
            noImage.setSpacingAfter(10);
            document.add(noImage);
            return;
        }

        try {
            Image image = loadImageFromUrl(fileInfo.getFileUrl());
            if (image != null) {
                // 计算页面可用空间（紧凑布局）
                float pageWidth = document.getPageSize().getWidth() - 60;  // 减少左右边距
                float maxImageHeight = 200f;  // 固定最大高度使整页紧凑
                
                float imageWidth = image.getWidth();
                float imageHeight = image.getHeight();

                // 强制缩小图片以适应页面宽度并保持在合理高度范围内
                float scaleWidth = pageWidth / imageWidth;
                float scaleHeight = maxImageHeight / imageHeight;
                float scale = Math.min(scaleWidth, scaleHeight) * 0.9f;  // 额外缩小10%确保紧凑
                
                image.scalePercent(scale * 100);
                image.setAlignment(Element.ALIGN_CENTER);

                // 添加图片
                document.add(image);

                // 添加图片说明
                Font captionFont = createFont(9, Font.NORMAL, SECONDARY_COLOR);
                Paragraph caption = new Paragraph("图1. 胸部 X 光影像", captionFont);
                caption.setAlignment(Element.ALIGN_CENTER);
                caption.setSpacingBefore(5);
                caption.setSpacingAfter(5);
                document.add(caption);
            }
        } catch (Exception e) {
            log.error("加载图片失败: {}", e.getMessage());
            Font errorFont = createFont(11, Font.NORMAL, Color.RED);
            Paragraph error = new Paragraph("（图片加载失败: " + e.getMessage() + "）", errorFont);
            error.setAlignment(Element.ALIGN_CENTER);
            error.setSpacingBefore(10);
            error.setSpacingAfter(10);
            document.add(error);
        }
    }

    /**
     * 从 URL 加载图片
     */
    private static Image loadImageFromUrl(String imageUrl) throws Exception {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            if (responseCode == 200) {
                try (InputStream inputStream = connection.getInputStream()) {
                    byte[] imageBytes = inputStream.readAllBytes();
                    return Image.getInstance(imageBytes);
                }
            } else {
                throw new Exception("HTTP " + responseCode);
            }
        } catch (Exception e) {
            log.error("从URL加载图片失败: {} - {}", imageUrl, e.getMessage());
            throw e;
        }
    }

    /**
     * 添加医生诊断意见
     */
    private static void addDoctorDiagnosis(Document document, MedicalTask task) throws DocumentException {
        Font sectionFont = createFont(14, Font.BOLD, PRIMARY_COLOR);
        Paragraph section = new Paragraph("医生诊断意见", sectionFont);
        section.setSpacingBefore(10);
        section.setSpacingAfter(5);
        document.add(section);

        // 获取医生诊断内容
        String diagnosisContent = extractDoctorDiagnosis(task);

        Font contentFont = createFont(11, Font.NORMAL, Color.BLACK);
        Paragraph content = new Paragraph(diagnosisContent, contentFont);
        content.setLeading(16);  // 减小行间距
        content.setAlignment(Element.ALIGN_LEFT);
        content.setSpacingBefore(5);
        content.setSpacingAfter(10);

        // 创建紧凑型诊断区域
        PdfPTable diagnosisTable = new PdfPTable(1);
        diagnosisTable.setWidthPercentage(100);
        diagnosisTable.setSpacingBefore(0);
        diagnosisTable.setSpacingAfter(5);

        PdfPCell contentCell = new PdfPCell(content);
        contentCell.setBorder(Rectangle.BOX);
        contentCell.setBorderColor(BORDER_COLOR);
        contentCell.setPadding(10);  // 减少内边距
        contentCell.setMinimumHeight(80);  // 减少最小高度
        diagnosisTable.addCell(contentCell);

        document.add(diagnosisTable);
    }

    /**
     * 提取医生诊断内容
     */
    private static String extractDoctorDiagnosis(MedicalTask task) {
        if (task.getDoctorJson() == null) {
            return "暂无医生诊断意见";
        }

        try {
            // doctorJson 可能是 Map 或 String
            Object doctorJson = task.getDoctorJson();
            if (doctorJson instanceof Map) {
                Map<String, Object> map = (Map<String, Object>) doctorJson;
                Object notes = map.get("notes");
                return notes != null ? notes.toString() : "暂无医生诊断意见";
            } else if (doctorJson instanceof String) {
                // 如果是 JSON 字符串，简单提取 notes 字段
                String jsonStr = (String) doctorJson;
                if (jsonStr.contains("notes")) {
                    int start = jsonStr.indexOf("\"notes\"") + 8;
                    int end = jsonStr.indexOf("\"", start + 1);
                    if (end > start) {
                        return jsonStr.substring(start + 1, end);
                    }
                }
                return jsonStr;
            }
            return doctorJson.toString();
        } catch (Exception e) {
            log.error("解析医生诊断数据失败", e);
            return "解析诊断数据失败";
        }
    }

    /**
     * 添加报告底部
     */
    private static void addReportFooter(Document document, MedicalTask task) throws DocumentException {
        Font footerFont = createFont(8, Font.NORMAL, SECONDARY_COLOR);

        // 确认时间
        String confirmTime = "-";
        if (task.getDoctorJson() != null) {
            try {
                Object doctorJson = task.getDoctorJson();
                if (doctorJson instanceof Map) {
                    Map<String, Object> map = (Map<String, Object>) doctorJson;
                    Object finalizedAt = map.get("finalizedAt");
                    if (finalizedAt != null) {
                        String finalizedAtStr = finalizedAt.toString();
                        // 尝试格式化 ISO 日期
                        if (finalizedAtStr.contains("T")) {
                            try {
                                java.time.Instant instant = java.time.Instant.parse(finalizedAtStr);
                                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm");
                                confirmTime = instant.atZone(ZoneId.systemDefault()).format(dtf);
                            } catch (Exception e) {
                                confirmTime = finalizedAtStr;
                            }
                        } else {
                            confirmTime = finalizedAtStr;
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("解析确认时间失败", e);
            }
        }

        // 使用表格布局使底部信息更紧凑
        PdfPTable footerTable = new PdfPTable(2);
        footerTable.setWidthPercentage(100);
        footerTable.setWidths(new float[]{2, 1});
        footerTable.setSpacingBefore(5);

        // 左侧：声明
        Paragraph disclaimer = new Paragraph(
                "本报告由 AI 辅助诊断系统生成，仅供医生参考。最终诊断结果以医生诊断意见为准。",
                footerFont
        );
        PdfPCell disclaimerCell = new PdfPCell(disclaimer);
        disclaimerCell.setBorder(Rectangle.NO_BORDER);
        disclaimerCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        disclaimerCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        footerTable.addCell(disclaimerCell);

        // 右侧：时间和确认时间
        StringBuilder rightText = new StringBuilder();
        rightText.append("确认时间: ").append(confirmTime).append("\n");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        rightText.append("生成时间: ").append(LocalDateTime.now().format(dtf));
        
        Paragraph rightPara = new Paragraph(rightText.toString(), footerFont);
        PdfPCell rightCell = new PdfPCell(rightPara);
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        footerTable.addCell(rightCell);

        document.add(footerTable);
    }

    /**
     * 添加分隔线
     */
    private static void addSeparator(Document document) throws DocumentException {
        LineSeparator separator = new LineSeparator();
        separator.setLineColor(BORDER_COLOR);
        separator.setLineWidth(0.5f);
        Chunk chunk = new Chunk(separator);
        Paragraph line = new Paragraph(chunk);
        line.setSpacingBefore(10);
        line.setSpacingAfter(10);
        document.add(line);
    }

    /**
     * 生成报告编号
     */
    private static String generateReportNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String randomStr = String.format("%04d", (int) (Math.random() * 10000));
        return "RPT" + dateStr + randomStr;
    }

    /**
     * 获取状态文本
     */
    private static String getStatusText(String status) {
        switch (status) {
            case "WAITING":
                return "等待 AI 分析";
            case "COMPLETED":
                return "AI 分析完成";
            case "CONFIRMED":
                return "医生已确认";
            default:
                return status;
        }
    }
}