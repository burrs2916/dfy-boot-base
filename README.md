# DFY Boot Base 开发手册

<div align="center">
  
![版本](https://img.shields.io/badge/版本-v2.0.0-blue)
![JDK](https://img.shields.io/badge/JDK-8+-green)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.x-brightgreen)
![许可证](https://img.shields.io/badge/许可证-MIT-orange)

</div>

## 📑 目录

- [项目简介](#-项目简介)
- [核心模块解读](#-核心模块解读)
- [开发指南](#-开发指南)
- [部署与运维](#-部署与运维)
- [最佳实践](#-最佳实践)
- [常见问题](#-常见问题)
- [项目信息](#-项目信息)

## 🚀 项目简介

DFY Boot Base 是一个基于 Spring Boot 的企业级开发框架，旨在提供一套完整的、标准化的开发基础设施，帮助开发团队快速构建高质量的企业级应用。

### 💡 核心特性

- **模块化架构**：清晰的模块划分，便于扩展和维护
- **统一认证授权**：基于 Spring Security 的完整安全体系
- **通用功能封装**：丰富的工具类和通用组件
- **最佳实践集成**：集成业界成熟的开发规范和技术方案
- **完善的文档**：详细的开发文档和使用示例

### 🔧 技术栈

| 类别 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 基础框架 | Spring Boot | 2.x | 应用基础框架 |
| 安全框架 | Spring Security | 5.x | 认证和授权 |
| 数据访问 | MyBatis-Plus | 3.x | ORM框架 |
| 数据库 | MySQL | 5.7+ | 关系型数据库 |
| 缓存 | Redis | 5.x | 分布式缓存 |
| 消息队列 | RocketMQ | 4.x | 异步消息处理 |
| 工具库 | Lombok | 1.18.x | 简化代码 |
| 工具库 | MapStruct | 1.4.x | 对象映射 |
| 构建工具 | Maven | 3.6+ | 项目构建管理 |

## 📦 核心模块解读

### 1️⃣ dfy-framework (框架核心)

这是整个框架的核心部分，提供了基础设施和通用功能。

#### 1.1 dfy-common (通用模块)

**功能定位**：提供全局通用的工具类、接口和基础组件，是其他所有模块的基础依赖。

**核心包结构**：

| 包名 | 功能描述 | 关键类/接口 |
|------|---------|------------|
| `core` | 核心接口定义 | `IntArrayValuable`: 提供整型数组值的接口，常用于枚举类 |
| `enums` | 通用枚举定义 | `CommonStatusEnum`: 通用状态枚举，如启用/禁用状态 |
| `exception` | 异常处理体系 | `ServiceException`: 业务异常基类，支持错误码和国际化 |
| `util` | 工具类集合 | `DateUtils`: 日期处理<br>`StringUtils`: 字符串操作<br>`CollectionUtils`: 集合操作 |

**使用示例**：

```java
// 使用工具类
String formattedDate = DateUtils.format(new Date(), "yyyy-MM-dd");

// 使用通用枚举
if (user.getStatus().equals(CommonStatusEnum.ENABLE.getValue())) {
    // 处理启用状态的用户
}

// 抛出业务异常
throw new ServiceException(USER_NOT_FOUND);
```

**设计亮点**：
- 统一的异常处理机制，便于全局异常处理
- 丰富的工具类，避免重复造轮子
- 通用接口定义，提高代码复用性

#### 1.2 dfy-spring-boot-starter-security (安全模块)

**功能定位**：基于Spring Security的认证授权实现，提供统一的安全控制机制。

**核心组件**：

| 组件名称 | 功能描述 | 实现原理 |
|---------|---------|---------|
| `TokenAuthenticationFilter` | JWT认证过滤器 | 拦截请求，解析JWT令牌，设置认证信息 |
| `SecurityFrameworkService` | 权限服务接口 | 定义权限检查的统一接口，支持多种权限模型 |
| `TransmittableThreadLocalSecurityContextHolderStrategy` | 安全上下文策略 | 支持线程间安全上下文传递，适用于异步场景 |

**配置示例**：

```java
@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.authorizeRequests()
            .antMatchers("/public/**").permitAll()
            .anyRequest().authenticated()
            .and().csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
            
        // 添加JWT过滤器
        http.addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }
}
```

**权限使用示例**：

```java
// 方法级权限控制
@PreAuthorize("@ss.hasPermission('system:user:query')")
public User getUser(Long id) {
    return userMapper.selectById(id);
}
```

**设计亮点**：
- 无状态认证，适合分布式系统
- 灵活的权限模型，支持角色和细粒度权限控制
- 可扩展的安全上下文，支持复杂业务场景

### 2️⃣ dfy-module-system (系统模块)

系统模块提供了核心的业务功能，包括用户管理、权限管理等基础功能。

#### 2.1 系统API (dfy-module-system-api)

**功能定位**：定义系统模块对外提供的接口，是系统模块与其他模块交互的桥梁。

**核心接口**：

| 接口名称 | 功能描述 | 主要方法 |
|---------|---------|---------|
| `AdminUserApi` | 管理员用户服务 | `getUser`: 获取用户信息<br>`validatePassword`: 验证用户密码 |
| `PermissionApi` | 权限服务 | `hasPermission`: 检查用户是否有指定权限<br>`getRoleList`: 获取用户角色列表 |
| `DictDataApi` | 字典服务 | `getDictData`: 获取字典数据<br>`parseDictData`: 解析字典值 |
| `OAuth2TokenApi` | OAuth2认证服务 | `createAccessToken`: 创建访问令牌<br>`removeToken`: 移除令牌 |

**使用示例**：

```java
@Autowired
private AdminUserApi adminUserApi;

public void processUser(Long userId) {
    // 调用API获取用户信息
    AdminUserRespDTO user = adminUserApi.getUser(userId);
    if (user == null) {
        throw new ServiceException(USER_NOT_FOUND);
    }
    
    // 业务处理...
}
```

**设计亮点**：
- 接口与实现分离，便于模块间解耦
- 统一的API定义，规范模块间交互
- DTO对象传输，避免领域对象泄露

#### 2.2 系统实现 (dfy-module-system-biz)

**功能定位**：实现系统模块的具体业务逻辑，包括控制器、服务和数据访问层。

**分层结构**：

| 层次 | 包路径 | 职责 |
|------|-------|------|
| 控制器层 | `controller.admin` | 处理HTTP请求，参数校验，返回结果 |
| 服务层 | `service` | 实现业务逻辑，事务控制 |
| 数据访问层 | `dal` | 数据库操作，ORM映射 |

**典型业务流程**：

```java
// 控制器层
@RestController
@RequestMapping("/system/user")
public class AdminUserController {
    
    @Autowired
    private AdminUserService userService;
    
    @PostMapping("/create")
    public Result<Long> createUser(@Valid @RequestBody UserCreateReqVO reqVO) {
        return Result.success(userService.createUser(reqVO));
    }
}

// 服务层
@Service
public class AdminUserServiceImpl implements AdminUserService {
    
    @Autowired
    private AdminUserMapper userMapper;
    
    @Transactional
    public Long createUser(UserCreateReqVO reqVO) {
        // 1. 校验用户名唯一性
        validateUsernameUnique(reqVO.getUsername());
        
        // 2. 创建用户对象
        AdminUserDO user = UserConvert.INSTANCE.convert(reqVO);
        user.setPassword(passwordEncoder.encode(reqVO.getPassword()));
        
        // 3. 插入数据库
        userMapper.insert(user);
        
        // 4. 返回用户ID
        return user.getId();
    }
}
```

**设计亮点**：
- 清晰的分层结构，职责明确
- 统一的返回结果封装
- 参数校验与业务逻辑分离

### 3️⃣ dfy-module-infra (基础设施模块)

**功能定位**：提供各种基础设施服务，如邮件、短信、文件存储等。

**核心服务**：

| 服务名称 | 功能描述 | 关键特性 |
|---------|---------|---------|
| 邮件服务 | 发送各类邮件通知 | 模板支持、异步发送、发送记录 |
| 短信服务 | 发送手机短信 | 多渠道支持、验证码功能、限流控制 |
| 文件服务 | 文件上传与管理 | 本地存储、云存储、文件分类 |
| 社交登录 | 第三方账号登录 | 微信、QQ、GitHub等多平台支持 |

**使用示例**：

```java
// 邮件服务
@Autowired
private MailService mailService;

public void sendWelcomeEmail(String to, String username) {
    Map<String, Object> params = new HashMap<>();
    params.put("username", username);
    
    mailService.sendTemplateMail(to, "欢迎注册", "welcome-template", params);
}

// 文件服务
@Autowired
private FileService fileService;

public String uploadAvatar(MultipartFile file, Long userId) {
    return fileService.uploadFile(file, "avatar", userId.toString());
}
```

**设计亮点**：
- 统一的服务接口，屏蔽底层实现差异
- 可配置的多种实现方式，适应不同场景
- 完善的异常处理和日志记录

## 📝 开发指南

### 自定义注解

DFY框架提供了多种自定义注解，简化开发流程。

#### 1. 校验注解

| 注解名称 | 功能描述 | 使用场景 |
|---------|---------|---------|
| `@Mobile` | 手机号格式校验 | 用户注册、信息修改等需要验证手机号的场景 |
| `@InEnum` | 枚举值校验 | 确保参数值在指定枚举范围内 |

**使用示例**：

```java
public class UserRegisterReqVO {
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @Mobile(message = "手机号格式不正确")
    private String mobile;
    
    @InEnum(value = UserTypeEnum.class, message = "用户类型不正确")
    private Integer userType;
}
```

#### 2. 业务注解

| 注解名称 | 功能描述 | 使用场景 |
|---------|---------|---------|
| `@OperateLog` | 操作日志记录 | 需要记录用户操作的接口，如增删改操作 |
| `@RequiresPermissions` | 权限控制 | 需要进行权限校验的方法 |

**使用示例**：

```java
@RestController
@RequestMapping("/system/user")
public class AdminUserController {
    
    @OperateLog(module = "用户管理", type = "创建用户")
    @PostMapping("/create")
    public Result<Long> createUser(@RequestBody UserCreateReqVO reqVO) {
        return Result.success(userService.createUser(reqVO));
    }
    
    @RequiresPermissions("system:user:delete")
    @DeleteMapping("/delete")
    public Result<Boolean> deleteUser(@RequestParam("id") Long id) {
        userService.deleteUser(id);
        return Result.success(true);
    }
}
```

### 重要工具类

框架提供了丰富的工具类，帮助开发者高效完成常见任务。

#### 1. 日期处理工具

| 工具类名称 | 主要功能 | 使用场景 |
|-----------|---------|---------|
| `DateUtils` | 日期格式转换、计算、比较 | 日期展示、日期范围计算 |
| `LocalDateTimeUtils` | JDK8日期API增强 | 现代Java应用的日期处理 |

**使用示例**：

```java
// 格式化日期
String dateStr = DateUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss");

// 日期计算
Date tomorrow = DateUtils.addDays(new Date(), 1);

// JDK8日期处理
LocalDateTime now = LocalDateTimeUtils.now();
String formatted = LocalDateTimeUtils.formatNow();
```

#### 2. 集合处理工具

| 工具类名称 | 主要功能 | 使用场景 |
|-----------|---------|---------|
| `CollectionUtils` | 集合判空、转换、操作 | 集合数据处理 |
| `MapUtils` | Map操作、转换、判断 | 键值对数据处理 |

**使用示例**：

```java
// 集合判空
if (CollectionUtils.isEmpty(userList)) {
    return Collections.emptyList();
}

// 集合转换
List<UserVO> voList = CollectionUtils.convertList(userList, user -> {
    UserVO vo = new UserVO();
    vo.setId(user.getId());
    vo.setUsername(user.getUsername());
    return vo;
});

// Map操作
Map<Long, User> userMap = MapUtils.convertMap(userList, User::getId);
```

#### 3. 缓存工具

| 工具类名称 | 主要功能 | 使用场景 |
|-----------|---------|---------|
| `CacheUtils` | 缓存操作封装 | 数据缓存、接口加速 |
| `RedisUtils` | Redis操作封装 | 分布式缓存、计数器 |

**使用示例**：

```java
// 获取缓存，不存在则计算
User user = CacheUtils.get(USER_CACHE, userId, () -> {
    return userMapper.selectById(userId);
});

// Redis操作
RedisUtils.set("user:" + userId, userJson, 30, TimeUnit.MINUTES);
String userJson = RedisUtils.get("user:" + userId);
```

## 🔍 开发规范

### 分层规范

DFY框架采用经典的多层架构，每层有明确的职责划分：

| 层次 | 职责 | 关键点 |
|------|------|-------|
| **Controller** | 接收请求，参数校验，结果封装 | 不包含业务逻辑，只做参数转换和校验 |
| **Service** | 业务逻辑实现，事务控制 | 实现核心业务规则，保证数据一致性 |
| **DAO/Mapper** | 数据访问，ORM映射 | 只负责数据库操作，不包含业务逻辑 |

**最佳实践**：

```java
// Controller层 - 只关注请求处理
@PostMapping("/create")
public Result<Long> createUser(@Valid @RequestBody UserCreateReqVO reqVO) {
    // 参数已通过@Valid注解校验
    return Result.success(userService.createUser(reqVO));
}

// Service层 - 实现业务逻辑
@Transactional(rollbackFor = Exception.class)
public Long createUser(UserCreateReqVO reqVO) {
    // 业务规则校验
    validateUserBusinessRules(reqVO);
    
    // 数据处理和持久化
    AdminUserDO user = UserConvert.INSTANCE.convert(reqVO);
    userMapper.insert(user);
    
    // 关联数据处理
    handleUserRoles(user.getId(), reqVO.getRoleIds());
    
    return user.getId();
}

// DAO层 - 只关注数据访问
@Mapper
public interface AdminUserMapper extends BaseMapper<AdminUserDO> {
    AdminUserDO selectByUsername(String username);
}
```

### 异常处理规范

统一的异常处理机制是保证系统稳定性和可维护性的关键：

| 异常类型 | 使用场景 | 处理方式 |
|---------|---------|---------|
| `ServiceException` | 业务逻辑异常 | 包含错误码，由全局异常处理器处理 |
| `ValidationException` | 参数校验异常 | 由Spring MVC异常处理机制处理 |
| 系统异常 | 不可预期的系统错误 | 记录详细日志，返回通用错误信息 |

**最佳实践**：

```java
// 业务异常定义
public interface ErrorCodeConstants {
    ErrorCode USER_NOT_FOUND = new ErrorCode(1001001000, "用户不存在");
    ErrorCode USERNAME_EXISTS = new ErrorCode(1001001001, "用户名已存在");
}

// 业务异常抛出
public void validateUserExists(Long userId) {
    if (userMapper.selectById(userId) == null) {
        throw new ServiceException(USER_NOT_FOUND);
    }
}

// 全局异常处理
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ServiceException.class)
    public Result<?> handleServiceException(ServiceException ex) {
        return Result.error(ex.getCode(), ex.getMessage());
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleValidationException(MethodArgumentNotValidException ex) {
        BindingResult bindingResult = ex.getBindingResult();
        String message = bindingResult.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return Result.error(VALIDATION_ERROR.getCode(), message);
    }
}
```

### API设计规范

良好的API设计是系统可扩展性和可维护性的基础：

| 规范点 | 说明 | 示例 |
|-------|------|------|
| 接口定义与实现分离 | 接口定义在`-api`模块，实现在`-biz`模块 | `UserApi`定义在api模块，`UserApiImpl`实现在biz模块 |
| 版本控制 | API变更需维护版本号 | `/api/v1/users`, `/api/v2/users` |
| 参数校验 | 使用JSR-303注解进行参数校验 | `@NotNull`, `@Size`, `@Pattern` |
| 统一返回格式 | 所有API返回统一的数据结构 | `Result<T>` 包含code, msg, data |

**最佳实践**：

```java
// API接口定义 (在api模块)
public interface UserApi {
    /**
     * 获取用户信息
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    UserRespDTO getUser(Long id);
    
    /**
     * 创建用户
     * 
     * @param createReqDTO 创建参数
     * @return 用户ID
     */
    Long createUser(UserCreateReqDTO createReqDTO);
}

// API实现 (在biz模块)
@Service
public class UserApiImpl implements UserApi {
    
    @Autowired
    private UserService userService;
    
    @Override
    public UserRespDTO getUser(Long id) {
        UserDO user = userService.getUser(id);
        return UserConvert.INSTANCE.convert(user);
    }
    
    @Override
    public Long createUser(UserCreateReqDTO createReqDTO) {
        UserCreateReqVO reqVO = UserConvert.INSTANCE.convert(createReqDTO);
        return userService.createUser(reqVO);
    }
}
```

## 🛠 部署与运维

### 多环境配置

DFY框架支持多环境配置，便于在不同环境中灵活部署：

| 环境 | 配置文件 | 激活方式 |
|------|---------|---------|
| 开发环境 | application-dev.yml | `-Dspring.profiles.active=dev` |
| 测试环境 | application-test.yml | `-Dspring.profiles.active=test` |
| 生产环境 | application-prod.yml | `-Dspring.profiles.active=prod` |

**配置示例**：

```yaml
# 开发环境配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/dfy?useSSL=false
    username: root
    password: root
  redis:
    host: localhost
    port: 6379
    
# 日志配置
logging:
  level:
    cn.iocoder.dfy: debug
```

### 生产环境部署建议

| 方面 | 建议 | 说明 |
|------|------|------|
| 安全 | 启用HTTPS | 保护数据传输安全 |
| 性能 | 配置JVM参数 | 根据服务器资源调整内存和GC |
| 可靠性 | 设置连接池参数 | 避免资源耗尽 |
| 监控 | 启用监控端点 | 实时监控应用状态 |

**部署脚本示例**：

```bash
#!/bin/bash

# 环境变量
JAVA_OPTS="-Xms2g -Xmx2g -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=256m -XX:+UseG1GC"
SPRING_OPTS="--spring.profiles.active=prod --server.port=8080"

# 启动应用
nohup java $JAVA_OPTS -jar dfy-application.jar $SPRING_OPTS > /dev/null 2>&1 &

# 记录PID
echo $! > app.pid
```

### Docker部署

使用Docker可以简化部署流程，保证环境一致性：

**Dockerfile**:

```dockerfile
FROM openjdk:8-jdk-alpine
VOLUME /tmp
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app.jar"]
```

**Docker Compose**:

```yaml
version: '3'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/dfy?useSSL=false
    depends_on:
      - mysql
      - redis
  
  mysql:
    image: mysql:5.7
    environment:
      - MYSQL_ROOT_PASSWORD=root
      - MYSQL_DATABASE=dfy
    volumes:
      - mysql-data:/var/lib/mysql
  
  redis:
    image: redis:6
    volumes:
      - redis-data:/data

volumes:
  mysql-data:
  redis-data:
```

## 📊 监控运维

### 应用监控

DFY框架集成了多种监控工具，帮助实时掌握应用状态：

| 工具 | 功能 | 配置方式 |
|------|------|---------|
| Spring Boot Actuator | 健康检查、指标收集 | 添加依赖并配置端点暴露 |
| Prometheus + Grafana | 指标可视化、告警 | 配置Prometheus抓取端点 |
| SkyWalking | 分布式追踪、性能分析 | 添加Java Agent |

**Actuator配置**:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
```

### 日志管理

完善的日志系统是问题排查的关键：

| 组件 | 功能 | 使用场景 |
|------|------|---------|
| Logback | 日志记录框架 | 应用内日志记录 |
| ELK Stack | 日志收集、分析、可视化 | 集中式日志管理 |
| Log4j2 | 高性能日志框架 | 高并发场景 |

**日志配置**:

```yaml
logging:
  file:
    name: /var/log/dfy/application.log
  logback:
    rollingpolicy:
      max-file-size: 10MB
      max-history: 30
  level:
    root: INFO
    cn.iocoder.dfy: DEBUG
```

### 性能优化

系统性能优化是保证用户体验的重要环节：

#### 1. 数据库优化

| 优化点 | 说明 | 实施方法 |
|-------|------|---------|
| 索引优化 | 为常用查询字段添加索引 | 分析慢查询日志，添加合适索引 |
| SQL优化 | 避免全表扫描，减少不必要字段 | 使用EXPLAIN分析执行计划 |
| 连接池配置 | 合理设置连接池参数 | 根据并发量调整最大连接数 |

**最佳实践**:

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
```

#### 2. 缓存策略

| 缓存类型 | 适用场景 | 实现方式 |
|---------|---------|---------|
| 本地缓存 | 单机部署、高频访问数据 | Caffeine、Guava Cache |
| 分布式缓存 | 集群部署、共享数据 | Redis、Memcached |
| 多级缓存 | 复杂系统、极高性能要求 | 本地缓存+分布式缓存组合 |

**缓存使用示例**:

```java
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Cacheable(cacheNames = "user", key = "#id")
    @Override
    public User getUser(Long id) {
        return userMapper.selectById(id);
    }
    
    @CacheEvict(cacheNames = "user", key = "#id")
    @Override
    public void updateUser(Long id, UserUpdateReqVO reqVO) {
        // 更新用户信息
    }
}
```

## 💎 最佳实践

### 代码规范

遵循统一的代码规范可以提高代码质量和可维护性：

| 规范类型 | 推荐工具 | 关键点 |
|---------|---------|-------|
| 代码风格 | Checkstyle | 缩进、命名、注释等 |
| 静态分析 | SonarQube | 代码质量、安全漏洞检测 |
| 单元测试 | JUnit, Mockito | 测试覆盖率、边界条件测试 |

**代码风格示例**:

```java
// 推荐的类命名和注释风格
/**
 * 用户服务实现类
 *
 * @author author-name
 */
public class UserServiceImpl implements UserService {
    
    // 常量使用全大写，单词间用下划线分隔
    private static final String DEFAULT_PASSWORD = "123456";
    
    // 成员变量使用驼峰命名
    private final UserMapper userMapper;
    
    // 构造器注入依赖
    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }
    
    // 方法命名清晰表达意图
    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
}
```

### 安全最佳实践

保障系统安全是开发过程中的重要环节：

| 安全领域 | 最佳实践 | 实现方式 |
|---------|---------|---------|
| 认证授权 | 使用JWT+RBAC模型 | 基于Spring Security实现 |
| 数据安全 | 敏感数据加密存储 | 使用AES/RSA等算法 |
| API安全 | 防止CSRF/XSS攻击 | 输入验证、输出编码 |
| 密码安全 | 密码加盐哈希存储 | BCrypt/PBKDF2算法 |

**安全实践示例**:

```java
// 密码加密
@Component
public class PasswordEncoder {
    
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    public String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }
    
    public boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}

// 防XSS
@Component
public class XssFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        chain.doFilter(new XssHttpServletRequestWrapper((HttpServletRequest) request), response);
    }
}
```

### 性能优化实践

提高系统性能的关键实践：

| 优化方向 | 实践方法 | 收益 |
|---------|---------|------|
| 并发处理 | 使用线程池、异步处理 | 提高系统吞吐量 |
| 批量操作 | 批量查询、更新数据 | 减少数据库交互次数 |
| 延迟加载 | 按需加载数据 | 减少不必要的数据加载 |
| 结果缓存 | 缓存计算结果和查询结果 | 减少重复计算和查询 |

**性能优化示例**:

```java
// 使用CompletableFuture进行并行处理
public List<UserVO> getUsersWithDetails(List<Long> userIds) {
    List<CompletableFuture<UserVO>> futures = userIds.stream()
            .map(id -> CompletableFuture.supplyAsync(() -> {
                UserDO user = userMapper.selectById(id);
                UserVO vo = UserConvert.INSTANCE.convert(user);
                
                // 并行加载关联数据
                CompletableFuture<Void> roleFuture = CompletableFuture.runAsync(() -> {
                    List<Role> roles = roleService.getRolesByUserId(id);
                    vo.setRoles(roles);
                });
                
                CompletableFuture<Void> deptFuture = CompletableFuture.runAsync(() -> {
                    Department dept = departmentService.getDeptByUserId(id);
                    vo.setDepartment(dept);
                });
                
                // 等待所有数据加载完成
                CompletableFuture.allOf(roleFuture, deptFuture).join();
                return vo;
            }, executor))
            .collect(Collectors.toList());
    
    // 收集所有结果
    return futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList());
}
```

## ❓ 常见问题

### 开发环境问题

| 问题 | 解决方案 |
|------|---------|
| 启动失败，端口被占用 | 使用`netstat -ano`查找占用端口的进程，关闭或修改配置的端口 |
| 依赖冲突 | 使用`mvn dependency:tree`分析依赖树，排除冲突依赖 |
| 热部署不生效 | 检查DevTools配置，确保IDE正确配置自动构建 |

### 数据库问题

| 问题 | 解决方案 |
|------|---------|
| 连接池耗尽 | 检查连接池配置，增加最大连接数或优化SQL减少连接占用时间 |
| 慢查询 | 使用`EXPLAIN`分析SQL执行计划，添加索引或优化查询语句 |
| 数据一致性问题 | 使用事务确保操作原子性，添加唯一约束防止重复数据 |

### 性能问题

| 问题 | 解决方案 |
|------|---------|
| 接口响应慢 | 使用性能分析工具定位瓶颈，添加缓存或优化算法 |
| 内存泄漏 | 使用JProfiler等工具分析内存使用，检查资源释放 |
| CPU使用率高 | 分析热点方法，优化算法或使用并行处理 |

### 常见错误码

| 错误码 | 描述 | 解决方案 |
|-------|------|---------|
| 1001001000 | 用户不存在 | 检查用户ID是否正确，确认用户是否已被删除 |
| 1001001001 | 用户名已存在 | 更换用户名或提示用户选择其他用户名 |
| 1001002000 | 密码错误 | 重置密码或提示用户输入正确密码 |
| 1002001000 | 权限不足 | 检查用户角色和权限配置 |

## 📄 项目信息

### 版本历史

| 版本 | 发布日期 | 主要更新 |
|------|---------|---------|
| v2.0.0 | 2023-06-01 | 架构重构，模块化设计 |
| v1.5.0 | 2022-12-15 | 添加分布式事务支持 |
| v1.0.0 | 2022-06-01 | 首个稳定版本发布 |

### 贡献指南

我们欢迎所有形式的贡献，包括但不限于：

- 提交问题和功能请求
- 提交代码修复和新功能
- 完善文档和示例

贡献前请先阅读项目的贡献指南，确保代码符合项目规范。

### 许可证

本项目采用MIT许可证，详情请参阅LICENSE文件。

### 联系方式

- 项目负责人：[项目负责人邮箱]
- 技术支持：[技术支持邮箱]
- 官方网站：[项目官网]

---

感谢使用DFY Boot Base框架！如有任何问题或建议，欢迎随时联系我们。
>
>
>
>
>
>