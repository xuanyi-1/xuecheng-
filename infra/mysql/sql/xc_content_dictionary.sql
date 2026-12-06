USE xc_content;

CREATE TABLE IF NOT EXISTS course_dictionary (
    dic_id BIGINT NOT NULL AUTO_INCREMENT,
    code CHAR(3) NOT NULL,
    name VARCHAR(50) NOT NULL,
    item_values JSON NOT NULL,
    PRIMARY KEY (dic_id),
    UNIQUE KEY uk_course_dictionary_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO course_dictionary (code, name, item_values) VALUES
    ('200', '课程模式', '[{"code":"200002","desc":"录播"},{"code":"200003","desc":"直播"}]'),
    ('201', '收费类型', '[{"code":"201000","desc":"免费"},{"code":"201001","desc":"收费"}]'),
    ('202', '审核状态', '[{"code":"202001","desc":"审核未通过"},{"code":"202002","desc":"未提交"},{"code":"202003","desc":"已提交"},{"code":"202004","desc":"审核通过"}]'),
    ('203', '发布状态', '[{"code":"203001","desc":"未发布"},{"code":"203002","desc":"已发布"},{"code":"203003","desc":"下线"}]'),
    ('204', '课程等级', '[{"code":"204001","desc":"初级"},{"code":"204002","desc":"中级"},{"code":"204003","desc":"高级"}]')
ON DUPLICATE KEY UPDATE dic_id = dic_id;
