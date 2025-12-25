package com.niit.hht.modules.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hht.modules.system.entity.SysFile;
import com.niit.hht.modules.system.mapper.SysFileMapper;
import com.niit.hht.modules.system.service.SysFileService;
import org.springframework.stereotype.Service;

@Service
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements SysFileService {
}
