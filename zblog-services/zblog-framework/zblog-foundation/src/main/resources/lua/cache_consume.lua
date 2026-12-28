-- 原子读取并删除 KEYS[1]，兼容没有 GETDEL 命令的 Redis 版本。
local value = redis.call('GET', KEYS[1])
if value then
    redis.call('DEL', KEYS[1])
end
return value
