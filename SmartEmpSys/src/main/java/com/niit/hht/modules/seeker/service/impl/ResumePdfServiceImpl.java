package com.niit.hht.modules.seeker.service.impl;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.niit.hht.modules.seeker.dto.*;
import com.niit.hht.modules.seeker.service.ResumePdfService;
import com.niit.hht.modules.seeker.service.ResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 简历PDF生成服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumePdfServiceImpl implements ResumePdfService {

    private final ResumeService resumeService;
    
    @Value("${file.upload-path}")
    private String uploadPath;
    
    // 颜色定义
    private static final BaseColor PRIMARY_COLOR = new BaseColor(26, 26, 46);  // #1a1a2e
    private static final BaseColor ACCENT_COLOR = new BaseColor(103, 194, 58);  // #67C23A
    private static final BaseColor TEXT_COLOR = new BaseColor(51, 51, 51);
    private static final BaseColor LIGHT_TEXT = new BaseColor(144, 147, 153);
    
    // 字体
    private BaseFont baseFont;
    private Font titleFont;
    private Font nameFont;
    private Font sectionFont;
    private Font normalFont;
    private Font smallFont;
    private Font accentFont;

    @Override
    public byte[] generatePdf(ResumeDTO dto) {
        try {
            initFonts();
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, baos);
            
            document.open();
            
            // 添加头部
            addHeader(document, dto);
            
            // 添加自我评价
            if (dto.getSummary() != null && !dto.getSummary().isEmpty()) {
                addSection(document, "📝 自我评价");
                addParagraph(document, dto.getSummary());
            }

            // 添加教育背景
            if (dto.getEducations() != null && !dto.getEducations().isEmpty()) {
                addSection(document, "🎓 教育背景");
                for (ResumeEducationDTO edu : dto.getEducations()) {
                    addEducationItem(document, edu);
                }
            }
            
            // 添加工作经历
            if (dto.getWorkExperiences() != null && !dto.getWorkExperiences().isEmpty()) {
                addSection(document, "💼 工作经历");
                for (ResumeWorkExpDTO work : dto.getWorkExperiences()) {
                    addWorkItem(document, work);
                }
            }
            
            // 添加项目经历
            if (dto.getProjects() != null && !dto.getProjects().isEmpty()) {
                addSection(document, "🚀 项目经历");
                for (ResumeProjectDTO proj : dto.getProjects()) {
                    addProjectItem(document, proj);
                }
            }
            
            // 添加技能特长
            if (dto.getSkills() != null && !dto.getSkills().isEmpty()) {
                addSection(document, "⭐ 技能特长");
                addSkillsTable(document, dto.getSkills());
            }
            
            document.close();
            return baos.toByteArray();
            
        } catch (Exception e) {
            log.error("生成PDF失败", e);
            throw new RuntimeException("生成PDF失败: " + e.getMessage());
        }
    }

    @Override
    public byte[] generatePdfById(Long resumeId, Long userId) {
        ResumeDTO dto = resumeService.getResumeDetail(resumeId, userId);
        if (dto == null) {
            throw new RuntimeException("简历不存在");
        }
        return generatePdf(dto);
    }
    
    private void initFonts() throws Exception {
        // 使用iText内置的中文字体
        baseFont = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        titleFont = new Font(baseFont, 24, Font.BOLD, PRIMARY_COLOR);
        nameFont = new Font(baseFont, 20, Font.BOLD, BaseColor.WHITE);
        sectionFont = new Font(baseFont, 14, Font.BOLD, PRIMARY_COLOR);
        normalFont = new Font(baseFont, 11, Font.NORMAL, TEXT_COLOR);
        smallFont = new Font(baseFont, 10, Font.NORMAL, LIGHT_TEXT);
        accentFont = new Font(baseFont, 11, Font.NORMAL, ACCENT_COLOR);
    }

    
    private void addHeader(Document document, ResumeDTO dto) throws DocumentException {
        // 判断是否需要显示头像
        boolean showAvatar = dto.getHideAvatar() == null || dto.getHideAvatar() != 1;
        boolean hasAvatar = dto.getAvatar() != null && !dto.getAvatar().isEmpty();
        
        if (showAvatar && hasAvatar) {
            // 有头像：使用两列布局
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{1, 4});
            
            // 左侧头像单元格
            PdfPCell avatarCell = new PdfPCell();
            avatarCell.setBackgroundColor(PRIMARY_COLOR);
            avatarCell.setPadding(15);
            avatarCell.setBorder(Rectangle.NO_BORDER);
            avatarCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            avatarCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            
            try {
                // 获取头像文件路径
                String avatarPath = dto.getAvatar();
                if (avatarPath.startsWith("/uploads/")) {
                    String filename = avatarPath.substring("/uploads/".length());
                    Path currentPath = Paths.get("").toAbsolutePath();
                    Path absoluteUploadPath = currentPath.resolve(uploadPath.replace("./", "")).normalize();
                    Path avatarFile = absoluteUploadPath.resolve(filename);
                    
                    if (Files.exists(avatarFile)) {
                        Image avatar = Image.getInstance(avatarFile.toString());
                        // 设置头像大小为 70x70
                        avatar.scaleToFit(70, 70);
                        avatarCell.addElement(avatar);
                    }
                }
            } catch (Exception e) {
                log.warn("加载头像失败: {}", e.getMessage());
            }
            
            headerTable.addCell(avatarCell);
            
            // 右侧信息单元格
            PdfPCell infoCell = new PdfPCell();
            infoCell.setBackgroundColor(PRIMARY_COLOR);
            infoCell.setPadding(20);
            infoCell.setBorder(Rectangle.NO_BORDER);
            
            addHeaderContent(infoCell, dto);
            
            headerTable.addCell(infoCell);
            document.add(headerTable);
        } else {
            // 无头像：单列布局
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);
            
            PdfPCell headerCell = new PdfPCell();
            headerCell.setBackgroundColor(PRIMARY_COLOR);
            headerCell.setPadding(20);
            headerCell.setBorder(Rectangle.NO_BORDER);
            
            addHeaderContent(headerCell, dto);
            
            headerTable.addCell(headerCell);
            document.add(headerTable);
        }
        
        document.add(Chunk.NEWLINE);
    }
    
    private void addHeaderContent(PdfPCell cell, ResumeDTO dto) {
        // 姓名
        Paragraph namePara = new Paragraph(dto.getRealName() != null ? dto.getRealName() : "姓名", nameFont);
        namePara.setSpacingAfter(8);
        cell.addElement(namePara);
        
        // 期望信息
        StringBuilder expectInfo = new StringBuilder();
        if (dto.getExpectedPosition() != null && !dto.getExpectedPosition().isEmpty()) {
            expectInfo.append(dto.getExpectedPosition());
        }
        if (dto.getExpectedCity() != null && !dto.getExpectedCity().isEmpty()) {
            if (expectInfo.length() > 0) expectInfo.append(" · ");
            expectInfo.append(dto.getExpectedCity());
        }
        if (dto.getExpectedSalary() != null && !dto.getExpectedSalary().isEmpty()) {
            if (expectInfo.length() > 0) expectInfo.append(" · ");
            expectInfo.append(dto.getExpectedSalary());
        }
        if (expectInfo.length() > 0) {
            Font expectFont = new Font(baseFont, 12, Font.NORMAL, ACCENT_COLOR);
            Paragraph expectPara = new Paragraph(expectInfo.toString(), expectFont);
            expectPara.setSpacingAfter(8);
            cell.addElement(expectPara);
        }
        
        // 联系方式
        StringBuilder contactInfo = new StringBuilder();
        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            contactInfo.append("📞 ").append(dto.getPhone());
        }
        if (dto.getEmail() != null && !dto.getEmail().isEmpty()) {
            if (contactInfo.length() > 0) contactInfo.append("    ");
            contactInfo.append("✉️ ").append(dto.getEmail());
        }
        if (contactInfo.length() > 0) {
            Font contactFont = new Font(baseFont, 11, Font.NORMAL, BaseColor.WHITE);
            Paragraph contactPara = new Paragraph(contactInfo.toString(), contactFont);
            cell.addElement(contactPara);
        }
    }
    
    private void addSection(Document document, String title) throws DocumentException {
        Paragraph sectionTitle = new Paragraph(title, sectionFont);
        sectionTitle.setSpacingBefore(12);
        sectionTitle.setSpacingAfter(4);
        
        // 添加下划线
        PdfPTable lineTable = new PdfPTable(1);
        lineTable.setWidthPercentage(100);
        PdfPCell lineCell = new PdfPCell();
        lineCell.setBorderWidthTop(0);
        lineCell.setBorderWidthLeft(0);
        lineCell.setBorderWidthRight(0);
        lineCell.setBorderWidthBottom(2);
        lineCell.setBorderColorBottom(ACCENT_COLOR);
        lineCell.setPaddingBottom(4);
        lineCell.addElement(sectionTitle);
        lineTable.addCell(lineCell);
        
        document.add(lineTable);
    }
    
    private void addParagraph(Document document, String text) throws DocumentException {
        Paragraph para = new Paragraph(text, normalFont);
        para.setSpacingBefore(8);
        para.setSpacingAfter(8);
        para.setLeading(18);
        document.add(para);
    }

    
    private void addEducationItem(Document document, ResumeEducationDTO edu) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3, 1});
        table.setSpacingBefore(8);
        
        // 学校名称
        Font itemTitleFont = new Font(baseFont, 12, Font.BOLD, PRIMARY_COLOR);
        PdfPCell nameCell = new PdfPCell(new Phrase(edu.getSchoolName() != null ? edu.getSchoolName() : "", itemTitleFont));
        nameCell.setBorder(Rectangle.NO_BORDER);
        nameCell.setPaddingBottom(4);
        table.addCell(nameCell);
        
        // 时间
        String dateStr = formatDateRange(edu.getStartDate(), edu.getEndDate());
        PdfPCell dateCell = new PdfPCell(new Phrase(dateStr, smallFont));
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        dateCell.setPaddingBottom(4);
        table.addCell(dateCell);
        
        document.add(table);
        
        // 专业和学历
        StringBuilder subInfo = new StringBuilder();
        if (edu.getMajor() != null && !edu.getMajor().isEmpty()) {
            subInfo.append(edu.getMajor());
        }
        if (edu.getDegree() != null && !edu.getDegree().isEmpty()) {
            if (subInfo.length() > 0) subInfo.append(" · ");
            subInfo.append(edu.getDegree());
        }
        if (subInfo.length() > 0) {
            Paragraph subPara = new Paragraph(subInfo.toString(), accentFont);
            subPara.setSpacingAfter(8);
            document.add(subPara);
        }
    }
    
    private void addWorkItem(Document document, ResumeWorkExpDTO work) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3, 1});
        table.setSpacingBefore(8);
        
        // 公司名称
        Font itemTitleFont = new Font(baseFont, 12, Font.BOLD, PRIMARY_COLOR);
        PdfPCell nameCell = new PdfPCell(new Phrase(work.getCompanyName() != null ? work.getCompanyName() : "", itemTitleFont));
        nameCell.setBorder(Rectangle.NO_BORDER);
        nameCell.setPaddingBottom(4);
        table.addCell(nameCell);
        
        // 时间
        String endStr = work.getIsCurrent() != null && work.getIsCurrent() == 1 ? "至今" : formatDate(work.getEndDate());
        String dateStr = formatDate(work.getStartDate()) + " - " + endStr;
        PdfPCell dateCell = new PdfPCell(new Phrase(dateStr, smallFont));
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        dateCell.setPaddingBottom(4);
        table.addCell(dateCell);
        
        document.add(table);
        
        // 职位
        if (work.getPosition() != null && !work.getPosition().isEmpty()) {
            Paragraph posPara = new Paragraph(work.getPosition(), accentFont);
            posPara.setSpacingAfter(4);
            document.add(posPara);
        }
        
        // 工作描述
        if (work.getDescription() != null && !work.getDescription().isEmpty()) {
            Paragraph descPara = new Paragraph(work.getDescription(), normalFont);
            descPara.setSpacingAfter(8);
            descPara.setLeading(16);
            document.add(descPara);
        }
    }

    
    private void addProjectItem(Document document, ResumeProjectDTO proj) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3, 1});
        table.setSpacingBefore(8);
        
        // 项目名称
        Font itemTitleFont = new Font(baseFont, 12, Font.BOLD, PRIMARY_COLOR);
        PdfPCell nameCell = new PdfPCell(new Phrase(proj.getProjectName() != null ? proj.getProjectName() : "", itemTitleFont));
        nameCell.setBorder(Rectangle.NO_BORDER);
        nameCell.setPaddingBottom(4);
        table.addCell(nameCell);
        
        // 时间
        String dateStr = formatDateRange(proj.getStartDate(), proj.getEndDate());
        PdfPCell dateCell = new PdfPCell(new Phrase(dateStr, smallFont));
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        dateCell.setPaddingBottom(4);
        table.addCell(dateCell);
        
        document.add(table);
        
        // 角色
        if (proj.getRole() != null && !proj.getRole().isEmpty()) {
            Paragraph rolePara = new Paragraph(proj.getRole(), accentFont);
            rolePara.setSpacingAfter(4);
            document.add(rolePara);
        }
        
        // 项目描述
        if (proj.getDescription() != null && !proj.getDescription().isEmpty()) {
            Paragraph descPara = new Paragraph(proj.getDescription(), normalFont);
            descPara.setSpacingAfter(8);
            descPara.setLeading(16);
            document.add(descPara);
        }
    }
    
    private void addSkillsTable(Document document, List<ResumeSkillDTO> skills) throws DocumentException {
        for (ResumeSkillDTO skill : skills) {
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2, 1});
            table.setSpacingBefore(6);
            
            // 技能名称
            Font skillNameFont = new Font(baseFont, 11, Font.BOLD, PRIMARY_COLOR);
            PdfPCell nameCell = new PdfPCell(new Phrase(skill.getSkillName() != null ? skill.getSkillName() : "", skillNameFont));
            nameCell.setBorder(Rectangle.NO_BORDER);
            nameCell.setPaddingBottom(4);
            table.addCell(nameCell);
            
            // 熟练程度
            String level = skill.getLevel() != null ? skill.getLevel() : "";
            PdfPCell levelCell = new PdfPCell(new Phrase(level, accentFont));
            levelCell.setBorder(Rectangle.NO_BORDER);
            levelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            levelCell.setPaddingBottom(4);
            table.addCell(levelCell);
            
            document.add(table);
            
            // 技能描述
            if (skill.getDescription() != null && !skill.getDescription().isEmpty()) {
                Paragraph descPara = new Paragraph(skill.getDescription(), normalFont);
                descPara.setSpacingAfter(4);
                document.add(descPara);
            }
        }
    }
    
    private String formatDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DateTimeFormatter.ofPattern("yyyy/MM"));
    }
    
    private String formatDateRange(LocalDate start, LocalDate end) {
        return formatDate(start) + " - " + formatDate(end);
    }
}
