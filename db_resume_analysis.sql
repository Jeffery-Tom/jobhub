-- 简历分析 Agent 新增表（增量升级脚本）
-- 已有 job_hub 库执行本文件即可；新库直接跑 schema.sql（已含本表）

CREATE TABLE IF NOT EXISTS `resume_analysis` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '上传用户ID',
  `original_file` varchar(500) NOT NULL COMMENT '原始PDF相对路径（相对 uploads/）',
  `target_position` varchar(200) DEFAULT '' COMMENT '目标岗位',
  `status` varchar(20) NOT NULL DEFAULT 'UPLOADED' COMMENT 'UPLOADED/ANALYZING/DONE/FAILED',
  `report_json` text COMMENT '完整分析报告JSON',
  `score_total` decimal(4,1) DEFAULT NULL COMMENT '综合评分 0-100',
  `score_completeness` decimal(4,1) DEFAULT NULL COMMENT '完整性评分',
  `score_professional` decimal(4,1) DEFAULT NULL COMMENT '专业性评分',
  `score_match` decimal(4,1) DEFAULT NULL COMMENT '匹配度评分',
  `score_layout` decimal(4,1) DEFAULT NULL COMMENT '排版评分',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`) COMMENT '历史记录列表 WHERE user_id=?'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历分析记录表';
