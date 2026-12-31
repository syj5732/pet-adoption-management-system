SET FOREIGN_KEY_CHECKS = 0;

-- =====================================================================================
-- 1. 用户主表（sys_user）
-- =====================================================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id` BIGINT NOT NULL COMMENT '用户唯一ID（全局唯一雪花算法生成）',
  `username` VARCHAR(50) NOT NULL COMMENT '唯一登录账号/用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码密文（支持MD5+Salt或BCrypt强哈希存储，长度100兼容各种加密）',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '用户昵称或真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号（加唯一索引，防重复注册）',
  `email` VARCHAR(50) DEFAULT NULL COMMENT '电子邮箱地址',
  `sex` TINYINT DEFAULT 2 COMMENT '用户性别枚举：0代表女，1代表男，2代表未知',
  `birthday` DATE DEFAULT NULL COMMENT '用户生日',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '账号状态枚举：0正常可用，1封禁停用，2高危黑名单状态',
  `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后一次登录的客户端IP地址（安全性审计必备）',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后一次登录的精确服务器时间',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '管理员对该用户的后台备注信息（增强系统扩展性）',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志枚举：0代表未删除（在存），1代表已删除（隐藏）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '账号注册创建时间（MySQL自动生成，后端无需手动插入）',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '资料最后更新时间（MySQL依据数据变动自动联动更新）',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `idx_username` (`username`),
  UNIQUE KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户主表（整合所有用户、志愿者、管理员底层表）';

-- =====================================================================================
-- 2. 角色表（sys_role）
-- =====================================================================================
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `role_id` BIGINT NOT NULL COMMENT '角色唯一ID（雪花算法生成）',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色的中文名称（如：超级管理员、救助志愿者）',
  `role_key` VARCHAR(50) NOT NULL COMMENT '角色的权限唯一字符串标识（如：admin, volunteer，用于代码中注解鉴权）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '角色启用状态枚举：0正常启用，1停用锁死',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '角色职责备注描述',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志枚举：0未删除，1已删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '角色配置创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '角色配置修改时间',
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色权限配置表';

-- =====================================================================================
-- 3. 用户-角色关联表（sys_user_role）
-- =====================================================================================
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `user_id` BIGINT NOT NULL COMMENT '用户ID（外键关联 sys_user.user_id）',
  `role_id` BIGINT NOT NULL COMMENT '角色ID（外键关联 sys_role.role_id）',
  PRIMARY KEY (`user_id`, `role_id`) COMMENT '联合主键：自动基于(user_id, role_id)左匹配原则构建复合索引',
  KEY `idx_role_id` (`role_id`) COMMENT '独立辅助索引：专门优化“根据角色ID反查关联用户列表”的单向高频查询性能',
  CONSTRAINT `fk_ur_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_ur_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户与角色多对多关联桥梁表';

-- =====================================================================================
-- 4. 菜单/权限表（sys_menu）
-- =====================================================================================
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `menu_id` BIGINT NOT NULL COMMENT '权限或菜单的唯一ID（雪花算法生成）',
  `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '父级菜单ID（顶层菜单或根路由为0）',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单项或按钮在前台显示的中文名称',
  `menu_type` CHAR(1) NOT NULL COMMENT '菜单类型标识枚举：M代表左侧目录，C代表具体前端菜单页面，F代表控制按钮/接口权限',
  `path` VARCHAR(200) DEFAULT NULL COMMENT '前端路由的访问路径地址（如 /pet/list）',
  `component` VARCHAR(255) DEFAULT NULL COMMENT '前端Vue组件对应的物理路径位置（如 pet/index，实现Vue动态组件懒加载）',
  `perms` VARCHAR(100) DEFAULT NULL COMMENT '后端接口鉴权所需的权限标识符（如 pet:delete，对应后端Security安全注解）',
  `icon` VARCHAR(100) DEFAULT NULL COMMENT '前端菜单显示的图标样式名称（如 el-icon-dog）',
  `order_num` INT DEFAULT 0 COMMENT '同级菜单展现的升序排序先后（数值越小，在前端导航栏中越靠前显示）',
  `visible` TINYINT DEFAULT 0 COMMENT '菜单是否在左侧可见枚举：0代表在前台显示，1代表隐藏不可见但拥有权限',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '菜单权限项的补充说明',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志枚举：0未删除，1已删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '菜单权限录入时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '菜单权限修改时间',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜单及按钮级别权限控制表';

