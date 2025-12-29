package com.niit.hht.modules.seeker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.common.exception.BusinessException;
import com.niit.hht.modules.seeker.dto.*;
import com.niit.hht.modules.seeker.entity.*;
import com.niit.hht.modules.seeker.mapper.*;
import com.niit.hht.modules.seeker.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements ResumeService {

    private final ResumeWorkExpMapper workExpMapper;
    private final ResumeEducationMapper educationMapper;
    private final ResumeProjectMapper projectMapper;
    private final ResumeSkillMapper skillMapper;
    private final JobSeekerMapper jobSeekerMapper;

    /**
     * 创建简历
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createResume(ResumeDTO dto, Long userId) {
        // 检查求职者信息是否存在，如果不存在则自动创建
        JobSeeker seeker = jobSeekerMapper.selectOne(
                new LambdaQueryWrapper<JobSeeker>()
                        .eq(JobSeeker::getUserId, userId)
        );
        
        if (seeker == null) {
            // 自动创建求职者记录
            seeker = new JobSeeker();
            seeker.setUserId(userId);
            seeker.setRealName(dto.getRealName());
            seeker.setExpectedPosition(dto.getExpectedPosition());
            seeker.setExpectedCity(dto.getExpectedCity());
            seeker.setJobStatus(1); // 默认求职状态
            jobSeekerMapper.insert(seeker);
        }
        
        // 创建简历
        Resume resume = new Resume();
        resume.setUserId(userId);
        resume.setResumeName(dto.getResumeName());
        resume.setTemplateId(dto.getTemplateId());
        resume.setIsDefault(0);
        resume.setIsPublic(dto.getIsPublic() != null ? dto.getIsPublic() : 1);
        resume.setViewCount(0);
        resume.setDownloadCount(0);
        resume.setCompleteness(0);
        resume.setStatus(1);
        
        // 保存个人信息
        resume.setAvatar(dto.getAvatar());
        resume.setRealName(dto.getRealName());
        resume.setEmail(dto.getEmail());
        resume.setPhone(dto.getPhone());
        resume.setExpectedPosition(dto.getExpectedPosition());
        resume.setExpectedSalary(dto.getExpectedSalary());
        resume.setExpectedCity(dto.getExpectedCity());
        resume.setAddress(dto.getAddress());
        resume.setHideAvatar(dto.getHideAvatar());
        resume.setSummary(dto.getSummary());
        
        this.save(resume);
        Long resumeId = resume.getId();
        
        // 如果是第一份简历，自动设为默认
        long count = this.count(new LambdaQueryWrapper<Resume>().eq(Resume::getUserId, userId));
        if (count == 1) {
            resume.setIsDefault(1);
            this.updateById(resume);
        }
        
        // 保存工作经历
        if (dto.getWorkExperiences() != null) {
            for (int i = 0; i < dto.getWorkExperiences().size(); i++) {
                ResumeWorkExpDTO expDTO = dto.getWorkExperiences().get(i);
                ResumeWorkExp exp = new ResumeWorkExp();
                BeanUtils.copyProperties(expDTO, exp);
                exp.setId(null);
                exp.setResumeId(resumeId);
                exp.setSortOrder(i);
                workExpMapper.insert(exp);
            }
        }
        
        // 保存教育经历
        if (dto.getEducations() != null) {
            for (int i = 0; i < dto.getEducations().size(); i++) {
                ResumeEducationDTO eduDTO = dto.getEducations().get(i);
                ResumeEducation edu = new ResumeEducation();
                BeanUtils.copyProperties(eduDTO, edu);
                edu.setId(null);
                edu.setResumeId(resumeId);
                edu.setSortOrder(i);
                educationMapper.insert(edu);
            }
        }
        
        // 保存项目经历
        if (dto.getProjects() != null) {
            for (int i = 0; i < dto.getProjects().size(); i++) {
                ResumeProjectDTO projDTO = dto.getProjects().get(i);
                ResumeProject proj = new ResumeProject();
                BeanUtils.copyProperties(projDTO, proj);
                proj.setId(null);
                proj.setResumeId(resumeId);
                proj.setSortOrder(i);
                projectMapper.insert(proj);
            }
        }
        
        // 保存技能特长
        if (dto.getSkills() != null) {
            for (int i = 0; i < dto.getSkills().size(); i++) {
                ResumeSkillDTO skillDTO = dto.getSkills().get(i);
                ResumeSkill skill = new ResumeSkill();
                BeanUtils.copyProperties(skillDTO, skill);
                skill.setId(null);
                skill.setResumeId(resumeId);
                skill.setSortOrder(i);
                skillMapper.insert(skill);
            }
        }
        
        // 计算完整度
        calculateCompleteness(resumeId);
        
        return resumeId;
    }

    /**
     * 更新简历基本信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResume(Long id, ResumeDTO dto, Long userId) {
        Resume resume = this.getById(id);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException("无权限修改该简历");
        }
        
        resume.setResumeName(dto.getResumeName());
        resume.setTemplateId(dto.getTemplateId());
        resume.setIsPublic(dto.getIsPublic());
        
        // 更新个人信息
        resume.setAvatar(dto.getAvatar());
        resume.setRealName(dto.getRealName());
        resume.setEmail(dto.getEmail());
        resume.setPhone(dto.getPhone());
        resume.setExpectedPosition(dto.getExpectedPosition());
        resume.setExpectedSalary(dto.getExpectedSalary());
        resume.setExpectedCity(dto.getExpectedCity());
        resume.setAddress(dto.getAddress());
        resume.setHideAvatar(dto.getHideAvatar());
        resume.setSummary(dto.getSummary());
        
        this.updateById(resume);
        
        // 更新工作经历
        if (dto.getWorkExperiences() != null) {
            // 删除旧的工作经历
            workExpMapper.delete(new LambdaQueryWrapper<ResumeWorkExp>().eq(ResumeWorkExp::getResumeId, id));
            // 添加新的工作经历
            for (int i = 0; i < dto.getWorkExperiences().size(); i++) {
                ResumeWorkExpDTO expDTO = dto.getWorkExperiences().get(i);
                ResumeWorkExp exp = new ResumeWorkExp();
                BeanUtils.copyProperties(expDTO, exp);
                exp.setId(null);
                exp.setResumeId(id);
                exp.setSortOrder(i);
                workExpMapper.insert(exp);
            }
        }
        
        // 更新教育经历
        if (dto.getEducations() != null) {
            // 删除旧的教育经历
            educationMapper.delete(new LambdaQueryWrapper<ResumeEducation>().eq(ResumeEducation::getResumeId, id));
            // 添加新的教育经历
            for (int i = 0; i < dto.getEducations().size(); i++) {
                ResumeEducationDTO eduDTO = dto.getEducations().get(i);
                ResumeEducation edu = new ResumeEducation();
                BeanUtils.copyProperties(eduDTO, edu);
                edu.setId(null);
                edu.setResumeId(id);
                edu.setSortOrder(i);
                educationMapper.insert(edu);
            }
        }
        
        // 更新项目经历
        if (dto.getProjects() != null) {
            // 删除旧的项目经历
            projectMapper.delete(new LambdaQueryWrapper<ResumeProject>().eq(ResumeProject::getResumeId, id));
            // 添加新的项目经历
            for (int i = 0; i < dto.getProjects().size(); i++) {
                ResumeProjectDTO projDTO = dto.getProjects().get(i);
                ResumeProject proj = new ResumeProject();
                BeanUtils.copyProperties(projDTO, proj);
                proj.setId(null);
                proj.setResumeId(id);
                proj.setSortOrder(i);
                projectMapper.insert(proj);
            }
        }
        
        // 更新技能特长
        if (dto.getSkills() != null) {
            // 删除旧的技能特长
            skillMapper.delete(new LambdaQueryWrapper<ResumeSkill>().eq(ResumeSkill::getResumeId, id));
            // 添加新的技能特长
            for (int i = 0; i < dto.getSkills().size(); i++) {
                ResumeSkillDTO skillDTO = dto.getSkills().get(i);
                ResumeSkill skill = new ResumeSkill();
                BeanUtils.copyProperties(skillDTO, skill);
                skill.setId(null);
                skill.setResumeId(id);
                skill.setSortOrder(i);
                skillMapper.insert(skill);
            }
        }
        
        // 重新计算完整度
        calculateCompleteness(id);
    }

    /**
     * 获取简历列表（分页）
     */
    @Override
    public IPage<ResumeDTO> getResumeList(Long userId, Integer page, Integer size) {
        Page<Resume> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<Resume> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Resume::getUserId, userId)
                .orderByDesc(Resume::getIsDefault)
                .orderByDesc(Resume::getUpdateTime);
        
        IPage<Resume> resumePage = this.page(pageParam, wrapper);
        
        // 转换为DTO
        Page<ResumeDTO> resultPage = new Page<>(resumePage.getCurrent(), resumePage.getSize(), resumePage.getTotal());
        List<ResumeDTO> dtoList = resumePage.getRecords().stream()
                .map(this::convertToSimpleDTO)
                .collect(Collectors.toList());
        resultPage.setRecords(dtoList);
        
        return resultPage;
    }

    /**
     * 获取简历详情（包含所有附属信息）
     */
    @Override
    public ResumeDTO getResumeDetail(Long id, Long userId) {
        Resume resume = this.getById(id);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException("无权限查看该简历");
        }
        
        ResumeDTO dto = convertToSimpleDTO(resume);
        
        // 加载工作经历
        List<ResumeWorkExp> workExps = workExpMapper.selectList(
                new LambdaQueryWrapper<ResumeWorkExp>()
                        .eq(ResumeWorkExp::getResumeId, id)
                        .orderByAsc(ResumeWorkExp::getSortOrder)
        );
        dto.setWorkExperiences(workExps.stream()
                .map(this::convertWorkExpToDTO)
                .collect(Collectors.toList()));
        
        // 加载教育经历
        List<ResumeEducation> educations = educationMapper.selectList(
                new LambdaQueryWrapper<ResumeEducation>()
                        .eq(ResumeEducation::getResumeId, id)
                        .orderByAsc(ResumeEducation::getSortOrder)
        );
        dto.setEducations(educations.stream()
                .map(this::convertEducationToDTO)
                .collect(Collectors.toList()));
        
        // 加载项目经历
        List<ResumeProject> projects = projectMapper.selectList(
                new LambdaQueryWrapper<ResumeProject>()
                        .eq(ResumeProject::getResumeId, id)
                        .orderByAsc(ResumeProject::getSortOrder)
        );
        dto.setProjects(projects.stream()
                .map(this::convertProjectToDTO)
                .collect(Collectors.toList()));
        
        // 加载技能特长
        List<ResumeSkill> skills = skillMapper.selectList(
                new LambdaQueryWrapper<ResumeSkill>()
                        .eq(ResumeSkill::getResumeId, id)
                        .orderByAsc(ResumeSkill::getSortOrder)
        );
        dto.setSkills(skills.stream()
                .map(this::convertSkillToDTO)
                .collect(Collectors.toList()));
        
        return dto;
    }

    /**
     * 删除简历
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResume(Long id, Long userId) {
        Resume resume = this.getById(id);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除该简历");
        }
        
        // 删除简历及所有附属信息
        this.removeById(id);
        workExpMapper.delete(new LambdaQueryWrapper<ResumeWorkExp>().eq(ResumeWorkExp::getResumeId, id));
        educationMapper.delete(new LambdaQueryWrapper<ResumeEducation>().eq(ResumeEducation::getResumeId, id));
        projectMapper.delete(new LambdaQueryWrapper<ResumeProject>().eq(ResumeProject::getResumeId, id));
        skillMapper.delete(new LambdaQueryWrapper<ResumeSkill>().eq(ResumeSkill::getResumeId, id));
    }

    /**
     * 设置默认简历
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultResume(Long id, Long userId) {
        Resume resume = this.getById(id);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作该简历");
        }
        
        // 取消当前默认简历
        this.lambdaUpdate()
                .eq(Resume::getUserId, userId)
                .set(Resume::getIsDefault, 0)
                .update();
        
        // 设置新的默认简历
        resume.setIsDefault(1);
        this.updateById(resume);
    }

    /**
     * 计算简历完整度
     */
    @Override
    public int calculateCompleteness(Long resumeId) {
        int total = 100;
        int current = 0;
        
        // 基本信息 20分
        Resume resume = this.getById(resumeId);
        if (resume != null && resume.getResumeName() != null) {
            current += 20;
        }
        
        // 工作经历 30分
        long workExpCount = workExpMapper.selectCount(
                new LambdaQueryWrapper<ResumeWorkExp>().eq(ResumeWorkExp::getResumeId, resumeId)
        );
        if (workExpCount > 0) {
            current += 30;
        }
        
        // 教育经历 30分
        long educationCount = educationMapper.selectCount(
                new LambdaQueryWrapper<ResumeEducation>().eq(ResumeEducation::getResumeId, resumeId)
        );
        if (educationCount > 0) {
            current += 30;
        }
        
        // 项目经历 10分
        long projectCount = projectMapper.selectCount(
                new LambdaQueryWrapper<ResumeProject>().eq(ResumeProject::getResumeId, resumeId)
        );
        if (projectCount > 0) {
            current += 10;
        }
        
        // 技能特长 10分
        long skillCount = skillMapper.selectCount(
                new LambdaQueryWrapper<ResumeSkill>().eq(ResumeSkill::getResumeId, resumeId)
        );
        if (skillCount > 0) {
            current += 10;
        }
        
        // 更新简历完整度
        resume.setCompleteness(current);
        this.updateById(resume);
        
        return current;
    }

    /**
     * 增加简历查看次数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long resumeId) {
        Resume resume = this.getById(resumeId);
        if (resume != null) {
            resume.setViewCount(resume.getViewCount() + 1);
            this.updateById(resume);
        }
    }

    /**
     * 批量更新简历状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        this.lambdaUpdate()
                .in(Resume::getId, ids)
                .set(Resume::getStatus, status)
                .update();
    }

    /**
     * 获取简历详情（企业端查看，不验证用户ID）
     */
    @Override
    public ResumeDTO getResumeDetailForCompany(Long resumeId) {
        Resume resume = this.getById(resumeId);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        
        ResumeDTO dto = convertToSimpleDTO(resume);
        
        // 加载工作经历
        List<ResumeWorkExp> workExps = workExpMapper.selectList(
                new LambdaQueryWrapper<ResumeWorkExp>()
                        .eq(ResumeWorkExp::getResumeId, resumeId)
                        .orderByAsc(ResumeWorkExp::getSortOrder)
        );
        dto.setWorkExperiences(workExps.stream()
                .map(this::convertWorkExpToDTO)
                .collect(Collectors.toList()));
        
        // 加载教育经历
        List<ResumeEducation> educations = educationMapper.selectList(
                new LambdaQueryWrapper<ResumeEducation>()
                        .eq(ResumeEducation::getResumeId, resumeId)
                        .orderByAsc(ResumeEducation::getSortOrder)
        );
        dto.setEducations(educations.stream()
                .map(this::convertEducationToDTO)
                .collect(Collectors.toList()));
        
        // 加载项目经历
        List<ResumeProject> projects = projectMapper.selectList(
                new LambdaQueryWrapper<ResumeProject>()
                        .eq(ResumeProject::getResumeId, resumeId)
                        .orderByAsc(ResumeProject::getSortOrder)
        );
        dto.setProjects(projects.stream()
                .map(this::convertProjectToDTO)
                .collect(Collectors.toList()));
        
        // 加载技能特长
        List<ResumeSkill> skills = skillMapper.selectList(
                new LambdaQueryWrapper<ResumeSkill>()
                        .eq(ResumeSkill::getResumeId, resumeId)
                        .orderByAsc(ResumeSkill::getSortOrder)
        );
        dto.setSkills(skills.stream()
                .map(this::convertSkillToDTO)
                .collect(Collectors.toList()));
        
        // 增加查看次数
        incrementViewCount(resumeId);
        
        return dto;
    }

    /**
     * 转换为简单DTO（不包含附属信息）
     */
    private ResumeDTO convertToSimpleDTO(Resume resume) {
        ResumeDTO dto = new ResumeDTO();
        BeanUtils.copyProperties(resume, dto);
        return dto;
    }

    private ResumeWorkExpDTO convertWorkExpToDTO(ResumeWorkExp entity) {
        ResumeWorkExpDTO dto = new ResumeWorkExpDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    private ResumeEducationDTO convertEducationToDTO(ResumeEducation entity) {
        ResumeEducationDTO dto = new ResumeEducationDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    private ResumeProjectDTO convertProjectToDTO(ResumeProject entity) {
        ResumeProjectDTO dto = new ResumeProjectDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    private ResumeSkillDTO convertSkillToDTO(ResumeSkill entity) {
        ResumeSkillDTO dto = new ResumeSkillDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * 获取用户的默认简历
     */
    @Override
    public Resume getDefaultByUserId(Long userId) {
        return this.getOne(
                new LambdaQueryWrapper<Resume>()
                        .eq(Resume::getUserId, userId)
                        .eq(Resume::getIsDefault, 1)
                        .eq(Resume::getStatus, 1)
        );
    }
}
