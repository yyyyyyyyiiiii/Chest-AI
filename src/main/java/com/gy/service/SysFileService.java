package com.gy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gy.entity.SysFile;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件 Service 接口
 *
 * @author gy
 */
public interface SysFileService extends IService<SysFile> {

    /**
     * 上传文件
     *
     * @param file 待上传文件
     * @return 文件记录
     */
    SysFile upload(MultipartFile file);

    /**
     * 删除文件
     *
     * @param id 文件ID
     */
    void deleteFile(Long id);

    /**
     * 根据ID获取文件URL
     *
     * @param id 文件ID
     * @return 文件访问URL
     */
    String getFileUrl(Long id);

    /**
     * 根据路径获取完整URL
     *
     * @param filePath 文件相对路径
     * @return 完整访问URL
     */
    String getFileUrl(String filePath);
}
