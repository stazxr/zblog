package com.github.stazxr.zblog.file.api.impl;

import com.github.stazxr.zblog.file.api.model.FileMetadata;
import com.github.stazxr.zblog.file.api.model.UploadFileVo;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.List;
import java.util.Set;
import com.github.stazxr.zblog.file.api.FileApi;
import com.github.stazxr.zblog.file.mapper.FileMapper;
import com.github.stazxr.zblog.file.mapper.FileRelationMapper;
import com.github.stazxr.zblog.file.domain.entity.FileRelation;
import com.github.stazxr.zblog.file.domain.vo.FileVo;
import com.github.stazxr.zblog.file.service.FileService;
import com.github.stazxr.zblog.foundation.file.handler.FileHandlerEnum;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 文件模块对内服务 */
@Service
public class FileApiImpl implements FileApi {
    private final FileMapper files;
    private final FileRelationMapper relations;
    private final FileService service;

    public FileApiImpl(FileMapper files, FileRelationMapper relations, FileService service) {
        this.files = files;
        this.relations = relations;
        this.service = service;
    }

    @Override
    public FileMetadata find(Long fileId) {
        FileVo file = files.selectFileDetailById(fileId);
        if (file == null) {
            return null;
        }
        FileMetadata result = new FileMetadata();
        result.setCreateUser(file.getCreateUser());
        result.setFilename(file.getFilename());
        result.setFileType(file.getFileType());
        result.setFileAccessUrl(file.getFileAccessUrl());
        return result;
    }

    @Override
    public InputStream openStream(Long fileId) throws Exception {
        FileVo file = files.selectFileDetailById(fileId);
        if (file == null) {
            throw new java.io.FileNotFoundException(String.valueOf(fileId));
        }
        return FileHandlerEnum.instance(file.getUploadType()).getFileStream(file.getFileAbsolutePath());
    }

    @Override
    public List<UploadFileVo> uploadFile(MultipartFile file, MultipartFile[] batch) throws Exception {
        return service.uploadFile(file, batch);
    }

    @Override
    public UploadFileVo uploadArticleFile(MultipartFile file, Set<String> allowedTypes) throws Exception {
        return service.uploadArticleFile(file, allowedTypes);
    }

    @Override
    public void downloadFile(Long fileId, Boolean isDown, HttpServletResponse response) throws Exception {
        service.downloadFile(fileId, isDown, response);
    }

    @Override
    public void deleteFile(Long fileId) {
        service.deleteFile(fileId);
    }

    @Override
    public void bind(Long fileId, Long businessId, Integer type) {
        FileRelation link = new FileRelation();
        link.setFileId(fileId);
        link.setBusinessId(businessId);
        link.setBusinessType(type);
        relations.insert(link);
    }

    @Override
    public void unlink(Long businessId, Integer type) {
        relations.deleteByBusinessInfo(businessId, type);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeUnshared(Long businessId, Integer type) {
        files.deleteByBusinessInfo(businessId, type);
        relations.deleteByBusinessInfo(businessId, type);
    }

    @Override
    public List<UploadFileVo> versionCovers(Long articleId, Long versionId) {
        return relations.versionCovers(articleId, versionId);
    }

    @Override
    public List<UploadFileVo> selectByBusinessInfo(Long businessId, Integer type) {
        return relations.selectByBusinessInfo(businessId, type);
    }

    @Override
    public void snapshotArticle(Long articleId, Long versionId) {
        relations.snapshotArticle(articleId, versionId);
    }

    @Override
    public void bindUrls(Long articleId, int type, Long owner, Set<String> urls) {
        relations.bindUrls(articleId, type, owner, urls);
    }
}
