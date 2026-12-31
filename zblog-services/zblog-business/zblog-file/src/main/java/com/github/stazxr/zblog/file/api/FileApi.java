package com.github.stazxr.zblog.file.api;

import com.github.stazxr.zblog.file.api.model.FileMetadata;
import com.github.stazxr.zblog.file.api.model.UploadFileVo;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

/** 文件操作与业务关联接口 */
public interface FileApi {

    /**
     * 查询文件信息
     *
     * @param fileId 文件编号
     * @return 文件信息，未找到时返回 null
     */
    FileMetadata find(Long fileId);

    /**
     * 打开文件流，由调用方关闭
     *
     * @param fileId 文件编号
     * @return 文件输入流
     * @throws Exception 文件操作失败
     */
    InputStream openStream(Long fileId) throws Exception;

    /**
     * 上传文件
     *
     * @param file 上传文件
     * @param batch 批量文件
     * @return 附件信息
     * @throws Exception 文件操作失败
     */
    List<UploadFileVo> uploadFile(MultipartFile file, MultipartFile[] batch) throws Exception;

    /**
     * 上传文章附件
     *
     * @param file 上传文件
     * @param allowedTypes 允许的文件类型
     * @return 附件信息
     * @throws Exception 文件操作失败
     */
    UploadFileVo uploadArticleFile(MultipartFile file, Set<String> allowedTypes) throws Exception;

    /**
     * 下载或预览文件
     *
     * @param fileId 文件编号
     * @param isDown 是否强制下载
     * @param response 响应对象
     * @throws Exception 文件操作失败
     */
    void downloadFile(Long fileId, Boolean isDown, HttpServletResponse response) throws Exception;

    /**
     * 删除文件
     *
     * @param fileId 文件编号
     */
    void deleteFile(Long fileId);

    /**
     * 建立业务关联
     *
     * @param fileId 文件编号
     * @param businessId 业务编号
     * @param type 关联类型
     */
    void bind(Long fileId, Long businessId, Integer type);

    /**
     * 解除当前关联，保留文件
     *
     * @param businessId 业务编号
     * @param type 关联类型
     */
    void unlink(Long businessId, Integer type);

    /**
     * 删除独占文件并解除关联
     *
     * @param businessId 业务编号
     * @param type 关联类型
     */
    void removeUnshared(Long businessId, Integer type);

    /**
     * 读取历史封面
     *
     * @param articleId 文章编号
     * @param versionId 文章版本编号
     * @return 附件信息
     */
    List<UploadFileVo> versionCovers(Long articleId, Long versionId);

    /**
     * 读取业务附件
     *
     * @param businessId 业务编号
     * @param type 关联类型
     * @return 附件信息
     */
    List<UploadFileVo> selectByBusinessInfo(Long businessId, Integer type);

    /**
     * 保存文章附件快照
     *
     * @param articleId 文章编号
     * @param versionId 文章版本编号
     */
    void snapshotArticle(Long articleId, Long versionId);

    /**
     * 按地址关联作者上传的附件
     *
     * @param articleId 文章编号
     * @param type 关联类型
     * @param owner 上传用户编号
     * @param urls 附件地址集合
     */
    void bindUrls(Long articleId, int type, Long owner, Set<String> urls);
}
