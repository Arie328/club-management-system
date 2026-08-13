-- 初始化管理员账号 (密码: admin123, BCrypt加密)
INSERT INTO users (user_id, username, password, name, college, role, phone, status)
VALUES ('admin', 'admin', '$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6', '系统管理员', '湘潭大学', 'ADMIN', '13800000000', 'ACTIVE')
ON CONFLICT (user_id) DO NOTHING;

-- 初始化财务账号
INSERT INTO users (user_id, username, password, name, college, role, phone, status)
VALUES ('finance', 'finance', '$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6', '财务老师', '湘潭大学财务处', 'FINANCE', '13800000001', 'ACTIVE')
ON CONFLICT (user_id) DO NOTHING;

-- 初始化指导老师账号
INSERT INTO users (user_id, username, password, name, college, role, phone, status)
VALUES ('teacher001', 'teacher', '$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6', '张老师', '计算机学院', 'TEACHER', '13800000002', 'ACTIVE')
ON CONFLICT (user_id) DO NOTHING;

-- 初始化普通学生账号
INSERT INTO users (user_id, username, password, name, college, role, phone, status)
VALUES ('202305190608', 'student', '$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6', '谭月华', '计算机学院', 'STUDENT', '13800000003', 'ACTIVE')
ON CONFLICT (user_id) DO NOTHING;

-- 初始化社团负责人账号
INSERT INTO users (user_id, username, password, name, college, role, phone, status)
VALUES ('202305190646', 'leader', '$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6', '汤依阳', '计算机学院', 'LEADER', '13800000004', 'ACTIVE')
ON CONFLICT (user_id) DO NOTHING;

-- 初始化场地数据 (仅首次运行时插入)
INSERT INTO venues (name, area, capacity, facilities, status)
SELECT '学生活动中心405室', '一校区', 100, '投影、音响、桌椅', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM venues WHERE name = '学生活动中心405室');

INSERT INTO venues (name, area, capacity, facilities, status)
SELECT '学生活动中心301室', '一校区', 200, '投影、音响、舞台', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM venues WHERE name = '学生活动中心301室');

INSERT INTO venues (name, area, capacity, facilities, status)
SELECT '三道拱门前坪', '一校区', 500, '户外场地、电源', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM venues WHERE name = '三道拱门前坪');

INSERT INTO venues (name, area, capacity, facilities, status)
SELECT '图书馆报告厅', '二校区', 300, '投影、音响、电脑、舞台', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM venues WHERE name = '图书馆报告厅');

INSERT INTO venues (name, area, capacity, facilities, status)
SELECT '第二教学楼201', '二校区', 80, '黑板、投影仪', 'AVAILABLE'
WHERE NOT EXISTS (SELECT 1 FROM venues WHERE name = '第二教学楼201');

INSERT INTO venues (name, area, capacity, facilities, status)
SELECT '体育馆主馆', '一校区', 1000, '运动地板、音响', 'MAINTENANCE'
WHERE NOT EXISTS (SELECT 1 FROM venues WHERE name = '体育馆主馆');

-- 初始化示例社团 (仅首次运行时插入)
INSERT INTO clubs (name, category, leader_id, department, annual_budget, status, description)
SELECT '计算机协会', 'COLLEGE', '202305190646', '计算机学院', 50000.00, 'ACTIVE', '探索计算机技术，分享编程经验'
WHERE NOT EXISTS (SELECT 1 FROM clubs WHERE name = '计算机协会');

INSERT INTO clubs (name, category, leader_id, department, annual_budget, status, description)
SELECT '摄影协会', 'CLUB', '202305190646', '艺术学院', 30000.00, 'ACTIVE', '记录校园美好瞬间'
WHERE NOT EXISTS (SELECT 1 FROM clubs WHERE name = '摄影协会');

INSERT INTO clubs (name, category, leader_id, department, annual_budget, status, description)
SELECT '学生会', 'SCHOOL', NULL, '校团委', 100000.00, 'ACTIVE', '服务全校同学的校级组织'
WHERE NOT EXISTS (SELECT 1 FROM clubs WHERE name = '学生会');
