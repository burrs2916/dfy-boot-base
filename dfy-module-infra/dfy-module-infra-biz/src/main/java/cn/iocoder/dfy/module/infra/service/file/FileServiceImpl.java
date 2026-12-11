package cn.iocoder.dfy.module.infra.service.file;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.util.io.FileUtils;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import cn.iocoder.dfy.framework.security.core.LoginUser;
import cn.iocoder.dfy.module.infra.framework.file.core.client.FileClient;
import cn.iocoder.dfy.module.infra.framework.file.core.client.s3.FilePresignedUrlRespDTO;
import cn.iocoder.dfy.module.infra.framework.file.core.utils.FileTypeUtils;
import cn.iocoder.dfy.module.infra.controller.admin.file.vo.file.FileCreateReqVO;
import cn.iocoder.dfy.module.infra.controller.admin.file.vo.file.FilePageReqVO;
import cn.iocoder.dfy.module.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import cn.iocoder.dfy.module.infra.dal.dataobject.file.FileDO;
import cn.iocoder.dfy.module.infra.dal.mysql.file.FileMapper;
import cn.iocoder.dfy.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.dfy.module.system.dal.mysql.user.AdminUserMapper;
import lombok.SneakyThrows;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import static cn.iocoder.dfy.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.dfy.module.infra.enums.ErrorCodeConstants.FILE_NOT_EXISTS;

/**
 * 文件 Service 实现类
 *
 * @author 鼎飞益智源码
 */
@Service
public class FileServiceImpl implements FileService {

    @Resource
    private FileConfigService fileConfigService;

    @Resource
    private FileMapper fileMapper;

    @Resource
    private AdminUserMapper userMapper;

    @Override
    public PageResult<FileDO> getFilePage(FilePageReqVO pageReqVO) {
        return fileMapper.selectPage(pageReqVO);
    }

    @Override
    @SneakyThrows
    public String createFile(String name, String path, byte[] content) {
        // 获取文件类型
        String type = FileTypeUtils.getMineType(content, name);

        // 如果 path 为空，根据前端的命名规则生成文件路径
        if (StrUtil.isEmpty(path)) {
            // 如果有文件名，使用文件名的扩展名
            String fileExt = null;
            if (StrUtil.isNotEmpty(name)) {
                int lastDotIndex = name.lastIndexOf('.');
                if (lastDotIndex > 0) {
                    fileExt = name.substring(lastDotIndex + 1);
                }
            }

            // 如果没有从文件名获取到扩展名，尝试从 MIME 类型获取
            if (StrUtil.isEmpty(fileExt)) {
                fileExt = type.split("/").length > 1 ? type.split("/")[1] : "bin";
            }

            // 生成时间戳和随机字符串
            long timestamp = System.currentTimeMillis();
            String randomStr = RandomUtil.randomString(6); // 使用 Hutool 的 RandomUtil 生成随机字符串

            // 构建文件路径，格式与前端一致：upload_[时间戳]_[随机字符串].[扩展名]
            path = String.format("upload_%d_%s.%s", timestamp, randomStr, fileExt);
        }

        // 如果 name 为空，则使用 path 填充
        if (StrUtil.isEmpty(name)) {
            name = path;
        }

        // 上传到文件存储器
        FileClient client = fileConfigService.getMasterFileClient();

        Assert.notNull(client, "客户端(master) 不能为空");
        String url = client.upload(content, path, type);

        AdminUserDO userDO = new AdminUserDO();
        userDO.setAvatar(url);
        SecurityContext context = SecurityContextHolder.getContext();
        // 获取认证对象
        Authentication authentication = context.getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            // 强转为自定义的 LoginUser 类型
            Object principal = authentication.getPrincipal();
            if (principal instanceof LoginUser){
                LoginUser loginUser = (LoginUser) principal;
                userDO.setId(loginUser.getId());
            }
        }

        // 保存到数据库
        FileDO file = new FileDO();
        file.setConfigId(client.getId());
        file.setName(name);
        file.setPath(path);
        file.setUrl(url);
        file.setType(type);
        file.setSize(content.length);
        fileMapper.insert(file);
        userMapper.updateAvatarById(userDO);
        return url;
    }


    @Override
    public Long createFile(FileCreateReqVO createReqVO) {
        FileDO file = BeanUtils.toBean(createReqVO, FileDO.class);
        AdminUserDO userDO = new AdminUserDO();
        userDO.setAvatar(createReqVO.getUrl());
        SecurityContext context = SecurityContextHolder.getContext();
        // 获取认证对象
        Authentication authentication = context.getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            // 强转为自定义的 LoginUser 类型
            Object principal = authentication.getPrincipal();
            if (principal instanceof LoginUser){
                LoginUser loginUser = (LoginUser) principal;
                userDO.setId(loginUser.getId());
            }
        }
        fileMapper.insert(file);
        userMapper.updateAvatarById(userDO);
        return file.getId();
    }

    @Override
    public void deleteFile(Long id) throws Exception {
        // 校验存在
        FileDO file = validateFileExists(id);

        // 从文件存储器中删除
        FileClient client = fileConfigService.getFileClient(file.getConfigId());
        Assert.notNull(client, "客户端({}) 不能为空", file.getConfigId());
        client.delete(file.getPath());

        // 删除记录
        fileMapper.deleteById(id);
    }

    private FileDO validateFileExists(Long id) {
        FileDO fileDO = fileMapper.selectById(id);
        if (fileDO == null) {
            throw exception(FILE_NOT_EXISTS);
        }
        return fileDO;
    }

    @Override
    public byte[] getFileContent(Long configId, String path) throws Exception {
        FileClient client = fileConfigService.getFileClient(configId);
        Assert.notNull(client, "客户端({}) 不能为空", configId);
        return client.getContent(path);
    }

    @Override
    public FilePresignedUrlRespVO getFilePresignedUrl(String path) throws Exception {
        FileClient fileClient = fileConfigService.getMasterFileClient();
        FilePresignedUrlRespDTO presignedObjectUrl = fileClient.getPresignedObjectUrl(path);
        return BeanUtils.toBean(presignedObjectUrl, FilePresignedUrlRespVO.class,
                object -> object.setConfigId(fileClient.getId()));
    }

    @Override
    @SneakyThrows
    public String createFileOnly(String name, String path, byte[] content) {
        String type = FileTypeUtils.getMineType(content, name);

        if (StrUtil.isEmpty(path)) {
            String fileExt = null;
            if (StrUtil.isNotEmpty(name)) {
                int lastDotIndex = name.lastIndexOf('.');
                if (lastDotIndex > 0) {
                    fileExt = name.substring(lastDotIndex + 1);
                }
            }

            if (StrUtil.isEmpty(fileExt)) {
                fileExt = type.split("/").length > 1 ? type.split("/")[1] : "bin";
            }

            long timestamp = System.currentTimeMillis();
            String randomStr = RandomUtil.randomString(6);
            path = String.format("upload_%d_%s.%s", timestamp, randomStr, fileExt);
        }

        if (StrUtil.isEmpty(name)) {
            name = path;
        }

        FileClient client = fileConfigService.getMasterFileClient();
        Assert.notNull(client, "客户端(master) 不能为空");
        String url = client.upload(content, path, type);

        FileDO file = new FileDO();
        file.setConfigId(client.getId());
        file.setName(name);
        file.setPath(path);
        file.setUrl(url);
        file.setType(type);
        file.setSize(content.length);
        fileMapper.insert(file);

        return url;
    }

}
