USE jobsearch;

INSERT INTO job_categories (name, description, icon, sort_order) VALUES
('技术开发', '软件开发、编程、技术架构等职位', 'code', 1),
('产品设计', 'UI/UX设计、产品设计等职位', 'design', 2),
('市场营销', '市场推广、品牌营销等职位', 'marketing', 3),
('运营管理', '产品运营、用户运营等职位', 'operation', 4),
('销售商务', '销售、商务拓展等职位', 'sales', 5),
('人力资源', '招聘、培训、HR管理等职位', 'hr', 6),
('财务会计', '财务、会计、审计等职位', 'finance', 7),
('行政后勤', '行政、前台、后勤等职位', 'admin', 8);

INSERT INTO skills (name, category) VALUES
('Java', '编程语言'),
('Python', '编程语言'),
('JavaScript', '编程语言'),
('TypeScript', '编程语言'),
('Go', '编程语言'),
('C++', '编程语言'),
('React', '前端框架'),
('Vue.js', '前端框架'),
('Angular', '前端框架'),
('Spring Boot', '后端框架'),
('Node.js', '后端框架'),
('Django', '后端框架'),
('MySQL', '数据库'),
('PostgreSQL', '数据库'),
('MongoDB', '数据库'),
('Redis', '数据库'),
('Docker', '运维工具'),
('Kubernetes', '运维工具'),
('AWS', '云服务'),
('Git', '开发工具');