-- =====================================================================================
-- 5. 角色-菜单关联表（sys_role_menu）
-- =====================================================================================
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `role_id` BIGINT NOT NULL COMMENT '角色ID（外键关联 sys_role.role_id）',
  `menu_id` BIGINT NOT NULL COMMENT '菜单权限ID（外键关联 sys_menu.menu_id）',
  PRIMARY KEY (`role_id`, `menu_id`) COMMENT '联合主键：自动基于(role_id, menu_id)左匹配原则构建复合索引',
  KEY `idx_menu_id` (`menu_id`) COMMENT '独立辅助索引：专门优化“当前端变更权限时，通过菜单ID反查绑定了哪些角色”的高频业务场景',
  CONSTRAINT `fk_rm_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_rm_menu` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`menu_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色与菜单权限多对多关联桥梁表';

-- =====================================================================================
-- 6. 宠物信息表（biz_pet）
-- =====================================================================================
DROP TABLE IF EXISTS `biz_pet`;
CREATE TABLE `biz_pet` (
  `pet_id` BIGINT NOT NULL COMMENT '宠物唯一动态ID（雪花算法生成）',
  `pet_name` VARCHAR(50) NOT NULL COMMENT '流浪宠物起的名字',
  `pet_type` VARCHAR(20) NOT NULL COMMENT '宠物大类品类（如：猫、狗、其他）',
  `pet_breed` VARCHAR(50) NOT NULL COMMENT '宠物具体品种（如：中华田园猫、金毛巡回猎犬）',
  `pet_gender` TINYINT NOT NULL COMMENT '宠物性别枚举：0代表母，1代表公，2代表未知/未分辨',
  `age_year` INT DEFAULT 0 COMMENT '结构化年龄：年（默认值为0，代表该宠物年龄未知或入库时处于不满一年的幼崽期）',
  `age_month` INT DEFAULT 0 COMMENT '结构化年龄：月（默认值为0，代表具体月龄未知或不满一个月，配合年字段实现精确范围检索）',
  `is_vaccine` TINYINT NOT NULL DEFAULT 0 COMMENT '疫苗接种状态枚举：0代表未接种，1代表已接种，2代表接种期未完成',
  `is_sterile` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已经执行绝育手术枚举：0代表否/尚未绝育，1代表是/已绝育',
  `pet_desc` TEXT DEFAULT NULL COMMENT '健康病史、性格特点等详细描述文本',
  `pet_img` TEXT DEFAULT NULL COMMENT '宠物多张展示图片，采用标准 JSON 数组文本存储（采用TEXT类型规避VARCHAR长度超限截断风险）',
  `pet_status` TINYINT NOT NULL DEFAULT 0 COMMENT '生命周期状态机枚举：0待领养状态，1有申请在审批中，2已被成功领养，3救助医疗/隔离中不可领养',
  `rescue_time` DATE DEFAULT NULL COMMENT '流浪动物被救助入库的日期',
  `rescue_address` VARCHAR(255) DEFAULT NULL COMMENT '最初流浪流落发现的具体地点',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '救助站对宠物的特殊养护后台备注',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志枚举：0代表在库正常，1代表已逻辑删除隐藏（确保历史单据不崩溃）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '宠物档案初始入库建档时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '宠物档案最后资料修正时间',
  PRIMARY KEY (`pet_id`),
  KEY `idx_pet_status` (`pet_status`) COMMENT '高频单索引：前台大厅过滤“可领养（状态0）”宠物时的核心加速器',
  KEY `idx_pet_type_breed` (`pet_type`, `pet_breed`) COMMENT '复合检索索引：优化前台根据“品类+品种”进行级联交叉检索时的查询效率'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='被救助宠物核心档案信息表';

-- =====================================================================================
-- 7. 领养申请表（biz_adopt_apply）
-- =====================================================================================
DROP TABLE IF EXISTS `biz_adopt_apply`;
CREATE TABLE `biz_adopt_apply` (
  `apply_id` BIGINT NOT NULL COMMENT '领养申请业务唯一流水单号（雪花算法生成）',
  `user_id` BIGINT NOT NULL COMMENT '发起申请的用户ID（外键关联 sys_user.user_id）',
  `pet_id` BIGINT NOT NULL COMMENT '目标领养宠物ID（外键关联 biz_pet.pet_id）',
  `real_name` VARCHAR(50) NOT NULL COMMENT '申请人填写的真实姓名（实名认证）',
  `job` VARCHAR(100) NOT NULL COMMENT '申请人的职业及工作经济状况自述',
  `address` VARCHAR(255) NOT NULL COMMENT '申请人当前的常住详细居住地址',
  `live_type` VARCHAR(50) NOT NULL COMMENT '现居住环境类型（如：单身独居、合租、与父母同住）',
  `pet_experience` TEXT DEFAULT NULL COMMENT '申请人以往的养宠经验详细自述文本',
  `apply_img` TEXT DEFAULT NULL COMMENT '身份证明及常住家庭环境实景多图路径，JSON串存储（采用TEXT类型规避VARCHAR长度超限截断风险）',
  `contract_url` VARCHAR(255) DEFAULT NULL COMMENT '审核通过后自动渲染生成的 PDF 电子领养协议下载路径',
  `apply_status` TINYINT NOT NULL DEFAULT 0 COMMENT '单据审批状态机枚举：0待初审，1初审通过，2审批驳回，3电子签约/领养全流程完成',
  `audit_opinion` VARCHAR(255) DEFAULT NULL COMMENT '管理员给出的审核批注或驳回的具体原因',
  `audit_user_id` BIGINT DEFAULT NULL COMMENT '执行本次审核动作的管理员/操作人ID（外键关联 sys_user.user_id）',
  `is_visited` TINYINT NOT NULL DEFAULT 0 COMMENT '长效追踪闭环状态枚举：0代表该成功单据从未进行过后期回访，1代表已完成至少一次首次跟踪回访',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '管理员对该笔申请单流转过程中的内部补充批注',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志枚举：0未删除，1已删除',
  `apply_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '用户提交此领养申请的服务器精确时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '单据状态及信息最后更新时间',
  PRIMARY KEY (`apply_id`),
  KEY `idx_apply_user` (`user_id`) COMMENT '单索引：优化领养人前台个人中心高频拉取“我的申请单历史列表”查询',
  KEY `idx_apply_pet` (`pet_id`) COMMENT '单索引：优化管理后台查看某一特定宠物“被哪些人申请过”的追溯检索',
  KEY `idx_apply_status` (`apply_status`) COMMENT '单索引：优化管理员待办工作台“按单据状态过滤”的分页检索查询',
  CONSTRAINT `fk_apply_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_apply_pet` FOREIGN KEY (`pet_id`) REFERENCES `biz_pet` (`pet_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_apply_audit` FOREIGN KEY (`audit_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='领养在线申请审批流转表';

-- =====================================================================================
-- 8. 领养定期回访表（biz_visit_record）
-- =====================================================================================
DROP TABLE IF EXISTS `biz_visit_record`;
CREATE TABLE `biz_visit_record` (
  `visit_id` BIGINT NOT NULL COMMENT '回访记录唯一主键ID（雪花算法生成）',
  `apply_id` BIGINT NOT NULL COMMENT '关联的成功领养申请单号（外键关联 biz_adopt_apply.apply_id）',
  `operator_user_id` BIGINT NOT NULL COMMENT '执行本次回访登记的管理员/操作人ID（外键关联 sys_user.user_id）',
  `stage_tag` VARCHAR(20) NOT NULL COMMENT '当前所处的回访阶段标签（如：7天回访、百日回访、年度回访）',
  `visit_time` DATETIME NOT NULL COMMENT '实际执行回访并登记结果的具体时间',
  `visit_content` TEXT NOT NULL COMMENT '详细的回访面谈谈话内容或文字近况登记',
  `visit_images` TEXT DEFAULT NULL COMMENT '回访现场传回或领养人提供最新的宠物近照（JSON多图路径，采用TEXT确保大量图片路径不丢失）',
  `visit_status` TINYINT NOT NULL DEFAULT 0 COMMENT '回访状态健康度评估枚举：0代表宠物正常健在且生活良好，1代表出现异常/虐待隐患需机构立刻强制干预',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '后期追加的回访备忘录',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志枚举：0未删除，1已删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '本条回访记录初始录入时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '本条回访记录最后修改时间',
  PRIMARY KEY (`visit_id`),
  KEY `idx_visit_apply` (`apply_id`) COMMENT '高频单索引：用于在一个领养单详情页，按时间轴拉取“全生命周期所有回访历史”',
  KEY `idx_visit_operator` (`operator_user_id`) COMMENT '辅助单索引：统计/追踪某一管理员的回访工作量与执行历史',
  CONSTRAINT `fk_visit_apply` FOREIGN KEY (`apply_id`) REFERENCES `biz_adopt_apply` (`apply_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_visit_operator` FOREIGN KEY (`operator_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='领养成功后的定期跟踪回访记录表';

========================================================
-- 9. 资讯公告表（biz_news）
-- =====================================================================================
DROP TABLE IF EXISTS `biz_news`;
CREATE TABLE `biz_news` (
  `news_id` BIGINT NOT NULL COMMENT '资讯或公告的唯一主键ID（雪花算法生成）',
  `publisher_id` BIGINT NOT NULL COMMENT '发布/最后编辑该文章的管理员ID（外键关联 sys_user.user_id）',
  `title` VARCHAR(150) NOT NULL COMMENT '资讯公告的标题文字',
  `content` LONGTEXT NOT NULL COMMENT '富文本正文内容（包含富文本 HTML 标签或 Markdown 代码）',
  `category` TINYINT NOT NULL COMMENT '资讯分类枚举：0代表系统紧急公告，1代表救助站感人故事，2代表科学养宠常识科普',
  `view_count` INT NOT NULL DEFAULT 0 COMMENT '该篇文章在前台被点击浏览的总次数统计（用于热门排序）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '发布展示状态机枚举：0代表草稿箱暂存，1代表正式上线前台可见，2代表强制下架隐藏',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '文章内部审核备注',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志枚举：0未删除，1已删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '资讯初始创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '资讯最后编辑修改时间',
  PRIMARY KEY (`news_id`),
  KEY `idx_news_publisher` (`publisher_id`) COMMENT '辅助索引：便于后台追踪发布人的文章贡献历史',
  CONSTRAINT `fk_news_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='前台展示的资讯、公告及科普常识表';

-- =====================================================================================
-- 10. 运营轮播图表（biz_banner）
-- =====================================================================================
DROP TABLE IF EXISTS `biz_banner`;
CREATE TABLE `biz_banner` (
  `banner_id` BIGINT NOT NULL COMMENT '轮播图唯一主键ID（统一采用雪花算法BIGINT，风格高度一致）',
  `title` VARCHAR(100) DEFAULT NULL COMMENT '轮播图的主题说明或悬浮文字提示',
  `image_url` VARCHAR(255) NOT NULL COMMENT '轮播图片在服务器或云存储上的绝对访问路径',
  `link_url` VARCHAR(255) DEFAULT NULL COMMENT '点击该轮播图后跳转的站内路由页面或外部友情链接',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '在前台页面展现的排序先后（数值越小，在前台首页轮播时越靠前显示）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '开关状态机枚举：0代表启用正常动态轮播，1代表隐藏停用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '轮播图排期备注',
  `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志枚举：0未删除，1已删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '轮播图上传时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '轮播图修改时间',
  PRIMARY KEY (`banner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='前台系统首页顶部动态轮播图配置表';

-- =====================================================================================
-- 11. 系统高危操作日志表（sys_log）
-- =====================================================================================
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
  `log_id` BIGINT NOT NULL COMMENT '操作日志的全局唯一业务ID（雪花算法生成）',
  `title` VARCHAR(50) NOT NULL COMMENT '当前进行操作的业务模块中文名称（如：宠物档案管理）',
  `business_type` TINYINT NOT NULL COMMENT '动作分类编码枚举：0其他动作，1新增数据，2修改数据，3删除数据，4审核授权高危动作',
  `method` VARCHAR(100) NOT NULL COMMENT '后端执行该操作的后台控制层（Controller）类及方法全限定名',
  `request_method` VARCHAR(10) NOT NULL COMMENT 'HTTP请求方式（如 POST, PUT, DELETE）',
  `operator_id` BIGINT NOT NULL COMMENT '执行本次高危敏感操作的用户或管理员ID（外键关联 sys_user.user_id）',
  `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '冗余存储：操作人的真实姓名/昵称（免去高频拉取日志页面时的连表Join查询，全面提升查询性能）',
  `oper_ip` VARCHAR(50) DEFAULT NULL COMMENT '操作发起者的客户端实际 IP 地址',
  `oper_url` VARCHAR(255) DEFAULT NULL COMMENT '被请求调用的后端 API 接口路由地址',
  `cost_time` INT DEFAULT 0 COMMENT '该接口方法从执行开始到完成响应的系统消耗时间（单位：毫秒数，用于高危接口性能审计）',
  `error_msg` TEXT DEFAULT NULL COMMENT '后端执行发生异常时拦截并捕获的完整堆栈错误信息（执行成功则为NULL）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '操作执行最终结果机枚举：0代表操作成功完成，1代表操作失败/触发了代码级报错',
  `log_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '该笔高危操作发生的精确服务器时间（MySQL字段默认拦截时戳）',
  PRIMARY KEY (`log_id`),
  KEY `idx_log_operator` (`operator_id`) COMMENT '辅助索引：快速审查某一特定管理员的行为操作日志链',
  KEY `idx_log_time` (`log_time`) COMMENT '高频范围索引：用于后台进行按“时间范围（今天/近一周）”过滤查阅系统日志',
  CONSTRAINT `fk_log_operator` FOREIGN KEY (`operator_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统后台高危敏感操作行为审计日志表';

SET FOREIGN_KEY_CHECKS = 1;

ALTER TABLE `biz_adopt_apply`
ADD COLUMN `next_visit_time` DATETIME DEFAULT NULL
COMMENT '下一次预计定期回访截止时间（领养全流程完成时初始化及后续回访递增，用于回访任务逾期提醒催办）'
AFTER `is_visited`;





-- 1. 插入普通用户角色
INSERT INTO sys_role (role_id, role_name, role_key, status, is_deleted)
VALUES (3, '普通用户', 'user', 0, 0)
ON DUPLICATE KEY UPDATE role_name = '普通用户';

-- 2. 插入超级管理员角色
INSERT INTO sys_role (role_id, role_name, role_key, status, is_deleted)
VALUES (1, '超级管理员', 'super_admin', 0, 0)
ON DUPLICATE KEY UPDATE role_name = '超级管理员';

-- 3. 插入管理员角色
INSERT INTO sys_role (role_id, role_name, role_key, status, is_deleted)
VALUES (2, '管理员', 'admin', 0, 0)
ON DUPLICATE KEY UPDATE role_name = '管理员';



-- 请在前台注册用户后，按 README 中的步骤为本地演示账号分配管理员角色。

-- ==========================================
-- 1. 清空旧数据（可选，防止重复插入报错）
-- ==========================================
DELETE FROM sys_role_menu WHERE role_id IN (1, 2);
DELETE FROM sys_menu WHERE menu_id >= 1000;

-- ==========================================
-- 2. 插入菜单数据 (sys_menu)
-- ==========================================
INSERT INTO sys_menu (menu_id, parent_id, menu_name, menu_type, path, component, perms, icon, order_num, visible, is_deleted, create_time, update_time) VALUES
-- 【根目录】业务管理 (ID: 1000)
(1000, 0, '业务管理', 'M', '/admin/business', NULL, NULL, 'Shop', 1, 0, 0, NOW(), NOW()),

-- 【子菜单】宠物档案 (ID: 1001) -> 对应 PetManage.vue
(1001, 1000, '宠物档案', 'C', '/admin/pet', 'PetManage.vue', 'biz:pet:list', 'Dog', 1, 0, 0, NOW(), NOW()),

-- 【子菜单】领养审核 (ID: 1002) -> 对应 AdoptAudit.vue
(1002, 1000, '领养审核', 'C', '/admin/adopt', 'AdoptAudit.vue', 'biz:adopt:audit', 'Stamp', 2, 0, 0, NOW(), NOW()),

-- 【子菜单】回访记录 (ID: 1003) -> 对应 VisitManage.vue
(1003, 1000, '回访记录', 'C', '/admin/visit', 'VisitManage.vue', 'biz:visit:list', 'Calendar', 3, 0, 0, NOW(), NOW()),

-- 【子菜单】新闻公告 (ID: 1004) -> 对应 SysNews.vue
(1004, 1000, '新闻公告', 'C', '/admin/news', 'SysNews.vue', 'biz:news:list', 'Bell', 4, 0, 0, NOW(), NOW()),

-- 【根目录】系统管理 (ID: 2000)
(2000, 0, '系统管理', 'M', '/admin/system', NULL, NULL, 'Operation', 2, 0, 0, NOW(), NOW()),

-- 【子菜单】用户管理 (ID: 2001) -> 对应 UserManage.vue
(2001, 2000, '用户管理', 'C', '/admin/user', 'UserManage.vue', 'sys:user:list', 'User', 1, 0, 0, NOW(), NOW()),

-- 【子菜单】日志审计 (ID: 2002) -> 对应 SysLog.vue
(2002, 2000, '日志审计', 'C', '/admin/log', 'SysLog.vue', 'sys:log:list', 'Document', 2, 0, 0, NOW(), NOW());

-- ==========================================
-- 3. 关联角色与菜单 (sys_role_menu)
-- ==========================================

-- 给超级管理员 (role_id = 1) 分配所有权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1000), (1, 1001), (1, 1002), (1, 1003), (1, 1004),
(1, 2000), (1, 2001), (1, 2002);

-- 给普通管理员 (role_id = 2) 分配所有权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1000), (2, 1001), (2, 1002), (2, 1003), (2, 1004),
(2, 2000), (2, 2001), (2, 2002);

ALTER TABLE biz_visit_record
ADD COLUMN task_type INT DEFAULT 0 COMMENT '任务类型：0-普通回访，1-紧急干预';
