-- 1. 创建员工表 (Employees)
CREATE TABLE `employees` (
                             `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                             `name` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '姓名',
                             `username` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
                             `password` varchar(64) COLLATE utf8mb4_bin NOT NULL COMMENT '密码',
                             `phone` varchar(11) COLLATE utf8mb4_bin NOT NULL COMMENT '手机号',
                             `sex` varchar(2) COLLATE utf8mb4_bin NOT NULL COMMENT '性别',
                             `id_number` varchar(18) COLLATE utf8mb4_bin NOT NULL COMMENT '身份证号',
                             `status` int NOT NULL DEFAULT '1' COMMENT '状态 0:禁用，1:启用',
                             `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                             `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                             `create_user` bigint DEFAULT NULL COMMENT '创建人',
                             `update_user` bigint DEFAULT NULL COMMENT '修改人',
                             PRIMARY KEY (`id`),
                             UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='员工信息表';

INSERT INTO `employees` VALUES (1,'管理员','admin','123456','13812312312','1','110101199001010047',1,'2025-05-10 15:51:20','2025-05-11 09:16:20',10,1);

-- 2. 创建歌手表 (Artists)
CREATE TABLE `artists` (
                           `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                           `name` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '歌手姓名',
                           `gender` varchar(2) COLLATE utf8mb4_bin NOT NULL COMMENT '歌手性别/类别 女：0 男：1 团队：2',
                           `birth_date` date NOT NULL COMMENT '出生日期',
                           `introduction` text COLLATE utf8mb4_bin COMMENT '歌手简介',
                           `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                           `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                           `create_user` bigint DEFAULT NULL COMMENT '创建人',
                           `update_user` bigint DEFAULT NULL COMMENT '修改人',
                           PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='歌手信息表';

-- 3. 创建专辑表 (Albums)
CREATE TABLE `albums` (
                          `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                          `artist_id` bigint NOT NULL COMMENT '专辑所属歌手ID',
                          `title` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '专辑名称',
                          `release_date` date NOT NULL COMMENT '发行时间',
                          `introduction` text COLLATE utf8mb4_bin COMMENT '专辑简介',
                          `cover_image_path` varchar(255) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '专辑封面图片存储路径',
                          `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                          `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                          `create_user` bigint DEFAULT NULL COMMENT '创建人',
                          `update_user` bigint DEFAULT NULL COMMENT '修改人',
                          PRIMARY KEY (`id`),
                          KEY `idx_artist_id` (`artist_id`),
                          CONSTRAINT `fk_albums_artist_id` FOREIGN KEY (`artist_id`) REFERENCES `artists` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='专辑信息表';

-- 4. 创建音乐表 (Music)
CREATE TABLE `music` (
                         `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                         `title` varchar(64) COLLATE utf8mb4_bin NOT NULL COMMENT '歌曲名称',
                         `artist_id` bigint NOT NULL COMMENT '歌曲所属歌手ID',
                         `album_id` bigint NOT NULL COMMENT '歌曲所属专辑ID',
                         `release_date` date NOT NULL COMMENT '发行时间',
                         `language` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '语言',
                         `play_times` int DEFAULT '0' COMMENT '播放次数',
                         `uploader_id` bigint DEFAULT NULL COMMENT '上传该音乐的员工ID',
                         `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                         `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                         `create_user` bigint DEFAULT NULL COMMENT '创建人',
                         `update_user` bigint DEFAULT NULL COMMENT '修改人',
                         PRIMARY KEY (`id`),
                         KEY `idx_artist_id` (`artist_id`),
                         KEY `idx_album_id` (`album_id`),
                         KEY `idx_uploader_id` (`uploader_id`),
                         CONSTRAINT `fk_music_album_id` FOREIGN KEY (`album_id`) REFERENCES `albums` (`id`),
                         CONSTRAINT `fk_music_artist_id` FOREIGN KEY (`artist_id`) REFERENCES `artists` (`id`),
                         CONSTRAINT `fk_music_uploader_id` FOREIGN KEY (`uploader_id`) REFERENCES `employees` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='音乐信息表';

-- 5. 创建音乐分类表 (Categories)
CREATE TABLE `categories` (
                              `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                              `category_name` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '分类名称 (e.g., 流行, 摇滚, 年代, 语言)',
                              PRIMARY KEY (`id`),
                              UNIQUE KEY `idx_category_name` (`category_name`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='音乐分类信息表';

-- 6. 创建音乐_分类关联表 (Music_Categories)
CREATE TABLE `music_categories` (
                                    `music_id` bigint NOT NULL COMMENT '音乐ID',
                                    `category_id` bigint NOT NULL COMMENT '分类ID',
                                    PRIMARY KEY (`music_id`, `category_id`),
                                    CONSTRAINT `fk_mc_category_id` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE,
                                    CONSTRAINT `fk_mc_music_id` FOREIGN KEY (`music_id`) REFERENCES `music` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='音乐与分类关联表';

-- 7. 创建歌手专辑音乐总数表 (Nums)
CREATE TABLE `Nums` (
                        `artists_num` bigint NOT NULL COMMENT '歌手总数',
                        `albums_id` bigint NOT NULL COMMENT '专辑总数',
                        `music_id` bigint NOT NULL COMMENT '音乐总数'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='歌手专辑音乐总数表';