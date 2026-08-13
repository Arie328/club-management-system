package com.mana.club.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                createTables(jdbcTemplate);
                
                String testSql = "SELECT COUNT(*) FROM users";
                Integer count = jdbcTemplate.queryForObject(testSql, Integer.class);
                if (count != null && count > 0) {
                    return;
                }
                
                insertUsers(jdbcTemplate);
                insertVenues(jdbcTemplate);
                insertClubs(jdbcTemplate);
                insertActivities(jdbcTemplate);
                insertFinances(jdbcTemplate);
                insertMessages(jdbcTemplate);
                insertClubMembers(jdbcTemplate);
                insertOperationLogs(jdbcTemplate);
                insertActivityRegistrations(jdbcTemplate);
                
            } catch (Exception e) {
                System.err.println("Data initialization failed: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
    
    private void createTables(JdbcTemplate jdbcTemplate) {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS users (
                user_id VARCHAR(50) PRIMARY KEY,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                name VARCHAR(50) NOT NULL,
                college VARCHAR(100),
                role VARCHAR(30) NOT NULL DEFAULT 'STUDENT',
                phone VARCHAR(20),
                status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS clubs (
                club_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(100) NOT NULL,
                category VARCHAR(20) NOT NULL,
                leader_id VARCHAR(50),
                department VARCHAR(100),
                annual_budget DECIMAL(12,2) DEFAULT 0,
                status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                description VARCHAR(1000),
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS activities (
                activity_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(200) NOT NULL,
                category VARCHAR(30),
                club_id BIGINT NOT NULL,
                start_time TIMESTAMP,
                end_time TIMESTAMP,
                participant_count INT DEFAULT 0,
                plan_file VARCHAR(500),
                budget DECIMAL(12,2) DEFAULT 0,
                status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
                reject_reason VARCHAR(1000),
                description VARCHAR(1000),
                creator_id VARCHAR(50),
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS venues (
                venue_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                name VARCHAR(100) NOT NULL,
                area VARCHAR(50),
                capacity INT DEFAULT 0,
                facilities VARCHAR(500),
                status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS venue_reservations (
                reservation_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                venue_id BIGINT NOT NULL,
                activity_id BIGINT,
                club_id BIGINT NOT NULL,
                user_id VARCHAR(50) NOT NULL,
                start_time TIMESTAMP NOT NULL,
                end_time TIMESTAMP NOT NULL,
                purpose VARCHAR(500),
                status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                reject_reason VARCHAR(1000),
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS finances (
                finance_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                activity_id BIGINT,
                club_id BIGINT NOT NULL,
                category VARCHAR(50),
                amount DECIMAL(12,2) NOT NULL,
                invoice_file VARCHAR(500),
                description VARCHAR(1000),
                type VARCHAR(20) NOT NULL DEFAULT 'BUDGET',
                status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                approver_id VARCHAR(50),
                reject_reason VARCHAR(1000),
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS approvals (
                approval_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                type VARCHAR(30) NOT NULL,
                target_id BIGINT NOT NULL,
                approver_id VARCHAR(50) NOT NULL,
                status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                comment VARCHAR(1000),
                approve_time TIMESTAMP,
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS messages (
                message_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                sender_id VARCHAR(50),
                receiver_id VARCHAR(50) NOT NULL,
                title VARCHAR(200),
                content VARCHAR(2000) NOT NULL,
                type VARCHAR(30) DEFAULT 'SYSTEM',
                is_read BOOLEAN DEFAULT FALSE,
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS club_members (
                member_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                club_id BIGINT NOT NULL,
                user_id VARCHAR(50) NOT NULL,
                position VARCHAR(50) DEFAULT 'MEMBER',
                join_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS operation_logs (
                log_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                user_id VARCHAR(50),
                user_name VARCHAR(50),
                action VARCHAR(50) NOT NULL,
                details VARCHAR(2000),
                create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);
        
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS activity_registrations (
                registration_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                activity_id BIGINT NOT NULL,
                user_id VARCHAR(50) NOT NULL,
                user_name VARCHAR(50),
                status VARCHAR(30) NOT NULL DEFAULT 'REGISTERED',
                registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                checked_in_at TIMESTAMP
            )
        """);
    }
    
    private void insertUsers(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO users (user_id, username, password, name, college, role, phone, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, "admin", "admin", 
            "$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6", 
            "系统管理员", "湘潭大学", "ADMIN", "13800000000", "ACTIVE");
        
        jdbcTemplate.update(sql, "finance", "finance",
            "$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6",
            "财务老师", "湘潭大学财务处", "FINANCE", "13800000001", "ACTIVE");
        
        jdbcTemplate.update(sql, "teacher001", "teacher",
            "$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6",
            "张老师", "计算机学院", "TEACHER", "13800000002", "ACTIVE");
        
        jdbcTemplate.update(sql, "202305190608", "student",
            "$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6",
            "谭月华", "计算机学院", "STUDENT", "13800000003", "ACTIVE");
        
        jdbcTemplate.update(sql, "202305190646", "leader",
            "$2a$10$xo.SaWVWxVw.zTUOumCv3u4E2pSVfEiX82hD1RlrBu1khVvnSWoZ6",
            "汤依阳", "计算机学院", "LEADER", "13800000004", "ACTIVE");
    }
    
    private void insertVenues(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO venues (name, area, capacity, facilities, status) VALUES (?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, "学生活动中心405室", "一校区", 100, "投影、音响、桌椅", "AVAILABLE");
        jdbcTemplate.update(sql, "学生活动中心301室", "一校区", 200, "投影、音响、舞台", "AVAILABLE");
        jdbcTemplate.update(sql, "三道拱门前坪", "一校区", 500, "户外场地、电源", "AVAILABLE");
        jdbcTemplate.update(sql, "图书馆报告厅", "二校区", 300, "投影、音响、电脑、舞台", "AVAILABLE");
        jdbcTemplate.update(sql, "第二教学楼201", "二校区", 80, "黑板、投影仪", "AVAILABLE");
        jdbcTemplate.update(sql, "体育馆主馆", "一校区", 1000, "运动地板、音响", "MAINTENANCE");
    }
    
    private void insertClubs(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO clubs (name, category, leader_id, department, annual_budget, status, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, "计算机协会", "COLLEGE", "202305190646", "计算机学院", 50000.00, "ACTIVE", "探索计算机技术，分享编程经验");
        jdbcTemplate.update(sql, "摄影协会", "CLUB", "202305190646", "艺术学院", 30000.00, "ACTIVE", "记录校园美好瞬间");
        jdbcTemplate.update(sql, "学生会", "SCHOOL", null, "校团委", 100000.00, "ACTIVE", "服务全校同学的校级组织");
        jdbcTemplate.update(sql, "篮球协会", "CLUB", "202305190646", "体育学院", 20000.00, "ACTIVE", "推广篮球运动，丰富校园体育文化");
        jdbcTemplate.update(sql, "演讲与口才协会", "COLLEGE", null, "文学院", 15000.00, "ACTIVE", "提升同学的演讲与表达能力");
        jdbcTemplate.update(sql, "青年志愿者协会", "SCHOOL", null, "校团委", 40000.00, "ACTIVE", "奉献爱心，服务社会");
        jdbcTemplate.update(sql, "动漫社", "CLUB", null, "艺术学院", 12000.00, "ACTIVE", "分享动漫文化，创作原创作品");
    }
    
    private void insertActivities(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO activities (name, category, club_id, start_time, end_time, participant_count, budget, status, description, creator_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, "Spring Code Festival 2024", "ACADEMIC", 1, 
            "2024-03-15 09:00:00", "2024-03-16 18:00:00", 156, 8000.00, "APPROVED",
            "春季编程节，包含编程竞赛、技术讲座、项目展示等活动", "202305190646");
        
        jdbcTemplate.update(sql, "摄影技巧分享会", "ART", 2, 
            "2024-04-10 14:00:00", "2024-04-10 17:00:00", 45, 2000.00, "APPROVED",
            "邀请专业摄影师分享人像摄影和风景摄影技巧", "202305190646");
        
        jdbcTemplate.update(sql, "新生迎新晚会", "ART", 3, 
            "2024-09-20 18:30:00", "2024-09-20 21:30:00", 800, 30000.00, "PENDING_APPROVED",
            "为2024级新生举办的迎新晚会，包含文艺节目和互动游戏", "admin");
        
        jdbcTemplate.update(sql, "校园篮球联赛", "SPORTS", 4, 
            "2024-05-01 08:00:00", "2024-05-30 17:00:00", 320, 15000.00, "APPROVED",
            "全校性的篮球联赛，各院系组队参赛", "202305190646");
        
        jdbcTemplate.update(sql, "敬老院志愿服务", "VOLUNTEER", 6, 
            "2024-04-05 08:00:00", "2024-04-05 12:00:00", 30, 1000.00, "APPROVED",
            "前往敬老院开展关爱老人志愿服务活动", "202305190646");
        
        jdbcTemplate.update(sql, "AI技术研讨会", "ACADEMIC", 1, 
            "2024-06-01 09:00:00", "2024-06-01 17:00:00", 120, 6000.00, "PENDING_REVIEW",
            "邀请国内外AI专家分享最新研究成果和应用案例", "202305190646");
        
        jdbcTemplate.update(sql, "演讲比赛", "ACADEMIC", 5, 
            "2024-05-15 14:00:00", "2024-05-15 18:00:00", 60, 3000.00, "APPROVED",
            "校级演讲比赛，主题为'新时代青年的责任与担当'", "202305190646");
        
        jdbcTemplate.update(sql, "动漫文化节", "ART", 7, 
            "2024-10-01 10:00:00", "2024-10-03 18:00:00", 200, 8000.00, "DRAFT",
            "展示二次元文化，包含Cosplay表演、同人志展售等", "202305190646");
        
        jdbcTemplate.update(sql, "编程入门工作坊", "ACADEMIC", 1, 
            "2024-04-20 14:00:00", "2024-04-20 17:00:00", 50, 500.00, "APPROVED",
            "为编程初学者开设的入门工作坊，使用Python语言", "202305190646");
        
        jdbcTemplate.update(sql, "摄影外拍活动", "ART", 2, 
            "2024-04-25 08:00:00", "2024-04-25 18:00:00", 25, 1500.00, "PENDING_APPROVED",
            "前往湘潭郊外进行风景人像外拍活动", "202305190646");
    }
    
    private void insertFinances(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO finances (activity_id, club_id, category, amount, description, type, status, approver_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, null, 1, "设备采购", 5000.00, "购买编程竞赛所需的竞赛设备和配件", "EXPENSE", "APPROVED", "finance");
        jdbcTemplate.update(sql, null, 1, "活动预算", 20000.00, "2024年度活动经费预算", "BUDGET", "APPROVED", "finance");
        jdbcTemplate.update(sql, 1, 1, "场地租赁", 1500.00, "春季编程节场地租赁费用", "EXPENSE", "APPROVED", "finance");
        jdbcTemplate.update(sql, 2, 2, "器材租赁", 800.00, "摄影分享会设备租赁", "EXPENSE", "APPROVED", "finance");
        jdbcTemplate.update(sql, null, 2, "活动预算", 8000.00, "摄影协会年度活动预算", "BUDGET", "PENDING", null);
        jdbcTemplate.update(sql, 3, 3, "演出费用", 12000.00, "迎新晚会演出团队劳务费用", "EXPENSE", "PENDING", null);
        jdbcTemplate.update(sql, 4, 4, "奖品采购", 3000.00, "篮球联赛奖品和奖杯采购", "EXPENSE", "APPROVED", "finance");
        jdbcTemplate.update(sql, null, 4, "活动预算", 10000.00, "篮球协会年度活动预算", "BUDGET", "APPROVED", "finance");
        jdbcTemplate.update(sql, 5, 6, "交通费用", 500.00, "敬老院志愿服务交通费用", "EXPENSE", "APPROVED", "finance");
        jdbcTemplate.update(sql, 6, 1, "专家酬劳", 4000.00, "AI技术研讨会专家演讲酬劳", "EXPENSE", "PENDING", null);
        jdbcTemplate.update(sql, null, 3, "活动预算", 50000.00, "学生会年度活动总预算", "BUDGET", "APPROVED", "finance");
        jdbcTemplate.update(sql, null, 5, "活动预算", 8000.00, "演讲协会年度预算", "BUDGET", "PENDING", null);
    }
    
    private void insertMessages(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO messages (sender_id, receiver_id, title, content, type, is_read) VALUES (?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, "admin", "202305190608", "欢迎使用社团管理系统", 
            "你好谭月华，欢迎使用湘潭大学社团活动一站式管理系统！在这里你可以查看社团活动、报名参加、查看经费等信息。", 
            "SYSTEM", false);
        
        jdbcTemplate.update(sql, "admin", "202305190646", "社团审批通知", 
            "汤依阳同学，你负责的计算机协会已通过校级社团审批，正式成为校级社团。请继续组织好社团活动！", 
            "APPROVAL", true);
        
        jdbcTemplate.update(sql, "finance", "202305190646", "经费审批通过", 
            "你提交的[设备采购 5000元]报销申请已通过审批，请及时到财务处办理相关手续。", 
            "APPROVAL", false);
        
        jdbcTemplate.update(sql, "finance", "202305190646", "经费待审批提醒", 
            "你有新的经费报销申请等待审批：[AI技术研讨会专家酬劳 4000元]", 
            "APPROVAL", false);
        
        jdbcTemplate.update(sql, "admin", "202305190608", "活动报名邀请", 
            "谭月华同学，计算机协会的Spring Code Festival 2024正在接受报名，欢迎参加！", 
            "NOTICE", false);
        
        jdbcTemplate.update(sql, "202305190646", "admin", "活动审批申请", 
            "管理员您好，我创建的[AI技术研讨会]活动已提交审核，请尽快审批。", 
            "APPROVAL", false);
        
        jdbcTemplate.update(sql, "admin", "202305190646", "活动审批通过", 
            "你申请的[Spring Code Festival 2024]活动已通过审批，可以按计划开展活动。", 
            "APPROVAL", true);
        
        jdbcTemplate.update(sql, null, "202305190608", "系统公告", 
            "同学们，本学期社团活动申报工作已启动，请各社团负责人在3月15日前完成活动申报。", 
            "SYSTEM", false);
        
        jdbcTemplate.update(sql, "teacher001", "202305190646", "指导老师意见", 
            "汤依阳同学，看了计算机协会本学期的活动计划，整体安排不错。建议在编程节期间增加女性编程爱好者的专题活动。", 
            "PRIVATE", true);
        
        jdbcTemplate.update(sql, "admin", "finance", "待审批经费提醒", 
            "财务老师，目前有3条经费申请等待您的审批，请登录系统查看详情。", 
            "NOTICE", false);
    }
    
    private void insertClubMembers(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO club_members (club_id, user_id, position, status) VALUES (?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, 1, "202305190646", "PRESIDENT", "ACTIVE");
        jdbcTemplate.update(sql, 1, "202305190608", "VICE_PRESIDENT", "ACTIVE");
        jdbcTemplate.update(sql, 1, "student001", "MEMBER", "ACTIVE");
        jdbcTemplate.update(sql, 1, "student002", "MEMBER", "ACTIVE");
        
        jdbcTemplate.update(sql, 2, "202305190646", "PRESIDENT", "ACTIVE");
        jdbcTemplate.update(sql, 2, "202305190608", "MEMBER", "ACTIVE");
        
        jdbcTemplate.update(sql, 3, "student001", "MEMBER", "ACTIVE");
        jdbcTemplate.update(sql, 3, "student002", "MEMBER", "ACTIVE");
        
        jdbcTemplate.update(sql, 4, "202305190646", "PRESIDENT", "ACTIVE");
        jdbcTemplate.update(sql, 4, "202305190608", "MEMBER", "ACTIVE");
        
        jdbcTemplate.update(sql, 5, "student001", "PRESIDENT", "ACTIVE");
        jdbcTemplate.update(sql, 5, "student002", "MEMBER", "ACTIVE");
        
        jdbcTemplate.update(sql, 6, "202305190608", "PRESIDENT", "ACTIVE");
        jdbcTemplate.update(sql, 6, "student001", "MEMBER", "ACTIVE");
        
        jdbcTemplate.update(sql, 7, "student002", "PRESIDENT", "ACTIVE");
        jdbcTemplate.update(sql, 7, "student001", "MEMBER", "ACTIVE");
    }
    
    private void insertOperationLogs(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO operation_logs (user_id, user_name, action, details) VALUES (?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, "admin", "系统管理员", "登录", "管理员登录系统");
        jdbcTemplate.update(sql, "admin", "系统管理员", "创建", "创建了社团[计算机协会]");
        jdbcTemplate.update(sql, "admin", "系统管理员", "创建", "创建了社团[摄影协会]");
        jdbcTemplate.update(sql, "admin", "系统管理员", "创建", "创建了社团[学生会]");
        jdbcTemplate.update(sql, "202305190646", "汤依阳", "创建", "创建了活动[Spring Code Festival 2024]");
        jdbcTemplate.update(sql, "202305190646", "汤依阳", "创建", "创建了活动[摄影技巧分享会]");
        jdbcTemplate.update(sql, "admin", "系统管理员", "更新", "审批通过活动[Spring Code Festival 2024]");
        jdbcTemplate.update(sql, "admin", "系统管理员", "更新", "审批通过活动[摄影技巧分享会]");
        jdbcTemplate.update(sql, "admin", "系统管理员", "审核", "审批驳回活动[动漫文化节]");
        jdbcTemplate.update(sql, "finance", "财务老师", "更新", "审批通过经费[设备采购 5000元]");
        jdbcTemplate.update(sql, "202305190608", "谭月华", "报名", "报名活动[Spring Code Festival 2024]");
        jdbcTemplate.update(sql, "202305190608", "谭月华", "签到", "活动签到[Spring Code Festival 2024]");
    }
    
    private void insertActivityRegistrations(JdbcTemplate jdbcTemplate) {
        String sql = "INSERT INTO activity_registrations (activity_id, user_id, user_name, status, checked_in_at) VALUES (?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, 1, "202305190608", "谭月华", "CHECKED_IN", "2024-03-15 09:15:00");
        jdbcTemplate.update(sql, 1, "202305190646", "汤依阳", "CHECKED_IN", "2024-03-15 09:10:00");
        jdbcTemplate.update(sql, 1, "student001", "张三", "REGISTERED", null);
        jdbcTemplate.update(sql, 2, "202305190608", "谭月华", "REGISTERED", null);
        jdbcTemplate.update(sql, 2, "student002", "李四", "REGISTERED", null);
        jdbcTemplate.update(sql, 4, "student001", "张三", "CHECKED_IN", "2024-05-01 08:30:00");
        jdbcTemplate.update(sql, 4, "student002", "李四", "REGISTERED", null);
        jdbcTemplate.update(sql, 5, "202305190608", "谭月华", "CHECKED_IN", "2024-04-05 08:15:00");
        jdbcTemplate.update(sql, 7, "student001", "张三", "REGISTERED", null);
        jdbcTemplate.update(sql, 9, "202305190608", "谭月华", "REGISTERED", null);
    }
}
