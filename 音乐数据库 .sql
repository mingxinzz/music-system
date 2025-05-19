show databases ;
create database music_db;
use music_db;
-- 三类用户
-- 1.管理员用户
CREATE USER 'admin'@'%' IDENTIFIED BY '268114@Zz';
GRANT ALL PRIVILEGES ON *.* TO 'admin'@'%' WITH GRANT OPTION;
FLUSH PRIVILEGES;

-- 2.操作员用户
CREATE USER 'operator'@'%' IDENTIFIED BY '268114@Zz';
GRANT SELECT, INSERT, UPDATE, DELETE ON music_db.* TO 'operator'@'%' WITH GRANT OPTION;
FLUSH PRIVILEGES;

-- 3.普通用户
CREATE USER 'users'@'%' IDENTIFIED BY '268114@Zz';
GRANT SELECT ON music_db.* TO 'users'@'%' WITH GRANT OPTION;
FLUSH PRIVILEGES;

select user, host from mysql.user;

-- 1. 创建员工表 (Employees)
CREATE TABLE `employees` (
                             `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                             `name` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '姓名',
                             `username` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
                             `password` varchar(64) COLLATE utf8mb4_bin NOT NULL COMMENT '密码',
                             `phone` varchar(11) COLLATE utf8mb4_bin NOT NULL COMMENT '手机号',
                             `sex` varchar(2) COLLATE utf8mb4_bin NOT NULL COMMENT '性别',
                             `id_number` varchar(18) COLLATE utf8mb4_bin NOT NULL COMMENT '身份证号',
                             `status` int NOT NULL DEFAULT '1' COMMENT '状态 0:禁用, 1:启用',
                             `identity` int NOT NULL COMMENT '身份 0:管理员, 1:编辑（普通员工）, 2:审核员',
                             `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                             `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                             `create_user` bigint DEFAULT NULL COMMENT '创建人',
                             `update_user` bigint DEFAULT NULL COMMENT '修改人',
                             PRIMARY KEY (`id`),
                             UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='员工信息表';

INSERT INTO `employees` VALUES (1,'管理员','admin','123456','13812312312','1','110101199001010047',1,0,'2025-05-10 15:51:20','2025-05-11 09:16:20',10,1);
select * from employees;

-- 2. 创建歌手表 (Artists)
CREATE TABLE `artists` (
                           `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                           `name` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '歌手姓名',
                           `gender` varchar(2) COLLATE utf8mb4_bin NOT NULL COMMENT '歌手性别/类别 女:0 男:1 团队:2',
                           `birth_date` date NOT NULL COMMENT '出生日期',
                           `introduction` text COLLATE utf8mb4_bin COMMENT '歌手简介',
                           `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                           `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                           `create_user` bigint DEFAULT NULL COMMENT '创建人',
                           `update_user` bigint DEFAULT NULL COMMENT '修改人',
                           PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='歌手信息表';

INSERT INTO `artists` (`name`, `gender`, `birth_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                       ('周杰伦', '1', '1979-01-18', '台湾著名歌手、作曲人、作词人、导演，华语流行乐坛代表人物。', NOW(), NOW(), 1, 1),
                                                                                                                                       ('林俊杰', '1', '1981-03-27', '新加坡著名歌手、词曲创作人，拥有"行走的CD"美誉。', NOW(), NOW(), 1, 1),
                                                                                                                                       ('邓紫棋', '0', '1991-08-16', '香港创作型女歌手，以其独特的嗓音和创作才华闻名。', NOW(), NOW(), 1, 1),
                                                                                                                                       ('陈奕迅', '1', '1974-07-27', '香港著名歌手、演员，被誉为"歌神"接班人。', NOW(), NOW(), 1, 1),
                                                                                                                                       ('Coldplay', '2', '1996-01-08', '英国摇滚乐队，全球最受欢迎的音乐团体之一。', NOW(), NOW(), 1, 1),
                                                                                                                                       ('李荣浩', '1', '1985-07-11', '中国内地创作型男歌手，全能音乐人。', NOW(), NOW(), 1, 1),
                                                                                                                                       ('张惠妹', '0', '1972-08-09', '台湾著名歌手，华语乐坛天后级人物。', NOW(), NOW(), 1, 1),
                                                                                                                                       ('Beyond', '2', '1983-01-01', '香港传奇摇滚乐队，已故主唱黄家驹为核心。', NOW(), NOW(), 1, 1);

SELECT * FROM `artists` ORDER BY `id`;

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
                              ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='专辑信息表';

-- 为周杰伦创建专辑
INSERT INTO `albums` (`artist_id`, `title`, `release_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                            (1, 'Jay', '2000-11-07', '周杰伦首张个人专辑，开创华语流行音乐新风格', NOW(), NOW(), 1, 1),
                                                                                                                                            (1, '范特西', '2001-09-20', '周杰伦第二张专辑，奠定其音乐风格', NOW(), NOW(), 1, 1),
                                                                                                                                            (1, '叶惠美', '2003-07-31', '以周杰伦母亲名字命名，包含《东风破》等经典', NOW(), NOW(), 1, 1);

-- 为林俊杰创建专辑
INSERT INTO `albums` (`artist_id`, `title`, `release_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                            (2, '乐行者', '2003-04-10', '林俊杰首张创作专辑', NOW(), NOW(), 1, 1),
                                                                                                                                            (2, '第二天堂', '2004-06-04', '包含《江南》等经典歌曲', NOW(), NOW(), 1, 1),
                                                                                                                                            (2, '西界', '2007-06-29', '林俊杰音乐风格转变之作', NOW(), NOW(), 1, 1);

-- 为邓紫棋创建专辑
INSERT INTO `albums` (`artist_id`, `title`, `release_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                            (3, 'G.E.M.', '2008-10-16', '邓紫棋首张EP', NOW(), NOW(), 1, 1),
                                                                                                                                            (3, '18...', '2009-10-27', '邓紫棋首张正式专辑', NOW(), NOW(), 1, 1),
                                                                                                                                            (3, '摩天动物园', '2019-12-27', '邓紫棋全创作专辑', NOW(), NOW(), 1, 1);

-- 为陈奕迅创建专辑
INSERT INTO `albums` (`artist_id`, `title`, `release_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                            (4, '陈奕迅', '1996-12-11', '陈奕迅首张粤语专辑', NOW(), NOW(), 1, 1),
                                                                                                                                            (4, 'U-87', '2005-06-07', '被时代周刊评为2005年亚洲最值得购买的专辑', NOW(), NOW(), 1, 1),
                                                                                                                                            (4, '认了吧', '2007-04-24', '包含《爱情转移》等经典', NOW(), NOW(), 1, 1);

-- 为Coldplay创建专辑
INSERT INTO `albums` (`artist_id`, `title`, `release_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                            (5, 'Parachutes', '2000-07-10', 'Coldplay首张专辑，包含Yellow等经典', NOW(), NOW(), 1, 1),
                                                                                                                                            (5, 'A Rush of Blood to the Head', '2002-08-26', 'Coldplay第二张专辑', NOW(), NOW(), 1, 1);

-- 为李荣浩创建专辑
INSERT INTO `albums` (`artist_id`, `title`, `release_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                            (6, '模特', '2013-09-16', '李荣浩首张专辑', NOW(), NOW(), 1, 1),
                                                                                                                                            (6, '李荣浩', '2014-11-28', '同名专辑，包含《喜剧之王》', NOW(), NOW(), 1, 1),
                                                                                                                                            (6, '耳朵', '2018-10-17', '李荣浩第五张专辑', NOW(), NOW(), 1, 1);

-- 为张惠妹创建专辑
INSERT INTO `albums` (`artist_id`, `title`, `release_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                            (7, '姐妹', '1996-12-13', '张惠妹首张专辑', NOW(), NOW(), 1, 1),
                                                                                                                                            (7, 'BAD BOY', '1997-06-11', '张惠妹第二张专辑', NOW(), NOW(), 1, 1),
                                                                                                                                            (7, '阿密特', '2009-06-26', '张惠妹音乐分身"阿密特"首张专辑', NOW(), NOW(), 1, 1);

-- 为Beyond创建专辑
INSERT INTO `albums` (`artist_id`, `title`, `release_date`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                            (8, '再见理想', '1986-03-01', 'Beyond自资发行的首张专辑', NOW(), NOW(), 1, 1),
                                                                                                                                            (8, '秘密警察', '1988-09-06', '包含《大地》《喜欢你》等经典', NOW(), NOW(), 1, 1),
                                                                                                                                            (8, '乐与怒', '1993-05-14', 'Beyond最后一张完整专辑', NOW(), NOW(), 1, 1);

-- 4. 创建音乐表 (Music)
CREATE TABLE `music` (
                         `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                         `title` varchar(64) COLLATE utf8mb4_bin NOT NULL COMMENT '歌曲名称',
                         `artist_id` bigint NOT NULL COMMENT '歌曲所属歌手ID',
                         `album_id` bigint NOT NULL COMMENT '歌曲所属专辑ID',
                         `release_date` date NOT NULL COMMENT '发行时间',
                         `language` varchar(50) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '语言',
                         `play_times` int DEFAULT '0' COMMENT '播放次数',
                         `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                         `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                         `create_user` bigint DEFAULT NULL COMMENT '创建人',
                         `update_user` bigint DEFAULT NULL COMMENT '修改人',
                         PRIMARY KEY (`id`),
                         KEY `idx_artist_id` (`artist_id`),
                         KEY `idx_album_id` (`album_id`),
                         CONSTRAINT `fk_music_album_id` FOREIGN KEY (`album_id`) REFERENCES `albums` (`id`)
                         ON DELETE CASCADE,
                         CONSTRAINT `fk_music_artist_id` FOREIGN KEY (`artist_id`) REFERENCES `artists` (`id`)
                         ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='音乐信息表';

-- 为周杰伦的专辑《Jay》添加歌曲
INSERT INTO `music` (`title`, `artist_id`, `album_id`, `release_date`, `language`, `play_times`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                                                 ('可爱女人', 1, 1, '2000-11-07', '国语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('星晴', 1, 1, '2000-11-07', '国语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('黑色幽默', 1, 1, '2000-11-07', '国语', 0, NOW(), NOW(), 1, 1);

-- 为周杰伦的专辑《范特西》添加歌曲
INSERT INTO `music` (`title`, `artist_id`, `album_id`, `release_date`, `language`, `play_times`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                                                 ('爱在西元前', 1, 2, '2001-09-20', '国语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('简单爱', 1, 2, '2001-09-20', '国语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('双截棍', 1, 2, '2001-09-20', '国语', 0, NOW(), NOW(), 1, 1);

-- 为林俊杰的专辑《乐行者》添加歌曲
INSERT INTO `music` (`title`, `artist_id`, `album_id`, `release_date`, `language`, `play_times`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                                                 ('翅膀', 2, 4, '2003-04-10', '国语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('冻结', 2, 4, '2003-04-10', '国语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('就是我', 2, 4, '2003-04-10', '国语', 0, NOW(), NOW(), 1, 1);

-- 为邓紫棋的专辑《G.E.M.》添加歌曲
INSERT INTO `music` (`title`, `artist_id`, `album_id`, `release_date`, `language`, `play_times`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                                                 ('睡公主', 3, 7, '2008-10-16', '粤语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('Where Did U Go', 3, 7, '2008-10-16', '粤语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('回忆的沙漏', 3, 7, '2008-10-16', '粤语', 0, NOW(), NOW(), 1, 1);

-- 为Coldplay的专辑《Parachutes》添加歌曲
INSERT INTO `music` (`title`, `artist_id`, `album_id`, `release_date`, `language`, `play_times`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                                                 ('Yellow', 5, 13, '2000-07-10', '英语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('Trouble', 5, 13, '2000-07-10', '英语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('Shiver', 5, 13, '2000-07-10', '英语', 0, NOW(), NOW(), 1, 1);

-- 为Beyond的专辑《秘密警察》添加歌曲
INSERT INTO `music` (`title`, `artist_id`, `album_id`, `release_date`, `language`, `play_times`, `create_time`, `update_time`, `create_user`, `update_user`) VALUES
                                                                                                                                                                 ('大地', 8, 22, '1988-09-06', '粤语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('喜欢你', 8, 22, '1988-09-06', '粤语', 0, NOW(), NOW(), 1, 1),
                                                                                                                                                                 ('冲开一切', 8, 22, '1988-09-06', '粤语', 0, NOW(), NOW(), 1, 1);

-- 5. 创建音乐分类表 (Categories)
CREATE TABLE `categories` (
                              `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
                              `category_name` varchar(32) COLLATE utf8mb4_bin NOT NULL COMMENT '分类名称 (e.g., 流行, 摇滚, 年代, 语言)',
                              `introduction` text COLLATE utf8mb4_bin COMMENT '类别简介',
                              `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                              `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                              `create_user` bigint DEFAULT NULL COMMENT '创建人',
                              `update_user` bigint DEFAULT NULL COMMENT '修改人',
                              PRIMARY KEY (`id`),
                              UNIQUE KEY `idx_category_name` (`category_name`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='音乐分类信息表';

INSERT INTO `categories` 
  (`category_name`, `introduction`, `create_time`, `update_time`, `create_user`, `update_user`) 
VALUES
  ('流行', '当代流行音乐风格，融合多种元素，节奏明快', NOW(), NOW(), 1, 1),
  ('摇滚', '以电吉他、贝斯和鼓为核心的激情音乐风格', NOW(), NOW(), 1, 1),
  ('R&B', '节奏布鲁斯，融合灵魂乐、放克和电子元素', NOW(), NOW(), 1, 1),
  ('电子', '利用电子乐器和技术创作的音乐流派', NOW(), NOW(), 1, 1),
  ('嘻哈', '包含说唱、DJ、涂鸦和街舞的城市文化音乐', NOW(), NOW(), 1, 1),
  ('民谣', '以叙事为特色的传统或现代歌曲风格', NOW(), NOW(), 1, 1),
  ('爵士', '起源于非洲裔美国人社区的即兴音乐形式', NOW(), NOW(), 1, 1),
  ('古典', '具有深厚音乐理论基础的传统艺术音乐', NOW(), NOW(), 1, 1),
  ('华语', '使用中文演唱的各类流行及传统音乐', NOW(), NOW(), 1, 1),
  ('粤语', '以粤语为主要演唱语言的流行音乐', NOW(), NOW(), 1, 1),
  ('英语', '以英语为主要演唱语言的国际音乐流派', NOW(), NOW(), 1, 1);

-- 6. 创建音乐_分类关联表 (Music_Categories)
CREATE TABLE `music_categories` (
                                    `music_id` bigint NOT NULL COMMENT '音乐ID',
                                    `category_id` bigint NOT NULL COMMENT '分类ID',
                                    PRIMARY KEY (`music_id`, `category_id`),
                                    CONSTRAINT `fk_mc_category_id` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE,
                                    CONSTRAINT `fk_mc_music_id` FOREIGN KEY (`music_id`) REFERENCES `music` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='音乐与分类关联表';

INSERT INTO `music_categories` (`music_id`, `category_id`) VALUES
-- 周杰伦的歌曲
(1, 1), (1, 3), (1, 9),  -- 可爱女人 (流行, R&B, 华语)
(2, 1), (2, 9),         -- 星晴 (流行, 华语)
(3, 1), (3, 3), (3, 9),  -- 黑色幽默 (流行, R&B, 华语)
(4, 1), (4, 3), (4, 9),  -- 爱在西元前 (流行, R&B, 华语)
(5, 1), (5, 9),         -- 简单爱 (流行, 华语)
(6, 1), (6, 5), (6, 9),  -- 双截棍 (流行, 嘻哈, 华语)

-- 林俊杰的歌曲
(7, 1), (7, 9),         -- 翅膀 (流行, 华语)
(8, 1), (8, 9),         -- 冻结 (流行, 华语)
(9, 1), (9, 9),         -- 就是我 (流行, 华语)

-- 邓紫棋的歌曲
(10, 1), (10, 10),      -- 睡公主 (流行, 粤语)
(11, 1), (11, 10),      -- Where Did U Go (流行, 粤语)
(12, 1), (12, 10),      -- 回忆的沙漏 (流行, 粤语)

-- Coldplay的歌曲
(13, 2), (13, 11),      -- Yellow (摇滚, 英语)
(14, 2), (14, 11),      -- Trouble (摇滚, 英语)
(15, 2), (15, 11),      -- Shiver (摇滚, 英语)

-- Beyond的歌曲
(16, 2), (16, 10),      -- 大地 (摇滚, 粤语)
(17, 2), (17, 10),      -- 喜欢你 (摇滚, 粤语)
(18, 2), (18, 10);      -- 冲开一切 (摇滚, 粤语)

-- 7. 创建歌手专辑音乐总数表 (Nums)
CREATE TABLE `Nums` (
                        `artists_num` bigint DEFAULT 0 COMMENT '歌手总数',
                        `albums_num` bigint DEFAULT 0 COMMENT '专辑总数',
                        `music_num` bigint DEFAULT 0 COMMENT '音乐总数'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='歌手专辑音乐总数表';

show triggers ;
DROP TRIGGER IF EXISTS after_artist_insert;
DROP TRIGGER IF EXISTS after_artist_delete;
DROP TRIGGER IF EXISTS after_album_insert;
DROP TRIGGER IF EXISTS after_album_delete;
DROP TRIGGER IF EXISTS after_music_insert;
DROP TRIGGER IF EXISTS after_music_delete;

DELIMITER //
-- 触发器
-- 1. 插入歌手后更新总数
CREATE TRIGGER after_artist_insert
    AFTER INSERT ON artists
    FOR EACH ROW
BEGIN
    UPDATE Nums SET artists_num = artists_num + 1;
END//

-- 2. 删除歌手后更新总数
CREATE TRIGGER after_artist_delete
    AFTER DELETE ON artists
    FOR EACH ROW
BEGIN
    UPDATE Nums SET artists_num = artists_num - 1;
END//

DELIMITER ;

DELIMITER //

-- 3. 插入专辑后更新总数
CREATE TRIGGER after_album_insert
    AFTER INSERT ON albums
    FOR EACH ROW
BEGIN
    UPDATE Nums SET albums_num = albums_num + 1;
END//

-- 4. 删除专辑后更新总数
CREATE TRIGGER after_album_delete
    AFTER DELETE ON albums
    FOR EACH ROW
BEGIN
    UPDATE Nums SET albums_num = albums_num - 1;
END//

DELIMITER ;

DELIMITER //

-- 5. 插入音乐后更新总数
CREATE TRIGGER after_music_insert
    AFTER INSERT ON music
    FOR EACH ROW
BEGIN
    UPDATE Nums SET music_num = music_num + 1;
END//

-- 6. 删除音乐后更新总数
CREATE TRIGGER after_music_delete
    AFTER DELETE ON music
    FOR EACH ROW
BEGIN
    UPDATE Nums SET music_num = music_num - 1;
END//

DELIMITER ;

-- 视图
select * from artist_stats;
-- 1. 创建查询歌手专辑数和歌曲数的视图
CREATE OR REPLACE VIEW artist_stats AS
SELECT
    a.id AS artist_id,
    a.name AS artist_name,
    a.gender,
    COUNT(DISTINCT al.id) AS album_count,
    COUNT(DISTINCT m.id) AS song_count,
    MAX(m.release_date) AS latest_release_date
FROM
    artists a
        LEFT JOIN
    albums al ON a.id = al.artist_id
        LEFT JOIN
    music m ON a.id = m.artist_id
GROUP BY
    a.id, a.name, a.gender;

select * from category_stats;
-- 2. 创建查询音乐分类数和歌手数的视图
CREATE OR REPLACE VIEW category_stats AS
SELECT
    c.id AS category_id,
    c.category_name,
    COUNT(DISTINCT mc.music_id) AS music_count,
    COUNT(DISTINCT m.artist_id) AS artist_count
FROM
    categories c
        LEFT JOIN
    music_categories mc ON c.id = mc.category_id
        LEFT JOIN
    music m ON mc.music_id = m.id
GROUP BY
    c.id, c.category_name
ORDER BY
    music_count DESC;

-- 索引
-- 优化管理员按创建时间分页查询员工列表
CREATE INDEX idx_create_time ON employees(create_time);
-- 优化按姓名和性别的分页查询（高频操作：歌手管理）
CREATE INDEX idx_name_gender ON artists(name, gender);
-- 优化按出生日期排序
CREATE INDEX idx_birth_date ON artists(birth_date);
-- 优化按专辑名和发行时间的分页查询（高频操作：专辑管理）
CREATE INDEX idx_title_release_date ON albums(title, release_date);
-- 支持歌曲名称的模糊搜索（高频操作：全局搜索）
ALTER TABLE music ADD FULLTEXT INDEX ft_title(title);  -- MySQL全文索引
-- 优化按发行时间和播放次数的排序
CREATE INDEX idx_release_play_times ON music(release_date, play_times DESC);

