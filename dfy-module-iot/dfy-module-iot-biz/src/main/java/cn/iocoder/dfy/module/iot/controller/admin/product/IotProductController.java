package cn.iocoder.dfy.module.iot.controller.admin.product;

import cn.hutool.core.io.IoUtil;
import cn.iocoder.dfy.framework.common.util.collection.MapUtils;
import cn.iocoder.dfy.module.infra.api.file.FileApi;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.product.IotProductPageReqVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.product.IotProductRespVO;
import cn.iocoder.dfy.module.iot.controller.admin.product.vo.product.IotProductSaveReqVO;
import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductCategoryDO;
import cn.iocoder.dfy.module.iot.service.device.IotDeviceService;
import cn.iocoder.dfy.module.iot.service.product.IotProductCategoryService;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import java.util.*;
import java.io.IOException;
import cn.iocoder.dfy.framework.common.pojo.PageParam;
import cn.iocoder.dfy.framework.common.pojo.PageResult;
import cn.iocoder.dfy.framework.common.pojo.CommonResult;
import cn.iocoder.dfy.framework.common.util.object.BeanUtils;
import static cn.iocoder.dfy.framework.common.pojo.CommonResult.success;
import cn.iocoder.dfy.framework.excel.core.util.ExcelUtils;
import cn.iocoder.dfy.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.dfy.framework.apilog.core.enums.OperateTypeEnum.*;
import static cn.iocoder.dfy.framework.common.util.collection.CollectionUtils.convertList;

import cn.iocoder.dfy.module.iot.dal.dataobject.product.IotProductDO;
import cn.iocoder.dfy.module.iot.service.product.IotProductService;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

@Tag(name = "管理后台 - IoT 产品")
@RestController
@RequestMapping("/iot/product")
@Validated
public class IotProductController {

    @Resource
    private IotProductService productService;

    @Resource
    private IotProductCategoryService categoryService;

    @Resource
    private IotDeviceService deviceService;

    @Resource
    private FileApi fileApi;

    @PostMapping("/upload")
    @Operation(summary = "上传产品图片")
    public CommonResult<String> uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        byte[] content = IoUtil.readBytes(file.getInputStream());
        String url = fileApi.createFileOnly(file.getOriginalFilename(), null, content);
        return success(url);
    }

    @PostMapping("/create")
    @Operation(summary = "创建IoT 产品")
    @PreAuthorize("@ss.hasPermission('iot:product:create')")
    public CommonResult<Long> createProduct(@Valid @RequestBody IotProductSaveReqVO createReqVO) {
        return success(productService.createProduct(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新IoT 产品")
    @PreAuthorize("@ss.hasPermission('iot:product:update')")
    public CommonResult<Boolean> updateProduct(@Valid @RequestBody IotProductSaveReqVO updateReqVO) {
        productService.updateProduct(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除IoT 产品")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('iot:product:delete')")
    public CommonResult<Boolean> deleteProduct(@RequestParam("id") Long id) {
        productService.deleteProduct(id);
        return success(true);
    }


    @GetMapping("/get")
    @Operation(summary = "获得产品")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('iot:product:query')")
    public CommonResult<IotProductRespVO> getProduct(@RequestParam("id") Long id) {
        IotProductDO product = productService.getProduct(id);
        IotProductCategoryDO category = categoryService.getProductCategory(product.getCategoryId());
        
        Long productCode = product.getProductCode().longValue();
        Long onlineCount = deviceService.getDeviceCountByProductCodeAndState(productCode, 1);
        Long offlineCount = deviceService.getDeviceCountByProductCodeAndState(productCode, 0);
        Long deviceCount = onlineCount + offlineCount;
        
        return success(BeanUtils.toBean(product, IotProductRespVO.class, bean -> {
            if (category != null) {
                bean.setCategoryName(category.getName());
            }
            bean.setDeviceCount(deviceCount);
            bean.setOnlineCount(onlineCount);
            bean.setOfflineCount(offlineCount);
        }));
    }

    @GetMapping("/page")
    @Operation(summary = "获得IoT产品分页")
    @PreAuthorize("@ss.hasPermission('iot:product:query')")
    public CommonResult<PageResult<IotProductRespVO>> getProductPage(@Valid IotProductPageReqVO pageReqVO) {
        PageResult<IotProductDO> pageResult = productService.getProductPage(pageReqVO);
        // 拼接数据
        Map<Long, IotProductCategoryDO> categoryMap = categoryService.getProductCategoryMap(
                convertList(pageResult.getList(), IotProductDO::getCategoryId));
        return success(BeanUtils.toBean(pageResult, IotProductRespVO.class, bean -> {
            MapUtils.findAndThen(categoryMap, bean.getCategoryId(),
                    category -> bean.setCategoryName(category.getName()));
        }));

    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出IoT 产品 Excel")
    @PreAuthorize("@ss.hasPermission('iot:product:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProductExcel(@Valid IotProductPageReqVO pageReqVO,
                                   HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<IotProductDO> list = productService.getProductPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "IoT 产品.xls", "数据", IotProductRespVO.class,
                BeanUtils.toBean(list, IotProductRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获取产品的精简信息列表", description = "主要用于前端的下拉选项")
    public CommonResult<List<IotProductRespVO>> getSimpleProductList() {
        List<IotProductDO> list = productService.getProductList();
        return success(convertList(list, product ->
                new IotProductRespVO().setId(product.getId()).setName(product.getName())
                        .setProductKey(product.getProductKey())
                        .setProductCode(product.getProductCode())
                        .setCompanyName(product.getCompanyName())
                        .setCategoryId(product.getCategoryId())
                        .setDeviceType(product.getDeviceType())
                        .setProtocolType(product.getProtocolType())
                        .setDescription(product.getDescription())
                        .setIcon(product.getIcon())
                        .setPicUrl(product.getPicUrl())));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新产品状态")
    @Parameter(name = "id", description = "编号", required = true)
    @Parameter(name = "status", description = "状态", required = true)
    @PreAuthorize("@ss.hasPermission('iot:product:update')")
    public CommonResult<Boolean> updateProductStatus(@RequestParam("id") Long id,
                                                     @RequestParam("status") Integer status) {
        productService.updateProductStatus(id, status);
        return success(true);
    }

    @GetMapping("/get-by-code")
    @Operation(summary = "根据产品编码获得产品")
    @Parameter(name = "productCode", description = "产品编码", required = true, example = "18")
    @PreAuthorize("@ss.hasPermission('iot:product:query')")
    public CommonResult<IotProductRespVO> getProductByCode(@RequestParam("productCode") Integer productCode) {
        IotProductDO product = productService.getProductByCode(productCode);
        if (product == null) {
            return success(null);
        }
        IotProductCategoryDO category = categoryService.getProductCategory(product.getCategoryId());
        return success(BeanUtils.toBean(product, IotProductRespVO.class, bean -> {
            if (category != null) {
                bean.setCategoryName(category.getName());
            }
        }));
    }

    @GetMapping("/category-counts")
    @Operation(summary = "获取各分类的产品数量")
    @PreAuthorize("@ss.hasPermission('iot:product:query')")
    public CommonResult<Map<Long, Long>> getCategoryProductCounts() {
        return success(productService.getCategoryProductCounts());
    }


}