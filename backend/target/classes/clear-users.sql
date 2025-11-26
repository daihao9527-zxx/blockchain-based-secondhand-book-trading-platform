-- 清除普通用户账号脚本
-- 此脚本只删除普通用户账号，保留admin用户
-- 不会删除图书数据和订单数据

-- 删除所有非admin用户
DELETE FROM user WHERE id != 1;

-- 注意：此操作不会删除：
-- 1. admin用户（id = 1, username = 'admin'）
-- 2. 图书数据（book表）
-- 3. 订单数据（order_table表）
