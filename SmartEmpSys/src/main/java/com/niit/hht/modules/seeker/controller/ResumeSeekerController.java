package com.niit.hht.modules.seeker.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hht.common.result.Result;
import com.niit.hht.common.utils.SecurityUtils;
import com.niit.hht.modules.seeker.dto.ParsedResumeDTO;
import com.niit.hht.modules.seeker.dto.ResumeDTO;
import com.niit.hht.modules.seeker.service.ResumeAiReviewService;
import com.niit.hht.modules.seeker.service.ResumePdfParseService;
import com.niit.hht.modules.seeker.service.ResumePdfService;
import com.niit.hht.modules.seeker.service.ResumeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.net.URLEncoder;

/**
 * 求职者端简历管理控制器
 */
@Api(tags = "求职者-简历管理")
@RestController
@RequestMapping("/api/seeker/resumes")
@RequiredArgsConstructor
public class ResumeSeekerController {

    private final ResumeService resumeService;
    private final ResumePdfService resumePdfService;
    private final ResumePdfParseService resumePdfParseService;
    private final ResumeAiReviewService resumeAiReviewService;
    
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    /**
     * 创建简历
     */
    @ApiOperation("创建简历")
    @PostMapping
    public Result<Long> createResume(@Valid @RequestBody ResumeDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long resumeId = resumeService.createResume(dto, userId);
        return Result.success(resumeId);
    }

    /**
     * 获取我的简历列表
     */
    @ApiOperation("获取我的简历列表")
    @GetMapping
    public Result<IPage<ResumeDTO>> getMyResumes(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        IPage<ResumeDTO> result = resumeService.getResumeList(userId, page, size);
        return Result.success(result);
    }

    /**
     * 获取简历详情
     */
    @ApiOperation("获取简历详情")
    @GetMapping("/{id}")
    public Result<ResumeDTO> getResumeDetail(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        ResumeDTO dto = resumeService.getResumeDetail(id, userId);
        return Result.success(dto);
    }

    /**
     * 更新简历基本信息
     */
    @ApiOperation("更新简历基本信息")
    @PutMapping("/{id}")
    public Result<String> updateResume(@PathVariable Long id, 
                                      @Valid @RequestBody ResumeDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        resumeService.updateResume(id, dto, userId);
        return Result.success("简历更新成功");
    }

    /**
     * 删除简历
     */
    @ApiOperation("删除简历")
    @DeleteMapping("/{id}")
    public Result<String> deleteResume(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        resumeService.deleteResume(id, userId);
        return Result.success("简历删除成功");
    }

    /**
     * 设置默认简历
     */
    @ApiOperation("设置默认简历")
    @PutMapping("/{id}/default")
    public Result<String> setDefaultResume(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        resumeService.setDefaultResume(id, userId);
        return Result.success("设置成功");
    }

    /**
     * 计算简历完整度
     */
    @ApiOperation("计算简历完整度")
    @GetMapping("/{id}/completeness")
    public Result<Integer> calculateCompleteness(@PathVariable Long id) {
        int completeness = resumeService.calculateCompleteness(id);
        return Result.success(completeness);
    }
    
    /**
     * 生成简历PDF（用于预览）
     */
    @ApiOperation("生成简历PDF")
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> generatePdf(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        ResumeDTO dto = resumeService.getResumeDetail(id, userId);
        byte[] pdfBytes = resumePdfService.generatePdf(dto);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", "resume.pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
    
    /**
     * 下载简历PDF
     */
    @ApiOperation("下载简历PDF")
    @GetMapping("/{id}/pdf/download")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        ResumeDTO dto = resumeService.getResumeDetail(id, userId);
        byte[] pdfBytes = resumePdfService.generatePdf(dto);
        
        String filename = dto.getResumeName() != null ? dto.getResumeName() : "简历";
        String encodedFilename;
        try {
            encodedFilename = URLEncoder.encode(filename + ".pdf", "UTF-8");
        } catch (Exception e) {
            encodedFilename = "resume.pdf";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
    
    /**
     * 解析PDF简历
     */
    @ApiOperation("解析PDF简历")
    @PostMapping("/parse-pdf")
    public Result<ParsedResumeDTO> parsePdfResume(@RequestParam("file") MultipartFile file) {
        // 验证文件格式
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            return Result.failure("请选择PDF格式的文件");
        }
        
        // 验证Content-Type
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            return Result.failure("请选择PDF格式的文件");
        }
        
        // 验证文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.failure("文件大小不能超过10MB");
        }
        
        // 解析PDF
        ParsedResumeDTO result = resumePdfParseService.parsePdfResume(file);
        return Result.success(result);
    }
    
    /**
     * AI点评简历
     */
    @ApiOperation("AI点评简历")
    @GetMapping("/{id}/ai-review")
    public Result<String> aiReviewResume(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        ResumeDTO dto = resumeService.getResumeDetail(id, userId);
        String review = resumeAiReviewService.reviewResume(dto);
        return Result.success(review);
    }
}
