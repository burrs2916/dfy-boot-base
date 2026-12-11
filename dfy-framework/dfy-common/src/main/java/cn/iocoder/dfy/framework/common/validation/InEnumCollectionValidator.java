package cn.iocoder.dfy.framework.common.validation;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.dfy.framework.common.core.ArrayValuable;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class InEnumCollectionValidator implements ConstraintValidator<InEnum, Collection<?>> {

    private List<?> values;

    @Override
    public void initialize(InEnum annotation) {
        Class<?> clazz = annotation.value();

        // 检查类是否实现了 ArrayValuable 接口
        if (ArrayValuable.class.isAssignableFrom(clazz)) {
            try {
                // 获取枚举常量（因为 ArrayValuable 通常由枚举实现）
                ArrayValuable<?>[] enumConstants = (ArrayValuable<?>[]) clazz.getEnumConstants();
                if (enumConstants != null && enumConstants.length > 0) {
                    this.values = Arrays.asList(enumConstants[0].array());
                } else {
                    this.values = Collections.emptyList();
                }
            } catch (Exception e) {
                // 如果获取枚举常量失败，尝试直接实例化（对于非枚举的 ArrayValuable 实现）
                try {
                    ArrayValuable<?> instance = (ArrayValuable<?>) clazz.getDeclaredConstructor().newInstance();
                    this.values = Arrays.asList(instance.array());
                } catch (Exception ex) {
                    throw new IllegalArgumentException("无法实例化 ArrayValuable 类: " + clazz.getName(), ex);
                }
            }
        } else {
            // 对于没有实现 ArrayValuable 的枚举类，尝试使用 getEnumConstants()
            Object[] enumConstants = clazz.getEnumConstants();
            if (enumConstants != null && enumConstants.length > 0) {
                this.values = Arrays.asList(enumConstants);
            } else {
                throw new IllegalArgumentException("类 " + clazz.getName() + " 必须实现 ArrayValuable 接口或是枚举类");
            }
        }
    }

    @Override
    public boolean isValid(Collection<?> list, ConstraintValidatorContext context) {
        if (list == null) {
            return true;
        }
        // 校验通过
        if (CollUtil.containsAll(values, list)) {
            return true;
        }
        // 校验不通过，自定义提示语句
        context.disableDefaultConstraintViolation(); // 禁用默认的 message 的值
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate()
                .replaceAll("\\{value}", CollUtil.join(list, ","))).addConstraintViolation(); // 重新添加错误提示语句
        return false;
    }

}

